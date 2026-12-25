package space.thefive.workplace.feature.work

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.press
import space.thefive.workplace.core.testing.pressOnTop
import space.thefive.workplace.core.testing.write
import space.thefive.workplace.feature.work.samples.memberWorkSample
import space.thefive.workplace.feature.work.samples.workSample

/** Everything a person can do on Work reaches the app, once and with the right thing. */
@RunWith(RobolectricTestRunner::class)
class WorkActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 1_800)).around(compose)

    private val did = mutableListOf<WorkAction>()

    @Test
    fun `opens the search and the account`() {
        show { workSample() }
        compose.press("Search")
        compose.press("Your account")

        assertDid(WorkAction.Search, WorkAction.OpenAccount)
    }

    @Test
    fun `finishes, times and opens a task`() {
        show { workSample() }
        compose.press("Done: $GUESTS")
        compose.press("Start the timer for $GUESTS")
        compose.press(GUESTS)

        assertDid(
            TaskAction.Finish("guests", done = true),
            TaskAction.RunTimer("guests", run = true),
            TaskAction.Open("guests")
        )
    }

    @Test
    fun `dragging a task away finishes it, and the other way moves it to later`() {
        show { workSample() }
        val row = compose.onNode(hasText(GUESTS) and hasClickAction())
        row.performTouchInput { swipeRight() }
        compose.waitForIdle()
        row.performTouchInput { swipeLeft() }
        compose.waitForIdle()

        assertDid(TaskAction.Finish("guests", done = true), TaskAction.MoveLater("guests"))
    }

    @Test
    fun `shows the tasks of one person or of everyone`() {
        show { workSample() }
        compose.onNodeWithText(PLATES).assertDoesNotExist()
        compose.press("Rana")
        compose.onNodeWithText(PLATES).assertExists()
        compose.onNodeWithText(GUESTS).assertDoesNotExist()
        compose.press("Everyone")
        compose.onNodeWithText(GUESTS).assertExists()
    }

    @Test
    fun `holding a task selects it, and the bar acts on all that are selected`() {
        show { workSample() }
        val tools = listOf("Done", "Move to Monday", "Delete")
        tools.forEach { tool ->
            compose.onNode(hasText(GUESTS) and hasClickAction()).performTouchInput { longClick() }
            compose.waitForIdle()
            compose.press(SIGN)
            compose.press(tool)
        }

        val both = setOf("guests", "sign")
        assertDid(
            WorkAction.FinishTasks(both),
            WorkAction.MoveTasks(both, LocalDate.of(2026, 11, 23)),
            WorkAction.DeleteTasks(both)
        )
        compose.onNodeWithText("Work").assertExists()
    }

    @Test
    fun `adds a task for someone, for a day and in a project`() {
        show { workSample() }
        compose.press("New")
        compose.press("Task")
        compose.write("Water the plants ")
        compose.press("Wed 25")
        compose.pressOnTop("Opening evening")
        compose.pressOnTop("Sam")
        compose.press("Add")

        assertDid(
            WorkAction.AddTask(NewTask("Water the plants", LocalDate.of(2026, 11, 25), project = "opening", "sam"))
        )
    }

    @Test
    fun `a task or a project without words cannot be added`() {
        show { workSample() }
        compose.press("New")
        compose.press("Task")
        compose.onNodeWithText("Add").assertIsNotEnabled()
    }

    @Test
    fun `makes a project with a colour and people`() {
        show { workSample() }
        compose.press("New")
        compose.press("Project")
        compose.onNodeWithText("Create").assertIsNotEnabled()
        compose.write("Winter menu")
        compose.press("Green")
        compose.pressOnTop("Rana")
        compose.press("Create")

        assertDid(WorkAction.AddProject(NewProject("Winter menu", SoftColour.Mint, setOf("rana"))))
    }

    @Test
    fun `starts a timer from the choices`() {
        show { workSample() }
        compose.press("New")
        compose.press("Timer")
        compose.pressOnTop(SIGN)

        assertDid(TaskAction.RunTimer("sign", run = true))
    }

    @Test
    fun `someone who does not lead asks for work and sees no way to make a project`() {
        show { memberWorkSample() }
        compose.press("New")
        compose.onNode(hasText("Project") and hasClickAction()).assertDoesNotExist()
        compose.press("Ask for work")

        assertDid(WorkAction.AskForWork)
    }

    @Test
    fun `opens a project`() {
        show { workSample() }
        compose.press("Projects")
        compose.press("Garden terrace")

        assertDid(WorkAction.OpenProject("terrace"))
    }

    @Test
    fun `answers an invitation, and opens an event and a task of the day`() {
        show(WorkSection.Calendar) { workSample() }
        compose.press("Decline")
        compose.press("Accept")
        compose.press("Table layout")
        compose.press(FLOWERS)
        compose.press("Done: $FLOWERS")

        assertDid(
            WorkAction.AnswerInvite("layout", going = false),
            WorkAction.AnswerInvite("layout", going = true),
            WorkAction.OpenEvent("layout"),
            TaskAction.Open("flowers"),
            TaskAction.Finish("flowers", done = true)
        )
    }

    @Test
    fun `pulling the page down asks for it again`() {
        show { workSample() }
        compose.onNodeWithText("Today").performTouchInput { swipeDown(endY = 900f) }
        compose.waitForIdle()

        assertDid(WorkAction.Refresh)
    }

    private fun show(section: WorkSection = WorkSection.Tasks, values: @Composable () -> WorkValues) =
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                WorkPage(PageState.Ready(values()), onAction = { did += it }, section = section)
            }
        }

    private fun assertDid(vararg actions: WorkAction) = assertThat(did).containsExactlyElementsIn(actions).inOrder()

    private companion object {
        const val FLOWERS = "Call the flower shop about the opening evening"
        const val GUESTS = "Check the guest list"
        const val SIGN = "Renew the sign for the street"
        const val PLATES = "Choose the new plates"
    }
}
