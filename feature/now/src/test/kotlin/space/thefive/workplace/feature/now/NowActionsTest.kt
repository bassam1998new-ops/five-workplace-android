package space.thefive.workplace.feature.now

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.feature.now.samples.clearNowSample
import space.thefive.workplace.feature.now.samples.firstDaySample
import space.thefive.workplace.feature.now.samples.hoursPageSample
import space.thefive.workplace.feature.now.samples.hoursSample
import space.thefive.workplace.feature.now.samples.lateSample
import space.thefive.workplace.feature.now.samples.meSample
import space.thefive.workplace.feature.now.samples.nowSample
import space.thefive.workplace.feature.now.samples.nowWith
import space.thefive.workplace.feature.now.samples.questionSample
import space.thefive.workplace.feature.now.samples.readySample

/** Everything a person can do on Now reaches the app, once and with the right thing. */
@RunWith(RobolectricTestRunner::class)
class NowActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 1_800)).around(compose)

    private val did = mutableListOf<NowAction>()

    @Test
    fun `opens the account, the notifications and Dina, and walks over to the meeting`() {
        show { nowSample() }
        press("Your account")
        press("Notifications")
        press("Ask Dina")
        press("Walk over")

        assertDid(
            NowAction.OpenAccount,
            NowAction.OpenNotifications,
            NowAction.AskDina,
            NowAction.WalkOver("live")
        )
    }

    @Test
    fun `approves, sends back and opens finished work`() {
        show { nowWith(readySample()) }
        press("Approve")
        press("Send back")
        press("Spring menu text, two languages")

        assertDid(NowAction.Approve("menu"), NowAction.SendBack("menu"), NowAction.OpenDecision("menu"))
    }

    @Test
    fun `puts a decision off by dragging it away, and approves by dragging it on`() {
        show { nowWith(readySample()) }
        val card = compose.onNode(hasText("Spring menu text, two languages") and hasClickAction())
        card.performTouchInput { swipeLeft() }
        compose.waitForIdle()
        card.performTouchInput { swipeRight() }
        compose.waitForIdle()

        assertDid(NowAction.PutOff("menu"), NowAction.Approve("menu"))
    }

    @Test
    fun `answers a question, or looks at the work first`() {
        show { nowWith(questionSample()) }
        press("Thursday evening")
        compose.onNode(hasText("Order the new oven") and hasClickAction()).performTouchInput { swipeRight() }
        compose.waitForIdle()

        assertDid(NowAction.Answer("oven", answer = 1), NowAction.OpenDecision("oven"))
    }

    @Test
    fun `asks about a late task or moves it`() {
        show { nowWith(lateSample()) }
        press("Ask Rana")
        press("Move to Monday")

        assertDid(NowAction.AskLate("plates"), NowAction.MoveLate("plates", DayOfWeek.MONDAY))
    }

    @Test
    fun `sends or opens the hours`() {
        show { nowWith(hoursSample()) }
        press("Send 29h")
        press("Open")

        assertDid(NowAction.SendHours("hours"), NowAction.OpenDecision("hours"))
    }

    @Test
    fun `finishes, opens and times a task`() {
        show { clearNowSample().copy(tasks = nowSample().tasks) }
        val title = "Call the flower shop about the opening evening"
        press("Done: $title")
        press("Start the timer for $title")
        press(title)

        assertDid(
            NowAction.FinishTask("flowers"),
            NowAction.RunTimer("flowers", run = true),
            NowAction.OpenTask("flowers")
        )
    }

    @Test
    fun `answers an invitation and opens an event`() {
        show { clearNowSample().copy(events = nowSample().events) }
        press("Decline")
        press("Accept")
        press("Table layout")

        assertDid(
            NowAction.AnswerInvite("layout", going = false),
            NowAction.AnswerInvite("layout", going = true),
            NowAction.OpenEvent("layout")
        )
    }

    @Test
    fun `the first day leads to the chat and the office`() {
        show { firstDaySample() }
        press("Say hello")
        press("Look around the office")

        assertDid(NowAction.TakeFirstStep(FirstStep.SayHello), NowAction.TakeFirstStep(FirstStep.LookAround))
    }

    @Test
    fun `pulling the page down asks for it again`() {
        show { clearNowSample() }
        compose.onNodeWithText("All clear").performTouchInput { swipeDown(endY = 900f) }
        compose.waitForIdle()

        assertDid(NowAction.Refresh)
    }

    @Test
    fun `sends last week's hours, and only once`() {
        var values by mutableStateOf(false)
        var sent = 0
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                HoursPage(PageState.Ready(hoursPageSample(sent = values)), onBack = {}, onSend = {
                    sent++
                    values = true
                })
            }
        }
        press("Send to Rana")

        assertThat(sent).isEqualTo(1)
        compose.onNodeWithText("Send to Rana").assertDoesNotExist()
        compose.onNodeWithText("Sent to Rana").assertIsDisplayed()
    }

    private fun show(values: @Composable () -> NowValues) = compose.setContent {
        WorkplaceTheme(calmMotion = true) { NowPage(PageState.Ready(values()), meSample(), onAction = { did += it }) }
    }

    private fun press(name: String) {
        compose.onNode((hasText(name) or hasContentDescription(name)) and hasClickAction()).performClick()
        compose.waitForIdle()
    }

    private fun assertDid(vararg actions: NowAction) = assertThat(did).containsExactlyElementsIn(actions).inOrder()
}
