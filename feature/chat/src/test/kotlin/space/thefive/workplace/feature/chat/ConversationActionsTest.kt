package space.thefive.workplace.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.down
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.moveBy
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.up
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.VoiceAction
import space.thefive.workplace.core.design.VoiceRecording
import space.thefive.workplace.core.design.WorkplaceDelivery
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.press
import space.thefive.workplace.core.testing.pressOnTop
import space.thefive.workplace.core.testing.write
import space.thefive.workplace.feature.chat.samples.agentChatSample
import space.thefive.workplace.feature.chat.samples.channelChatSample
import space.thefive.workplace.feature.chat.samples.directChatSample
import space.thefive.workplace.feature.chat.samples.repliesSample

/** Everything a person can do in a chat or a thread reaches the app, once and with the right thing. */
@RunWith(RobolectricTestRunner::class)
class ConversationActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 1_800)).around(compose)

    private val did = mutableListOf<ConversationAction>()

    @Test
    fun `goes back, opens the person and calls`() {
        show { directChatSample() }
        compose.press("Back")
        compose.onNode(hasText("In the tasting until 11:30") and hasClickAction()).performClick()
        compose.press("Call")
        compose.press("Video call")

        assertDid(
            ConversationAction.Back,
            ConversationAction.OpenDetails,
            ConversationAction.Call(video = false),
            ConversationAction.Call(video = true)
        )
    }

    @Test
    fun `an agent cannot be called`() {
        show { agentChatSample() }
        compose.onNodeWithContentDescription("Call").assertDoesNotExist()
    }

    @Test
    fun `sends what was written and keeps the draft`() {
        show { directChatSample() }
        compose.write(" On my way ")
        compose.press("Send")
        compose.waitForIdle()

        assertDid(
            ConversationAction.KeepDraft(" On my way "),
            ConversationAction.Send("On my way"),
            ConversationAction.KeepDraft("")
        )
        compose.onNodeWithContentDescription("Record a voice note").assertExists()
    }

    @Test
    fun `answers a message that was dragged`() {
        show { directChatSample() }
        message(QUESTION).performTouchInput { swipeRight() }
        compose.waitForIdle()
        compose.write("Lovely")
        compose.press("Send")

        assertThat(did).contains(ConversationAction.Send("Lovely", answers = "question"))
    }

    @Test
    fun `an answer can be given up`() {
        show { directChatSample() }
        choose(QUESTION, "Reply")
        compose.press("Close")
        compose.write("Lovely")
        compose.press("Send")

        assertThat(did).contains(ConversationAction.Send("Lovely"))
    }

    @Test
    fun `an at sign offers people, and Dina from the sheet`() {
        show { directChatSample() }
        compose.write("Hello @th")
        compose.press("Theo")
        assertThat(did).contains(ConversationAction.KeepDraft("Hello @Theo "))

        compose.press("Add")
        compose.press("Dina")
        assertThat(did).contains(ConversationAction.KeepDraft("Hello @Theo @Dina "))
    }

    @Test
    fun `adds everything else a message can be`() {
        show { directChatSample() }
        compose.press("Camera")
        listOf("Photos", "File", "Task", "Where I am").forEach {
            compose.press("Add")
            compose.press(it)
        }

        assertDid(
            ConversationAction.TakePhoto,
            ConversationAction.AddPhotos,
            ConversationAction.AddFile,
            ConversationAction.AddTask,
            ConversationAction.SayWhereIAm
        )
    }

    @Test
    fun `the menu of a message does what it says`() {
        show { directChatSample() }
        listOf("Reply in thread", "Make it a task", "Copy", "Share", "Delete").forEach { choose(QUESTION, it) }
        choose(QUESTION, "Heart")

        assertDid(
            MessageAction.OpenReplies("question"),
            MessageAction.MakeTask("question"),
            MessageAction.Copy("question"),
            MessageAction.Share("question"),
            MessageAction.Delete("question"),
            MessageAction.React("question", QuickReaction.Heart.emoji)
        )
    }

    @Test
    fun `only an own message can be deleted`() {
        show { directChatSample() }
        message(LOOK).performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithText("Share").assertExists()
        compose.onNodeWithText("Delete").assertDoesNotExist()
    }

    @Test
    fun `tapping a message twice likes it`() {
        show { directChatSample() }
        message(LOOK).performTouchInput { doubleClick() }
        compose.waitForIdle()

        assertDid(MessageAction.React("look", QuickReaction.Like.emoji))
    }

    @Test
    fun `everything in a message can be used`() {
        show { channelChatSample() }
        compose.press("Thumbs up, 2 reactions")
        compose.onNode(hasText("Seating plan.pdf") and hasClickAction()).performClick()
        compose.press("3 replies")
        compose.press("Play")
        compose.press("Read it")
        compose.press("Got it")
        compose.press("Save as decision")
        compose.press("Catch me up")

        assertDid(
            MessageAction.React("tables", QuickReaction.Like.emoji),
            MessageAction.OpenFile("plan"),
            MessageAction.OpenReplies("plan"),
            MessageAction.Play("voice", play = true),
            MessageAction.WriteOutVoice("voice"),
            MessageAction.Confirm("rule"),
            MessageAction.SaveDecision("decided"),
            ConversationAction.CatchMeUp
        )
    }

    @Test
    fun `opens photos and the work of an agent, and tries to send again`() {
        show {
            val chat = agentChatSample()
            val failed = chat.messages.last().copy(id = "failed", delivery = WorkplaceDelivery.NotSent)
            chat.copy(messages = chat.messages + failed)
        }
        compose.onAllNodesWithContentDescription("Photo from Nour").onLast().performClick()
        compose.press("Open")
        compose.press("Check it")
        compose.press("Not sent. Try again")

        assertDid(
            MessageAction.OpenPhoto("own photo"),
            MessageAction.OpenWork("started", "tents"),
            MessageAction.OpenWork("ready", "suppliers"),
            MessageAction.SendAgain("failed")
        )
    }

    @Test
    fun `the sheet of a channel changes it and opens its people`() {
        show { channelChatSample() }
        compose.onNode(hasText("25 people") and hasClickAction()).performClick()
        compose.press("Notifications")
        compose.press("Keep on top")
        compose.pressOnTop("Lee")

        assertDid(
            ConversationAction.Mute(muted = true),
            ConversationAction.Pin(pinned = false),
            ConversationAction.OpenPerson("lee")
        )
    }

    @Test
    fun `holding the microphone records, and letting go sends`() {
        showRecording()
        microphone().performTouchInput { down(center) }
        hold()
        microphone().performTouchInput { up() }
        compose.waitForIdle()

        assertDid(ConversationAction.Voice(VoiceAction.Start), ConversationAction.Voice(VoiceAction.Send))
    }

    @Test
    fun `sliding away while recording cancels`() {
        showRecording()
        microphone().performTouchInput { down(center) }
        hold()
        microphone().performTouchInput { moveBy(Offset(-400f, 0f)) }
        microphone().performTouchInput { up() }
        compose.waitForIdle()

        assertDid(ConversationAction.Voice(VoiceAction.Start), ConversationAction.Voice(VoiceAction.Cancel))
    }

    @Test
    fun `a short tap on the microphone records nothing and says what to do`() {
        show { directChatSample() }
        microphone().performTouchInput { click() }
        compose.waitForIdle()

        assertThat(did).isEmpty()
        compose.onNodeWithText("Hold to record").assertExists()
    }

    @Test
    fun `TalkBack starts and sends a voice note, and can cancel it`() {
        showRecording()
        compose.onNodeWithContentDescription("Record a voice note").performSemanticsAction(SemanticsActions.OnClick)
        compose.press("Slide to cancel")
        compose.onNodeWithContentDescription("Record a voice note").performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithContentDescription("Send voice note").performSemanticsAction(SemanticsActions.OnClick)

        assertDid(
            ConversationAction.Voice(VoiceAction.Start),
            ConversationAction.Voice(VoiceAction.Cancel),
            ConversationAction.Voice(VoiceAction.Start),
            ConversationAction.Voice(VoiceAction.Send)
        )
    }

    @Test
    fun `writes in a thread and goes back`() {
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                RepliesPage(PageState.Ready(repliesSample()), onAction = { did += it })
            }
        }
        compose.write("Me too")
        compose.press("Send")
        compose.press("Back")

        assertThat(did).containsAtLeast(ConversationAction.Send("Me too"), ConversationAction.Back).inOrder()
    }

    @Test
    fun `an own message is shown even while reading further up`() {
        var chat by mutableStateOf<ConversationValues?>(null)
        compose.setContent {
            val many = channelChatSample().run {
                copy(messages = List(8) { round -> messages.map { it.copy(id = "$round ${it.id}") } }.flatten())
            }
            WorkplaceTheme(calmMotion = true) { ConversationPage(PageState.Ready(chat ?: many), onAction = {}) }
            LaunchedEffect(Unit) { chat = many }
        }
        compose.waitForIdle()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(20)
        val mine = checkNotNull(chat).messages.last().copy(id = "mine", own = true, text = "Here I am")
        chat = chat?.run { copy(messages = messages + mine) }
        compose.waitForIdle()

        compose.onNodeWithText("Here I am").assertIsDisplayed()
    }

    @Test
    fun `a name is being written only right after an at sign`() {
        assertThat(mentionBeing("Hello @th", cursor = 9)).isEqualTo("th")
        assertThat(mentionBeing("@", cursor = 1)).isEmpty()
        assertThat(mentionBeing("me@home", cursor = 7)).isNull()
        assertThat(mentionBeing("@Theo hello", cursor = 11)).isNull()
    }

    private fun message(text: String) = compose.onNodeWithText(text)

    private fun microphone() =
        compose.onNode(hasContentDescription("Record a voice note") or hasContentDescription("Send voice note"))

    private fun hold() {
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun choose(message: String, item: String) {
        message(message).performTouchInput { longClick() }
        compose.waitForIdle()
        compose.press(item)
    }

    private fun show(values: @Composable () -> ConversationValues) = compose.setContent {
        WorkplaceTheme(calmMotion = true) { ConversationPage(PageState.Ready(values()), onAction = { did += it }) }
    }

    /** Records as the app would: from the start until it is sent or cancelled. */
    private fun showRecording() {
        var recording by mutableStateOf<VoiceRecording?>(null)
        compose.setContent {
            val chat = directChatSample().run { copy(writing = writing.copy(recording = recording)) }
            WorkplaceTheme(calmMotion = true) {
                ConversationPage(
                    PageState.Ready(chat),
                    onAction = {
                        did += it
                        if (it is ConversationAction.Voice) {
                            recording = if (it.action == VoiceAction.Start) VoiceRecording(0) else null
                        }
                    }
                )
            }
        }
    }

    private fun assertDid(vararg actions: ConversationAction) = assertThat(did).containsExactly(*actions).inOrder()

    private companion object {
        const val QUESTION = "How does the terrace look?"
        const val LOOK = "Can you look at it before the tasting?"
    }
}
