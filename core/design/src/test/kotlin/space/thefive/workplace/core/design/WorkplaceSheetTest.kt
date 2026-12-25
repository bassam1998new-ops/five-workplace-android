package space.thefive.workplace.core.design

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private var open by mutableStateOf(true)
    private var closed = 0

    private fun show(height: WorkplaceSheetHeight = WorkplaceSheetHeight.Content) {
        compose.setContent {
            WorkplaceTheme {
                WorkplaceSheet(
                    open = open,
                    onClose = {
                        closed++
                        open = false
                    },
                    height = height,
                    title = "Title"
                ) { Text("Inside") }
            }
        }
    }

    private fun has(action: androidx.compose.ui.semantics.SemanticsPropertyKey<*>) =
        compose.onNode(SemanticsMatcher.keyIsDefined(action))

    @Test
    fun `is named after its title, which is a heading`() {
        show()

        compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Title")).assertExists()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertExists()
    }

    @Test
    fun `closing it from the handle tells the caller once`() {
        show()

        has(SemanticsActions.Dismiss).performSemanticsAction(SemanticsActions.Dismiss)
        compose.waitForIdle()

        assertThat(closed).isEqualTo(1)
        compose.onNodeWithText("Inside").assertDoesNotExist()
    }

    @Test
    fun `the caller closes it without being told, and can open it again`() {
        show()

        open = false
        compose.waitForIdle()
        compose.onNodeWithText("Inside").assertDoesNotExist()
        open = true

        compose.onNodeWithText("Inside").assertIsDisplayed()
        assertThat(closed).isEqualTo(0)
    }

    @Test
    fun `a tall sheet can be expanded and collapsed from the handle`() {
        show(WorkplaceSheetHeight.Tall)

        has(SemanticsActions.Expand).performSemanticsAction(SemanticsActions.Expand)
        compose.waitForIdle()
        has(SemanticsActions.Collapse).performSemanticsAction(SemanticsActions.Collapse)
        compose.waitForIdle()

        has(SemanticsActions.Expand).assertExists()
        assertThat(closed).isEqualTo(0)
    }
}
