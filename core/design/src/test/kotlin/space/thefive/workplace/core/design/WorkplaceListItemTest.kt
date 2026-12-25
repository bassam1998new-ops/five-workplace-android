package space.thefive.workplace.core.design

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceListItemTest {
    @get:Rule
    val compose = createComposeRule()

    private var presses = 0
    private var holds = 0

    private fun show(enabled: Boolean = true, unread: Boolean = false, selected: Boolean? = null) {
        compose.setContent {
            WorkplaceTheme {
                WorkplaceListItem(
                    title = "Team lead",
                    onClick = { presses++ },
                    enabled = enabled,
                    unread = unread,
                    selected = selected,
                    longPress = LongPress("Select") { holds++ }
                )
            }
        }
    }

    @Test
    fun `presses and holds do their own thing`() {
        show()

        compose.onNodeWithText("Team lead").performClick()
        compose.onNodeWithText("Team lead").performTouchInput { longClick() }

        assertThat(presses).isEqualTo(1)
        assertThat(holds).isEqualTo(1)
    }

    @Test
    fun `names the long press for TalkBack`() {
        show()

        val node = compose.onNodeWithText("Team lead").fetchSemanticsNode()

        assertThat(node.config[SemanticsActions.OnLongClick].label).isEqualTo("Select")
    }

    @Test
    fun `an off row does nothing`() {
        show(enabled = false)

        compose.onNodeWithText("Team lead").assertIsNotEnabled().performClick()
        compose.onNodeWithText("Team lead").performTouchInput { longClick() }

        assertThat(presses + holds).isEqualTo(0)
    }

    @Test
    fun `says unread and selected`() {
        show(unread = true, selected = true)

        compose.onNodeWithText("Team lead")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Unread"))
    }
}
