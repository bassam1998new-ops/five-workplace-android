package space.thefive.workplace.feature.now

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.core.shell.rememberNavigator
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.feature.now.samples.nowSample

/** On a phone of the usual height the page is longer than the screen, with an invitation as its last row. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class NowScrollTest(look: Look) {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look)).around(compose)

    @Test
    fun `the last row can be scrolled clear of Dina`() {
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                WorkplaceShell(rememberNavigator(), offline = false) {
                    val sample = nowSample()
                    NowPage(PageState.Ready(sample.copy(events = sample.events.take(1))), onAction = {})
                }
            }
        }
        repeat(4) {
            compose.onNode(hasScrollToIndexAction()).performTouchInput { swipeUp() }
            compose.waitForIdle()
        }
        val accept = compose.onNodeWithText("Accept").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val dina = compose.onNodeWithContentDescription("Ask Dina").assertIsDisplayed().fetchSemanticsNode()

        compose.onNodeWithText("need you").assertDoesNotExist()
        assertThat(accept.bottom).isAtMost(dina.boundsInRoot.top)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun looks(): List<Look> = listOf(Look.DAY, Look.LARGEST_TEXT)
    }
}
