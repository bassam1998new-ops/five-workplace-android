package space.thefive.workplace.feature.work

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.InviteAnswer
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.press
import space.thefive.workplace.core.testing.write
import space.thefive.workplace.feature.work.samples.busyTaskSample
import space.thefive.workplace.feature.work.samples.eventSample
import space.thefive.workplace.feature.work.samples.othersTaskSample
import space.thefive.workplace.feature.work.samples.projectSample
import space.thefive.workplace.feature.work.samples.sampleCalendar
import space.thefive.workplace.feature.work.samples.taskSample

/** Everything a person can do on the page of a task, a project or an event reaches the app. */
@RunWith(RobolectricTestRunner::class)
class ItemActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 2_000)).around(compose)

    private val did = mutableListOf<Any>()

    @Test
    fun `changes what a task says`() {
        showTask { taskSample() }
        compose.press("Today")
        compose.press("Thursday, November 26")
        compose.press("Opening evening")
        compose.press("You")
        compose.press("Sam")
        compose.press("High")

        assertDid(
            TaskPageAction.SetDue(LocalDate.of(2026, 11, 26)),
            TaskPageAction.OpenProject("opening"),
            TaskPageAction.GiveTo("sam"),
            TaskPageAction.SetHigh(false)
        )
    }

    @Test
    fun `times a task, checks and adds steps and finishes it`() {
        showTask { busyTaskSample().copy(source = taskSample().source) }
        compose.press("Pause the timer for $FLOWERS")
        compose.press("Stop the timer")
        compose.press("Sam asked in opening-evening")
        compose.press("Scout is on it")
        compose.press("Done: Ask for the price")
        compose.write("Say thank you")
        compose.onNode(hasSetTextAction()).performImeAction()
        compose.press("Done")

        assertDid(
            TaskPageAction.RunTimer(false),
            TaskPageAction.StopTimer,
            TaskPageAction.OpenSource,
            TaskPageAction.OpenAgentWork("search"),
            TaskPageAction.CheckStep("price", done = true),
            TaskPageAction.AddStep("Say thank you"),
            TaskPageAction.Finish
        )
    }

    @Test
    fun `offers more ways to deal with a task`() {
        showTask { taskSample() }
        listOf("Ask for a check", "Move it a day").forEach {
            compose.press("More ways")
            compose.press(it)
        }
        compose.press("More ways")
        compose.press("Give to someone")
        compose.press("Lee")
        listOf("Share", "Copy link", "Delete").forEach {
            compose.press("More")
            compose.press(it)
        }

        assertDid(
            TaskPageAction.AskForCheck,
            TaskPageAction.MoveLater,
            TaskPageAction.GiveTo("lee"),
            TaskPageAction.Share,
            TaskPageAction.CopyLink,
            TaskPageAction.Delete
        )
    }

    @Test
    fun `asks about the task of someone else, and opens a finished one again`() {
        var values by mutableStateOf(false)
        showTask { if (values) taskSample().run { copy(task = task.copy(done = true)) } else othersTaskSample() }
        compose.press("Ask Rana")
        values = true
        compose.press("Open again")

        assertDid(TaskPageAction.Ask, TaskPageAction.OpenAgain)
    }

    @Test
    fun `a task that may not be changed offers no change`() {
        showTask { taskSample().run { copy(task = task.copy(mayChange = false)) } }
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.press("More")
        compose.onNodeWithText("Delete").assertDoesNotExist()
    }

    @Test
    fun `goes everywhere a project leads`() {
        showProject { PageState.Ready(projectSample()) }
        compose.press("Share")
        compose.press("Check the guest list")
        compose.press("Rana, Free")
        compose.press("dining-room")

        assertDid(
            ProjectAction.Share,
            TaskAction.Open("guests"),
            ProjectAction.OpenPerson("rana"),
            ProjectAction.OpenChat("room-talk")
        )
    }

    @Test
    fun `picks how to get a project back on time`() {
        showProject { PageState.Ready(projectSample()) }
        compose.press("Get it back")
        compose.onNodeWithText("Pick one").assertIsNotEnabled()
        compose.press("Sam and Theo set up the last tables")
        compose.press("Do it, 4 days left")

        assertDid(ProjectAction.DoPlan(setOf("share")))
    }

    @Test
    fun `adds a task to the project that is open`() {
        showProject { PageState.Ready(projectSample()) }
        compose.press("Task")
        compose.write("Order the chairs")
        compose.press("Add")

        assertDid(ProjectAction.AddNewTask(NewTask("Order the chairs", sampleCalendar.today, "room", "nour")))
    }

    @Test
    fun `asks for access to a private project, once`() {
        showProject { PageState.NotAllowed }
        compose.press("Ask Rana for access")
        assertDid(ProjectAction.AskForAccess)
    }

    @Test
    fun `answers, joins and looks into an event`() {
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                EventPage(PageState.Ready(eventSample().copy(live = true)), onBack = {}, onAction = { did += it })
            }
        }
        listOf("Going", "Maybe", "No", "Garden room", "Sam", "Remind me", "Walk over").forEach(compose::press)

        assertDid(
            EventAction.Answer(InviteAnswer.Going),
            EventAction.Answer(InviteAnswer.Maybe),
            EventAction.Answer(InviteAnswer.Declined),
            EventAction.OpenRoom("garden"),
            EventAction.OpenPerson("sam"),
            EventAction.Remind(false),
            EventAction.WalkOver
        )
    }

    @Test
    fun `back leaves the page`() {
        var left = 0
        compose.setContent {
            WorkplaceTheme(calmMotion = true) { EventPage(PageState.Gone, onBack = { left++ }, onAction = {}) }
        }
        compose.press("Back")

        assertThat(left).isEqualTo(1)
    }

    private fun showTask(values: @Composable () -> TaskValues) = compose.setContent {
        WorkplaceTheme(calmMotion = true) {
            TaskPage(PageState.Ready(values()), onBack = {}, onAction = { did += it })
        }
    }

    private fun showProject(state: @Composable () -> PageState<ProjectValues>) = compose.setContent {
        WorkplaceTheme(calmMotion = true) {
            ProjectPage(
                state = state(),
                onBack = {},
                onAction = { did += it },
                access = AccessAsk("Rana")
            )
        }
    }

    private fun assertDid(vararg actions: Any) = assertThat(did).containsExactlyElementsIn(actions).inOrder()

    private companion object {
        const val FLOWERS = "Call the flower shop about the opening evening"
    }
}
