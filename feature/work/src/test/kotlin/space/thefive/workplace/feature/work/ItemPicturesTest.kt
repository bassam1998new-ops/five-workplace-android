package space.thefive.workplace.feature.work

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.design.InviteAnswer
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.ItemPage
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.core.shell.rememberNavigator
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PHONE_HEIGHT
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertPageLooksRight
import space.thefive.workplace.feature.work.samples.busyTaskSample
import space.thefive.workplace.feature.work.samples.diningRoomSample
import space.thefive.workplace.feature.work.samples.eventSample
import space.thefive.workplace.feature.work.samples.newProjectSample
import space.thefive.workplace.feature.work.samples.othersTaskSample
import space.thefive.workplace.feature.work.samples.planSample
import space.thefive.workplace.feature.work.samples.platesSample
import space.thefive.workplace.feature.work.samples.projectSample
import space.thefive.workplace.feature.work.samples.rana
import space.thefive.workplace.feature.work.samples.taskSample
import space.thefive.workplace.feature.work.samples.wholeDayEventSample

/** The pages of one task, one project and one event, and what opens over them. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class ItemPicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, heights[state] ?: PHONE_HEIGHT)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight(state, look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of the page, also at the largest text size. */
        private val heights =
            mapOf("task" to 1_300, "task-busy" to 1_800, "project" to 2_400, "event" to 1_300, "get-back" to 1_200)

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "task" to { Task(PageState.Ready(taskSample())) },
            "task-busy" to { Task(PageState.Ready(busyTaskSample())) },
            "task-others" to { Task(PageState.Ready(othersTaskSample())) },
            "task-read-only" to {
                Task(PageState.Ready(taskSample().run { copy(task = platesSample().copy(mayChange = false)) }))
            },
            "task-done" to { Task(PageState.Ready(taskSample().run { copy(task = task.copy(done = true)) })) },
            "task-loading" to { Task(PageState.Loading) },
            "task-problem" to {
                Task(PageState.Problem(stringResource(R.string.work_sample_problem), onRetry = {}))
            },
            "task-gone" to { Task(PageState.Gone) },
            "task-not-allowed" to { Task(PageState.NotAllowed) },
            "task-offline" to { Task(PageState.Ready(taskSample()), offline = true) },
            "task-due" to { Task(PageState.Ready(taskSample()), TaskOverlay.Due) },
            "task-who" to { Task(PageState.Ready(taskSample()), TaskOverlay.Who) },
            "project" to { Project(PageState.Ready(projectSample())) },
            "project-new" to { Project(PageState.Ready(newProjectSample())) },
            "project-loading" to { Project(PageState.Loading) },
            "project-problem" to {
                Project(PageState.Problem(stringResource(R.string.work_sample_problem), onRetry = {}))
            },
            "project-gone" to { Project(PageState.Gone) },
            "project-private" to { Project(PageState.NotAllowed, access = AccessAsk(rana().shortName)) },
            "project-asked" to { Project(PageState.NotAllowed, access = AccessAsk(rana().shortName, asked = true)) },
            "project-offline" to { Project(PageState.Ready(projectSample()), offline = true) },
            "get-back" to { GetBack(planSample()) },
            "get-back-done" to {
                GetBack(planSample().run { copy(steps = steps.map { it.copy(done = true) }) }, behind = 0)
            },
            "event" to { Event(PageState.Ready(eventSample())) },
            "event-live" to {
                Event(PageState.Ready(eventSample().copy(answer = InviteAnswer.Going, live = true)))
            },
            "event-whole-day" to { Event(PageState.Ready(wholeDayEventSample())) },
            "event-loading" to { Event(PageState.Loading) },
            "event-problem" to {
                Event(PageState.Problem(stringResource(R.string.work_sample_problem), onRetry = {}))
            },
            "event-gone" to { Event(PageState.Gone) },
            "event-not-allowed" to { Event(PageState.NotAllowed) },
            "event-offline" to { Event(PageState.Ready(eventSample()), offline = true) }
        )

        @Composable
        private fun Task(state: PageState<TaskValues>, overlay: TaskOverlay? = null, offline: Boolean = false) =
            InApp(offline) { TaskPage(state, {}, {}, overlay, {}) }

        @Composable
        private fun Project(state: PageState<ProjectValues>, access: AccessAsk? = null, offline: Boolean = false) =
            InApp(offline) { ProjectPage(state, {}, {}, access = access) }

        @Composable
        private fun Event(state: PageState<EventValues>, offline: Boolean = false) =
            InApp(offline) { EventPage(state, {}, {}) }

        @Composable
        private fun GetBack(plan: GetBackPlan, behind: Int = 9) = InApp(offline = false) {
            GetBackSheet(true, diningRoomSample().copy(daysBehind = behind), plan, onClose = {}, onDo = {})
        }

        @Composable
        private fun InApp(offline: Boolean, page: @Composable () -> Unit) {
            val navigator = rememberNavigator().apply { open(ItemPage(ItemKind.Task, "1")) }
            WorkplaceShell(navigator, offline) { page() }
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
