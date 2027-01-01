package space.thefive.workplace.feature.now

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import java.time.LocalTime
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
import space.thefive.workplace.feature.now.samples.busyNowSample
import space.thefive.workplace.feature.now.samples.clearNowSample
import space.thefive.workplace.feature.now.samples.firstDaySample
import space.thefive.workplace.feature.now.samples.hoursPageSample
import space.thefive.workplace.feature.now.samples.hoursSample
import space.thefive.workplace.feature.now.samples.lateSample
import space.thefive.workplace.feature.now.samples.meSample
import space.thefive.workplace.feature.now.samples.nowSample
import space.thefive.workplace.feature.now.samples.nowWith
import space.thefive.workplace.feature.now.samples.questionSample
import space.thefive.workplace.feature.now.samples.stuckSample

@RunWith(ParameterizedRobolectricTestRunner::class)
class NowPicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, heights[state] ?: PHONE_HEIGHT)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight("now-$state", look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of the page, also at the largest text size. */
        private val heights = mapOf("normal" to 1_800, "busy" to 2_300)

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "normal" to { Now(PageState.Ready(nowSample())) },
            "in-the-app" to { Now(PageState.Ready(nowSample())) },
            "busy" to { Now(PageState.Ready(busyNowSample())) },
            "question" to { Now(PageState.Ready(nowWith(questionSample()))) },
            "stuck" to { Now(PageState.Ready(nowWith(stuckSample()))) },
            "late" to { Now(PageState.Ready(nowWith(lateSample()))) },
            "hours" to { Now(PageState.Ready(nowWith(hoursSample()))) },
            "clear" to { Now(PageState.Ready(clearNowSample())) },
            "first-day" to { Now(PageState.Ready(firstDaySample(FirstStep.SayHello))) },
            "first-day-done" to { Now(PageState.Ready(firstDaySample(*FirstStep.entries.toTypedArray()))) },
            "loading" to { Now(PageState.Loading) },
            "problem" to { Now(PageState.Problem(stringResource(R.string.now_sample_problem), onRetry = {})) },
            "problem-again" to {
                Now(PageState.Problem(stringResource(R.string.now_sample_problem_again), onRetry = {}, onHelp = {}))
            },
            "slow" to { Now(PageState.Slow(onRetry = {})) },
            "nothing-saved" to { Now(PageState.Offline(onRetry = {}), offline = true) },
            "saved" to { Now(PageState.Ready(nowSample(), savedAt = LocalTime.of(10, 58)), offline = true) },
            "empty" to { Now(PageState.Ready(NowValues())) },
            "not-allowed" to { Now(PageState.NotAllowed) },
            "offline" to { Now(PageState.Ready(clearNowSample()), offline = true) },
            "hours-page" to { Hours(PageState.Ready(hoursPageSample())) },
            "hours-page-sent" to { Hours(PageState.Ready(hoursPageSample(sent = true))) },
            "hours-page-loading" to { Hours(PageState.Loading) }
        )

        @Composable
        private fun Now(state: PageState<NowValues>, offline: Boolean = false) {
            val waiting = (state as? PageState.Ready)?.value?.waiting ?: 0
            WorkplaceShell(rememberNavigator(), offline, waiting = mapOf(Tab.Now to waiting)) {
                NowPage(state, meSample(), onAction = {})
            }
        }

        @Composable
        private fun Hours(state: PageState<HoursValues>) = HoursPage(state, onBack = {}, onSend = {})

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
