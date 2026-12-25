package space.thefive.workplace.feature.work

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import java.time.LocalDate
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
import space.thefive.workplace.feature.work.samples.busyWorkSample
import space.thefive.workplace.feature.work.samples.emptyWorkSample
import space.thefive.workplace.feature.work.samples.memberWorkSample
import space.thefive.workplace.feature.work.samples.workSample

@RunWith(ParameterizedRobolectricTestRunner::class)
class WorkPicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, heights[state] ?: PHONE_HEIGHT)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight("work-$state", look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of the page, also at the largest text size. */
        private val heights = mapOf("tasks-busy" to 2_600, "projects" to 1_300, "calendar-busy" to 1_400)

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "tasks" to { Work(PageState.Ready(workSample())) },
            "tasks-busy" to { Work(PageState.Ready(busyWorkSample())) },
            "tasks-everyone" to {
                Work(PageState.Ready(workSample()), remember { WorkPlace().apply { whose = null } })
            },
            "tasks-member" to {
                Work(PageState.Ready(memberWorkSample()), remember { WorkPlace().apply { whose = null } })
            },
            "tasks-all-done" to {
                val work = workSample()
                Work(PageState.Ready(work.copy(tasks = work.tasks.take(1).map { it.copy(done = true) })))
            },
            "tasks-selected" to {
                Work(
                    PageState.Ready(workSample()),
                    remember { WorkPlace().apply { selected = setOf("flowers", "sign") } }
                )
            },
            "tasks-first-day" to { Work(PageState.Ready(emptyWorkSample())) },
            "projects" to { Work(PageState.Ready(workSample()), at(WorkSection.Projects)) },
            "projects-first-day" to { Work(PageState.Ready(emptyWorkSample()), at(WorkSection.Projects)) },
            "calendar" to { Work(PageState.Ready(workSample()), at(WorkSection.Calendar)) },
            "calendar-busy" to { Work(PageState.Ready(busyWorkSample()), at(WorkSection.Calendar)) },
            "calendar-first-day" to { Work(PageState.Ready(emptyWorkSample()), at(WorkSection.Calendar)) },
            "calendar-weekend" to {
                Work(
                    PageState.Ready(workSample()),
                    remember { WorkPlace(WorkSection.Calendar).apply { day = LocalDate.of(2026, 11, 21) } }
                )
            },
            "loading" to { Work(PageState.Loading) },
            "problem" to { Work(PageState.Problem(stringResource(R.string.work_sample_problem), onRetry = {})) },
            "not-allowed" to { Work(PageState.NotAllowed) },
            "offline" to { Work(PageState.Ready(workSample()), offline = true) },
            "choices" to { Work(PageState.Ready(workSample()), over(WorkOverlay.Choices)) },
            "choices-member" to { Work(PageState.Ready(memberWorkSample()), over(WorkOverlay.Choices)) },
            "new-task" to { Work(PageState.Ready(workSample()), over(WorkOverlay.NewTask)) },
            "new-task-first-day" to { Work(PageState.Ready(emptyWorkSample()), over(WorkOverlay.NewTask)) },
            "new-project" to { Work(PageState.Ready(workSample()), over(WorkOverlay.NewProject)) },
            "pick-timer" to { Work(PageState.Ready(workSample()), over(WorkOverlay.PickTimer)) },
            "pick-timer-first-day" to { Work(PageState.Ready(emptyWorkSample()), over(WorkOverlay.PickTimer)) }
        )

        @Composable
        private fun at(section: WorkSection) = remember { WorkPlace(section) }

        @Composable
        private fun over(overlay: WorkOverlay) = remember { WorkPlace(overlay = overlay) }

        @Composable
        private fun Work(
            state: PageState<WorkValues>,
            place: WorkPlace = at(WorkSection.Tasks),
            offline: Boolean = false
        ) {
            val navigator = rememberNavigator().apply { openTab(Tab.Work) }
            WorkplaceShell(navigator, offline) { WorkPage(state, onAction = {}, place = place) }
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
