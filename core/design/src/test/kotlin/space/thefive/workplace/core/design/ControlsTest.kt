package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ControlsTest {
    @get:Rule
    val compose = createComposeRule()

    private var presses = 0

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { WorkplaceTheme(calmMotion = true) { content() } }
    }

    @Test
    fun `a button reports each press`() {
        show { WorkplaceButton("Save", onClick = { presses++ }) }

        compose.onNodeWithText("Save").performClick()

        assertThat(presses).isEqualTo(1)
    }

    @Test
    fun `an off button cannot be pressed`() {
        show { WorkplaceButton("Save", onClick = { presses++ }, enabled = false) }

        compose.onNodeWithText("Save").assertIsNotEnabled().performClick()

        assertThat(presses).isEqualTo(0)
    }

    @Test
    fun `a loading button says it is working and cannot be pressed`() {
        show { WorkplaceButton("Save", onClick = { presses++ }, loading = true) }

        compose.onNodeWithContentDescription("Save")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Working"))
            .assertIsNotEnabled()
            .performClick()

        assertThat(presses).isEqualTo(0)
    }

    @Test
    fun `an icon button is pressed by its name`() {
        show { WorkplaceIconButton(R.drawable.design_ic_search, "Search", onClick = { presses++ }) }

        compose.onNodeWithContentDescription("Search").performClick()

        assertThat(presses).isEqualTo(1)
    }

    @Test
    fun `an icon toggle turns on and off`() {
        var on by mutableStateOf(false)
        show { WorkplaceIconToggleButton(on, { on = it }, R.drawable.design_ic_mic_filled, "Microphone") }

        compose.onNodeWithContentDescription("Microphone").assertIsOff().performClick().assertIsOn()
        compose.onNodeWithContentDescription("Microphone").performClick().assertIsOff()
    }

    @Test
    fun `a button group moves the choice to the pressed button`() {
        var chosen by mutableIntStateOf(0)
        show {
            WorkplaceButtonGroup(
                listOf(WorkplaceChoice("People"), WorkplaceChoice("Rooms")),
                chosen,
                onChoose = { chosen = it }
            )
        }

        compose.onNodeWithText("Rooms").performClick().assertIsOn()

        compose.onNodeWithText("People").assertIsOff()
        assertThat(chosen).isEqualTo(1)
    }

    @Test
    fun `a switch turns on and off, and not while it is disabled`() {
        var on by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        show { WorkplaceSwitch(on, { on = it }, "Remind me", enabled = enabled) }

        compose.onNodeWithContentDescription("Remind me").assertIsOff().performClick().assertIsOn()
        enabled = false
        compose.onNodeWithContentDescription("Remind me").assertIsNotEnabled().performClick().assertIsOn()
    }
}
