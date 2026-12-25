package space.thefive.workplace.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.press
import space.thefive.workplace.core.testing.pressOnTop
import space.thefive.workplace.core.testing.write
import space.thefive.workplace.feature.chat.samples.chatsSample

/** Everything a person can do in the list of chats reaches the app, once and with the right thing. */
@RunWith(RobolectricTestRunner::class)
class ChatActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 1_400)).around(compose)

    private val did = mutableListOf<ChatsAction>()

    @Test
    fun `opens the search, the account and a chat`() {
        show { chatsSample() }
        compose.press("Search")
        compose.press("Your account")
        compose.press("Lee")

        assertDid(ChatsAction.Search, ChatsAction.OpenAccount, ChatsAction.Open("lee"))
    }

    @Test
    fun `dragging a chat marks it read or unread, and the other way archives it`() {
        show { chatsSample() }
        chat("Sam").performTouchInput { swipeRight() }
        compose.waitForIdle()
        chat("Lee").performTouchInput { swipeRight() }
        compose.waitForIdle()
        chat("Lee").performTouchInput { swipeLeft() }
        compose.waitForIdle()

        assertDid(
            ChatsAction.MarkRead(setOf("sam"), read = true),
            ChatsAction.MarkRead(setOf("lee"), read = false),
            ChatsAction.Archive(setOf("lee"))
        )
    }

    @Test
    fun `holding a chat selects it, and the bar acts on all that are selected`() {
        show { chatsSample() }
        listOf("Pin", "Mute", "Mark unread", "Archive").forEach { tool ->
            chat("kitchen").performTouchInput { longClick() }
            compose.waitForIdle()
            compose.press("Lee")
            compose.press(tool)
        }

        val both = setOf("kitchen", "lee")
        assertDid(
            ChatsAction.Pin(both, pinned = true),
            ChatsAction.Mute(both, muted = true),
            ChatsAction.MarkRead(both, read = false),
            ChatsAction.Archive(both)
        )
    }

    @Test
    fun `what every selected chat already is, is taken back`() {
        show { chatsSample() }
        chat("kitchen").performTouchInput { longClick() }
        compose.waitForIdle()
        compose.press("Unpin")
        chat("opening-evening").performTouchInput { longClick() }
        compose.waitForIdle()
        compose.press("Unmute")

        assertDid(
            ChatsAction.Pin(setOf("kitchen"), pinned = false),
            ChatsAction.Mute(setOf("opening"), muted = false)
        )
    }

    @Test
    fun `shows only the chats of one kind`() {
        show { chatsSample() }
        val kinds = mapOf("Unread" to "Sam", "Rooms" to "Garden room", "Channels" to "kitchen", "Direct" to "Lee")
        kinds.forEach { (kind, shown) ->
            compose.onNodeWithText(kind).performScrollTo()
            compose.press(kind)
            compose.onNodeWithText(shown).assertExists()
            compose.onNodeWithText("Scout").assertDoesNotExist()
        }
        compose.onNodeWithText("Agents").performScrollTo()
        compose.press("Agents")
        compose.onNodeWithText("Scout").assertExists()
        compose.onNodeWithText("Lee").assertDoesNotExist()
    }

    @Test
    fun `starts a chat with a person and with an agent`() {
        show { chatsSample() }
        listOf("Theo, Focusing", "Dina").forEach {
            compose.press("New chat")
            compose.pressOnTop(it)
        }

        assertDid(ChatsAction.ChatWith("theo"), ChatsAction.ChatWith("dina"))
    }

    @Test
    fun `makes a channel with a name and people`() {
        show { chatsSample() }
        compose.press("New chat")
        compose.press("New channel")
        compose.onNode(hasText("Create") and hasClickAction()).assertIsNotEnabled()
        compose.write(" Client  Visits ")
        compose.pressOnTop("Rana")
        compose.press("Create")

        assertDid(ChatsAction.MakeChannel("client-visits", setOf("rana")))
        compose.onNodeWithText("Create").assertDoesNotExist()
    }

    @Test
    fun `a channel name is one word in small letters`() {
        assertThat(channelName("  Opening - Evening ")).isEqualTo("opening-evening")
        assertThat(channelName(" - ")).isEmpty()
    }

    private fun chat(name: String) = compose.onNode(hasText(name) and hasClickAction())

    private fun show(values: @Composable () -> ChatsValues) = compose.setContent {
        WorkplaceTheme(calmMotion = true) { ChatPage(PageState.Ready(values()), onAction = { did += it }) }
    }

    private fun assertDid(vararg actions: ChatsAction) = assertThat(did).containsExactly(*actions).inOrder()
}
