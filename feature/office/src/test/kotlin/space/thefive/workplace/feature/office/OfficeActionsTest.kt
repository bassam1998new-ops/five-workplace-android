package space.thefive.workplace.feature.office

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeDown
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
import space.thefive.workplace.core.testing.pressOnTop
import space.thefive.workplace.feature.office.samples.emptyOfficeSample
import space.thefive.workplace.feature.office.samples.officeSample

/** Everything a person can do in the office reaches the app, once and with the right thing. */
@RunWith(RobolectricTestRunner::class)
class OfficeActionsTest {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(Look.DAY, height = 1_400)).around(compose)

    private val did = mutableListOf<OfficeAction>()

    @Test
    fun `walks to a room`() {
        show { officeSample() }
        compose.press("Rooms")
        row("Sofas").performClick()
        compose.waitForIdle()
        compose.pressOnTop("Walk over")

        assertDid(OfficeAction.WalkToRoom("sofas"))
    }

    @Test
    fun `joins a meeting and opens what is planned`() {
        show { officeSample() }
        compose.press("Rooms")
        row("Long table").performClick()
        compose.waitForIdle()
        compose.pressOnTop("Join")
        row("Long table").performClick()
        compose.waitForIdle()
        compose.pressOnTop("Choosing the lights")

        assertDid(OfficeAction.JoinMeeting("long-table"), OfficeAction.OpenEvent("lights"))
    }

    @Test
    fun `does not walk to where one already is`() {
        show { officeSample() }
        compose.press("Rooms")
        row("Reception").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("You are here").assertIsNotEnabled()
        assertDid()
    }

    @Test
    fun `everything in the sheet of a person`() {
        show { officeSample() }
        listOf("Walk over", "Wave", "Message", "Call", "Open tasks", "Knock").forEach { contact ->
            row("Rana Aziz").performClick()
            compose.waitForIdle()
            compose.pressOnTop(contact)
        }

        assertDid(
            OfficeAction.WalkToPerson("rana"),
            OfficeAction.Wave("rana"),
            OfficeAction.Message("rana"),
            OfficeAction.Call("rana"),
            OfficeAction.OpenTasks("rana"),
            OfficeAction.Knock("rana")
        )
    }

    @Test
    fun `someone who is not in can only be written to`() {
        show { officeSample() }
        row("Ines Costa").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Knock").assertDoesNotExist()
        compose.pressOnTop("Message")

        assertDid(OfficeAction.Message("ines"))
    }

    @Test
    fun `the button of each row fits what the person does`() {
        show { officeSample() }
        compose.onAllNodesWithContentDescription("Walk over").onFirst().performClick()
        compose.onNodeWithContentDescription("Wave").performClick()
        compose.onNodeWithContentDescription("Message").performClick()

        assertDid(OfficeAction.WalkToPerson("sam"), OfficeAction.Wave("rana"), OfficeAction.Message("theo"))
    }

    @Test
    fun `opens the account and an agent on the floor`() {
        show { officeSample() }
        compose.press("Your account")
        compose.onNodeWithText("Needs you").performClick()

        assertDid(OfficeAction.OpenAccount, OfficeAction.OpenAgent("scout"))
    }

    @Test
    fun `a room on the floor opens its sheet`() {
        show { officeSample() }
        compose.onAllNodesWithText("Test kitchen").onFirst().performClick()
        compose.waitForIdle()
        compose.pressOnTop("Walk over")

        assertDid(OfficeAction.WalkToRoom("kitchen"))
    }

    @Test
    fun `the floor button shows all rooms`() {
        show { officeSample() }
        compose.press("Ground floor")

        row("Terrace").assertIsDisplayed()
    }

    @Test
    fun `the sheet is pulled up and down, and by its handle`() {
        show { officeSample() }
        compose.onNodeWithContentDescription("Show more").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Show less").performTouchInput { swipeDown(endY = bottom + 1_000f) }
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Show more").assertIsDisplayed()
        row("Sam Porter").assertIsNotDisplayed()
        compose.press("People")
        row("Sam Porter").assertIsDisplayed()
    }

    @Test
    fun `finds the person again after the floor was dragged away`() {
        show { officeSample() }
        val you = compose.onNodeWithText("You")
        val before = you.getUnclippedBoundsInRoot()
        compose.onRoot().performTouchInput { swipe(Offset(300f, 300f), Offset(100f, 300f)) }
        compose.waitForIdle()
        assertThat(you.getUnclippedBoundsInRoot()).isNotEqualTo(before)
        compose.press("Find me")

        assertThat(you.getUnclippedBoundsInRoot()).isEqualTo(before)
    }

    @Test
    fun `says hello while nobody else is in`() {
        show { emptyOfficeSample() }
        compose.press("Say hello in chat")

        assertDid(OfficeAction.SayHello)
    }

    private fun row(title: String) =
        compose.onNode(hasText(title) and hasClickAction() and hasAnyAncestor(hasScrollToIndexAction()))

    private fun show(values: @Composable () -> OfficeValues) = compose.setContent {
        WorkplaceTheme(calmMotion = true) { OfficePage(PageState.Ready(values()), onAction = { did += it }) }
    }

    private fun assertDid(vararg actions: OfficeAction) = assertThat(did).isEqualTo(actions.toList())
}
