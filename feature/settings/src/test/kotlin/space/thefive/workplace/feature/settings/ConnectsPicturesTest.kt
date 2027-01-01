package space.thefive.workplace.feature.settings

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.SearchPage
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.core.shell.rememberNavigator
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertPageLooksRight
import space.thefive.workplace.feature.settings.samples.connectedSample
import space.thefive.workplace.feature.settings.samples.nothingConnectedSample

@RunWith(ParameterizedRobolectricTestRunner::class)
class ConnectsPicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, LONG)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight(state, look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of the page, also at the largest text size. */
        private const val LONG = 1_200

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "connects" to { Connects(PageState.Ready(connectedSample())) },
            "connects-new" to { Connects(PageState.Ready(nothingConnectedSample)) },
            "connects-member" to { Connects(PageState.Ready(connectedSample().copy(mayAddHr = false, key = null))) },
            "connects-stopped" to {
                Connects(PageState.Ready(connectedSample().copy(google = CalendarLink.Stopped)))
            },
            "connects-loading" to { Connects(PageState.Loading) },
            "connects-problem" to {
                Connects(PageState.Problem(stringResource(R.string.settings_sample_problem), onRetry = {}))
            },
            "connects-offline" to { Connects(PageState.Ready(connectedSample()), offline = true) }
        )

        @Composable
        private fun Connects(state: PageState<ConnectsValues>, offline: Boolean = false) {
            val navigator = rememberNavigator().apply { open(SearchPage) }
            WorkplaceShell(navigator, offline) { ConnectsPage(state, onBack = {}, onAction = {}) }
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
