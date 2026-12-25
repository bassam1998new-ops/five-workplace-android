package space.thefive.workplace.feature.chat

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.core.shell.rememberNavigator
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PHONE_HEIGHT
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertPageLooksRight
import space.thefive.workplace.feature.chat.samples.busyChatsSample
import space.thefive.workplace.feature.chat.samples.chatsSample
import space.thefive.workplace.feature.chat.samples.emptyChatsSample

@RunWith(ParameterizedRobolectricTestRunner::class)
class ChatPicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, heights[state] ?: PHONE_HEIGHT)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight("chat-$state", look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of the page, also at the largest text size. */
        private val heights = mapOf("busy" to 2_300)

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "list" to { Chats(PageState.Ready(chatsSample())) },
            "busy" to { Chats(PageState.Ready(busyChatsSample())) },
            "unread" to { Chats(PageState.Ready(chatsSample()), ChatPlace(ChatFilter.Unread)) },
            "all-read" to {
                val chats = chatsSample()
                Chats(
                    PageState.Ready(chats.copy(chats = chats.chats.map { it.copy(unread = 0) })),
                    ChatPlace(ChatFilter.Unread)
                )
            },
            "selected" to {
                Chats(PageState.Ready(chatsSample()), ChatPlace(selected = setOf("kitchen", "opening")))
            },
            "first-day" to { Chats(PageState.Ready(emptyChatsSample())) },
            "loading" to { Chats(PageState.Loading) },
            "problem" to { Chats(PageState.Problem(stringResource(R.string.chat_sample_problem), onRetry = {})) },
            "not-allowed" to { Chats(PageState.NotAllowed) },
            "offline" to { Chats(PageState.Ready(chatsSample()), offline = true) },
            "new-chat" to { Chats(PageState.Ready(chatsSample()), ChatPlace(overlay = ChatOverlay.NewChat)) },
            "new-chat-first-day" to {
                Chats(PageState.Ready(emptyChatsSample()), ChatPlace(overlay = ChatOverlay.NewChat))
            },
            "new-channel" to { Chats(PageState.Ready(chatsSample()), ChatPlace(overlay = ChatOverlay.NewChannel)) }
        )

        @Composable
        private fun Chats(state: PageState<ChatsValues>, place: ChatPlace = ChatPlace(), offline: Boolean = false) {
            val navigator = rememberNavigator().apply { openTab(Tab.Chat) }
            val kept = remember { place }
            WorkplaceShell(navigator, offline) { ChatPage(state, onAction = {}, place = kept) }
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
