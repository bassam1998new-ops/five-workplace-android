package space.thefive.workplace.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
import space.thefive.workplace.feature.settings.samples.connectedSample
import space.thefive.workplace.feature.settings.samples.nothingConnectedSample

@RunWith(RobolectricTestRunner::class)
class ConnectsActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 1_200)).around(compose)

    private val did = mutableListOf<ConnectsAction>()

    private fun show(values: @Composable () -> ConnectsValues) = compose.setContent {
        WorkplaceTheme { ConnectsPage(PageState.Ready(values()), onBack = {}, onAction = { did += it }) }
    }

    @Test
    fun `each button says what it connects and asks for just that`() {
        show { nothingConnectedSample }
        listOf("Add, The Five HR", "Connect, Google Calendar", "Connect, Outlook", "Connect, Claude", "Add key, OpenAI")
            .forEach(compose::press)

        assertThat(did).containsExactlyElementsIn(Service.entries.map(ConnectsAction::Connect)).inOrder()
    }

    @Test
    fun `what is connected opens, but the HR app has nothing to change here`() {
        show { connectedSample() }
        compose.onNode(hasText("The Five HR")).assertHasNoClickAction()
        listOf("Google Calendar", "Claude", "OpenAI").forEach(compose::press)

        assertThat(did)
            .containsExactlyElementsIn(listOf(Service.Google, Service.Claude, Service.OpenAi).map(ConnectsAction::Open))
            .inOrder()
    }

    @Test
    fun `someone who may not add the HR app gets no button for it`() {
        show { nothingConnectedSample.copy(mayAddHr = false) }

        compose.onNode(hasText("The Five HR")).assertExists()
        compose.onNode(hasText("Add")).assertDoesNotExist()
    }

    @Test
    fun `a calendar that stopped is connected again from the notice`() {
        show { connectedSample().copy(google = CalendarLink.Stopped) }
        compose.onNode(hasText("Google Calendar")).assertHasNoClickAction()
        compose.onNode(hasText("Claude")).assertHasClickAction()
        compose.press("Connect again")

        assertThat(did).containsExactly(ConnectsAction.Connect(Service.Google))
    }
}
