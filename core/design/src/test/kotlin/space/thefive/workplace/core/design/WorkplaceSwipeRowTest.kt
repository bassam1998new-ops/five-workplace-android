package space.thefive.workplace.core.design

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeWithVelocity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceSwipeRowTest {
    @get:Rule
    val compose = createComposeRule()

    private val done = mutableListOf<String>()

    private fun action(name: String, goesAway: Boolean = false) =
        SwipeAction(R.drawable.design_ic_delete, name, SoftColour.Mint, goesAway) { done += name }

    private fun show(
        start: SwipeAction? = action("Read"),
        end: SwipeAction? = action("Delete", goesAway = true),
        direction: LayoutDirection = LayoutDirection.Ltr
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                WorkplaceTheme {
                    WorkplaceSwipeRow(start = start, end = end) { actions ->
                        WorkplaceListItem(title = "Team lead", onClick = {}, modifier = actions)
                    }
                }
            }
        }
    }

    /** Slow unless [speed] says otherwise, so that the distance alone decides. */
    private fun swipe(by: Float, speed: Float = 0f) {
        compose.onNodeWithText("Team lead").performTouchInput {
            val from = center
            val to = from.copy(x = from.x + by.dp.toPx())
            swipeWithVelocity(from, to, endVelocity = speed.dp.toPx(), durationMillis = 600)
        }
        compose.waitForIdle()
    }

    @Test
    fun `a swipe past the line does its side once`() {
        show()

        swipe(by = 150f)

        assertThat(done).containsExactly("Read")
    }

    @Test
    fun `the other side, which takes the row away, is done once`() {
        show()

        swipe(by = -150f)

        assertThat(done).containsExactly("Delete")
    }

    @Test
    fun `a short slow swipe does nothing`() {
        show()

        swipe(by = 70f)

        assertThat(done).isEmpty()
    }

    @Test
    fun `a short quick swipe does the action`() {
        show()

        swipe(by = 80f, speed = 1_500f)

        assertThat(done).containsExactly("Read")
    }

    @Test
    fun `a side without an action does nothing`() {
        show(end = null)

        swipe(by = -180f, speed = 1_500f)

        assertThat(done).isEmpty()
    }

    @Test
    fun `in right to left the start side is on the right`() {
        show(direction = LayoutDirection.Rtl)

        swipe(by = -150f)

        assertThat(done).containsExactly("Read")
    }

    @Test
    fun `both actions are offered to TalkBack on the row`() {
        show()

        val node = compose.onNodeWithText("Team lead").fetchSemanticsNode()
        val offered = node.config[SemanticsActions.CustomActions]
        compose.runOnIdle { offered.forEach { it.action() } }

        assertThat(offered.map { it.label }).containsExactly("Read", "Delete").inOrder()
        assertThat(done).containsExactly("Read", "Delete").inOrder()
    }
}
