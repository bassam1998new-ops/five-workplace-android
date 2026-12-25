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
import space.thefive.workplace.core.design.VoiceRecording
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.ItemPage
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.core.shell.rememberNavigator
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PHONE_HEIGHT
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertPageLooksRight
import space.thefive.workplace.feature.chat.samples.agentChatSample
import space.thefive.workplace.feature.chat.samples.busyChannelSample
import space.thefive.workplace.feature.chat.samples.channelChatSample
import space.thefive.workplace.feature.chat.samples.directChatSample
import space.thefive.workplace.feature.chat.samples.repliesSample
import space.thefive.workplace.feature.chat.samples.roomChatSample
import space.thefive.workplace.feature.chat.samples.waveSample

@RunWith(ParameterizedRobolectricTestRunner::class)
class ConversationPicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, heights[state] ?: PHONE_HEIGHT)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight("conversation-$state", look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of the page, also at the largest text size. */
        private val heights = mapOf("busy" to 4_200, "channel-whole" to 2_600)

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "channel" to { Talk(PageState.Ready(channelChatSample())) },
            "channel-whole" to { Talk(PageState.Ready(channelChatSample())) },
            "busy" to { Talk(PageState.Ready(busyChannelSample())) },
            "direct" to { Talk(PageState.Ready(directChatSample())) },
            "agent" to { Talk(PageState.Ready(agentChatSample())) },
            "first-day" to { Talk(PageState.Ready(roomChatSample())) },
            "loading" to { Talk(PageState.Loading) },
            "problem" to { Talk(PageState.Problem(stringResource(R.string.chat_sample_problem), onRetry = {})) },
            "not-allowed" to { Talk(PageState.NotAllowed) },
            "offline" to { Talk(PageState.Ready(directChatSample()), offline = true) },
            "mention" to { Talk(writing { copy(draft = "Hello @") }) },
            "recording" to { Talk(writing { copy(recording = VoiceRecording(7, waveSample)) }) },
            "answering" to {
                val chat = directChatSample()
                Talk(PageState.Ready(chat), ConversationPlace(answering = chat.messages.first()))
            },
            "message-menu" to { Talk(PageState.Ready(directChatSample()), ConversationPlace(menu = "question")) },
            "attach" to {
                Talk(PageState.Ready(directChatSample()), ConversationPlace(overlay = ConversationOverlay.Attach))
            },
            "channel-info" to {
                Talk(PageState.Ready(channelChatSample()), ConversationPlace(overlay = ConversationOverlay.Channel))
            },
            "thread" to { Thread(PageState.Ready(repliesSample())) },
            "thread-first-reply" to { Thread(PageState.Ready(repliesSample().copy(replies = emptyList()))) },
            "thread-loading" to { Thread(PageState.Loading) }
        )

        @Composable
        private fun writing(change: Writing.() -> Writing): PageState<ConversationValues> =
            PageState.Ready(directChatSample().run { copy(writing = writing.change()) })

        @Composable
        private fun Talk(
            state: PageState<ConversationValues>,
            place: ConversationPlace = ConversationPlace(),
            offline: Boolean = false
        ) {
            val kept = remember { place }
            Inside(offline) { ConversationPage(state, onAction = {}, place = kept) }
        }

        @Composable
        private fun Thread(state: PageState<RepliesValues>) =
            Inside(offline = false) { RepliesPage(state, onAction = {}) }

        @Composable
        private fun Inside(offline: Boolean, page: @Composable () -> Unit) {
            val navigator = rememberNavigator().apply {
                openTab(Tab.Chat)
                open(ItemPage(ItemKind.Chat, "1"))
            }
            WorkplaceShell(navigator, offline) { page() }
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
