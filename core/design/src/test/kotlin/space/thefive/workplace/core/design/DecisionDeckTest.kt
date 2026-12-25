package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class DecisionDeckTest {
    @get:Rule
    val compose = createComposeRule()

    private val chosen = mutableListOf<Pair<String, WorkplaceDecisionChoice>>()
    private val first = decision("first", "Check the page")
    private val second = decision("second", "Sign the lease")

    private fun decision(key: String, title: String) = WorkplaceDecision(
        key = key,
        tone = WorkplaceTone.Peach,
        label = "Ready",
        icon = R.drawable.design_ic_visibility,
        title = title,
        mainAction = "Approve",
        otherAction = "Send back"
    )

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { WorkplaceTheme(calmMotion = true) { content() } }
    }

    private fun showDeck(vararg decisions: WorkplaceDecision, direction: LayoutDirection = LayoutDirection.Ltr) = show {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            WorkplaceDecisionDeck(decisions.toList(), onChoose = { key, choice -> chosen += key to choice })
        }
    }

    /** Slow enough that only the distance can decide. */
    private fun drag(title: String, distance: Dp) {
        compose.onNodeWithText(title).performTouchInput {
            swipe(start = center, end = center + Offset(distance.toPx(), 0f), durationMillis = 1_000)
        }
        compose.waitForIdle()
    }

    @Test
    fun `dragging towards the end does the main action`() {
        showDeck(first)

        drag("Check the page", 180.dp)

        assertThat(chosen).containsExactly("first" to WorkplaceDecisionChoice.Main)
    }

    @Test
    fun `dragging towards the start puts the decision off`() {
        showDeck(first)

        drag("Check the page", (-180).dp)

        assertThat(chosen).containsExactly("first" to WorkplaceDecisionChoice.Later)
    }

    @Test
    fun `in Arabic the two directions mirror`() {
        showDeck(first, direction = LayoutDirection.Rtl)

        drag("Check the page", (-180).dp)
        drag("Check the page", 180.dp)

        assertThat(chosen)
            .containsExactly("first" to WorkplaceDecisionChoice.Main, "first" to WorkplaceDecisionChoice.Later)
            .inOrder()
    }

    @Test
    fun `a short drag springs back and chooses nothing`() {
        showDeck(first)
        val before = compose.onNodeWithText("Check the page").fetchSemanticsNode().positionInRoot

        drag("Check the page", 70.dp)

        assertThat(chosen).isEmpty()
        assertThat(compose.onNodeWithText("Check the page").fetchSemanticsNode().positionInRoot).isEqualTo(before)
    }

    @Test
    fun `both buttons report what they stand for`() {
        showDeck(first)

        compose.onNodeWithText("Send back").performClick()
        compose.onNodeWithText("Approve").performClick()
        compose.waitForIdle()

        assertThat(chosen)
            .containsExactly("first" to WorkplaceDecisionChoice.Other, "first" to WorkplaceDecisionChoice.Main)
            .inOrder()
    }

    @Test
    fun `an answer button reports which answer it is`() {
        showDeck(first.copy(answers = listOf("This year", "Last year")))

        compose.onNodeWithText("Last year").performClick()
        compose.waitForIdle()

        assertThat(chosen).containsExactly("first" to WorkplaceDecisionChoice.Answer(1))
    }

    @Test
    fun `TalkBack can do both drags as actions`() {
        showDeck(first)
        val card = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        val actions = card.fetchSemanticsNode().config[SemanticsActions.CustomActions]

        assertThat(actions.map { it.label }).containsExactly("Approve", "Later").inOrder()
        actions.forEach { action ->
            compose.runOnIdle { action.action() }
            compose.waitForIdle()
        }

        assertThat(chosen)
            .containsExactly("first" to WorkplaceDecisionChoice.Main, "first" to WorkplaceDecisionChoice.Later)
            .inOrder()
    }

    @Test
    fun `only the front card is read, and the next one comes forward when it is decided`() {
        var left by mutableStateOf(listOf(first, second))
        show { WorkplaceDecisionDeck(left, onChoose = { key, _ -> left = left.filterNot { it.key == key } }) }

        compose.onNodeWithText("Sign the lease").assertDoesNotExist()
        drag("Check the page", 180.dp)

        compose.onNodeWithText("Sign the lease").assertExists()
        compose.onNodeWithText("Check the page").assertDoesNotExist()
    }

    @Test
    fun `a card on its own reports its main button`() {
        show { WorkplaceDecisionCard(first, onChoose = { chosen += first.key to it }) }

        compose.onNodeWithText("Approve").performClick()

        assertThat(chosen).containsExactly("first" to WorkplaceDecisionChoice.Main)
    }
}
