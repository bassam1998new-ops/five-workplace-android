package space.thefive.workplace.core.design

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceMenuTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()

    private fun item(text: String, enabled: Boolean = true, chosen: Boolean = false) = WorkplaceMenuItem(
        text = text,
        icon = R.drawable.design_ic_add,
        onClick = { events += text },
        enabled = enabled,
        chosen = chosen
    )

    private fun show(vararg items: WorkplaceMenuItem) {
        compose.setContent {
            WorkplaceTheme {
                WorkplaceMenu(open = true, onClose = { events += "closed" }, groups = listOf(items.toList()))
            }
        }
    }

    @Test
    fun `picking an item closes the menu and does its work`() {
        show(item("Share"))

        compose.onNodeWithText("Share").performClick()

        assertThat(events).containsExactly("closed", "Share").inOrder()
    }

    @Test
    fun `an item that is off cannot be picked and the chosen one is told`() {
        show(item("Off", enabled = false), item("Chosen", chosen = true))

        compose.onNodeWithText("Off").assertIsNotEnabled().performClick()
        compose.onNodeWithText("Chosen").assertIsSelected()

        assertThat(events).isEmpty()
    }
}
