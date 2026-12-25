package space.thefive.workplace.feature.office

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
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.core.shell.rememberNavigator
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PHONE_HEIGHT
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertPageLooksRight
import space.thefive.workplace.feature.office.samples.emptyOfficeSample
import space.thefive.workplace.feature.office.samples.lookedForSample
import space.thefive.workplace.feature.office.samples.officeSample

@RunWith(ParameterizedRobolectricTestRunner::class)
class OfficePicturesTest(private val state: String, private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look, heights[state] ?: PHONE_HEIGHT)).around(compose)

    @Test
    fun `the page looks like its picture and can be read and used`() =
        compose.assertPageLooksRight("office-$state", look) { pages.getValue(state)() }

    companion object {
        /** Long enough to see all of a sheet, also at the largest text size. */
        private val heights = mapOf("person" to 1_100, "knocking" to 1_100, "room" to 1_300)

        private val pages: Map<String, @Composable () -> Unit> = mapOf(
            "people" to { Office(PageState.Ready(officeSample())) },
            "rooms" to { Office(PageState.Ready(officeSample()), OfficePlace(OfficeSection.Rooms)) },
            "all-people" to { Office(PageState.Ready(officeSample()), OfficePlace(stop = SheetStop.High)) },
            "floor" to { Office(PageState.Ready(lookedForSample()), OfficePlace(stop = SheetStop.Low)) },
            "first-day" to { Office(PageState.Ready(emptyOfficeSample())) },
            "loading" to { Office(PageState.Loading) },
            "problem" to { Office(PageState.Problem(stringResource(R.string.office_sample_problem), onRetry = {})) },
            "not-allowed" to { Office(PageState.NotAllowed) },
            "offline" to { Office(PageState.Ready(officeSample()), offline = true) },
            "person" to { Office(PageState.Ready(officeSample()), person("rana")) },
            "knocking" to { Office(PageState.Ready(lookedForSample()), person("theo")) },
            "person-out" to { Office(PageState.Ready(officeSample()), person("ines")) },
            "room" to { Office(PageState.Ready(officeSample()), room("long-table")) },
            "room-free" to { Office(PageState.Ready(officeSample()), room("sofas")) },
            "room-mine" to { Office(PageState.Ready(officeSample()), room("reception")) }
        )

        private fun person(id: String) = OfficePlace(detail = OfficeDetail.Person(id))

        private fun room(id: String) = OfficePlace(OfficeSection.Rooms, detail = OfficeDetail.Room(id))

        @Composable
        private fun Office(
            state: PageState<OfficeValues>,
            place: OfficePlace = OfficePlace(),
            offline: Boolean = false
        ) {
            val navigator = rememberNavigator().apply { openTab(Tab.Office) }
            val kept = remember { place }
            WorkplaceShell(navigator, offline) { OfficePage(state, onAction = {}, place = kept) }
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = pages.keys.flatMap { state -> Look.entries.map { arrayOf(state, it) } }
    }
}
