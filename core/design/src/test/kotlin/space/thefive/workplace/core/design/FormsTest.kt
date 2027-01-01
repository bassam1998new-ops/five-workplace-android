package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.AnnotatedString
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FormsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { WorkplaceTheme(calmMotion = true) { content() } }
    }

    private fun state(words: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, words)

    @Test
    fun `a code keeps only digits and stops at its length`() {
        var code by mutableStateOf("")
        show { WorkplaceCodeField(code, { code = it }, "Code") }

        compose.onNodeWithContentDescription("Code").performTextInput("41 82-90 77")

        assertThat(code).isEqualTo("418290")
    }

    @Test
    fun `a wrong code says what is wrong, and one that is checked cannot be changed`() {
        var checking by mutableStateOf(false)
        show { WorkplaceCodeField("418290", {}, "Code", problem = "This code is wrong", checking = checking) }

        compose.onNodeWithText("This code is wrong").assertIsDisplayed()
        compose.onNodeWithContentDescription("Code")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "This code is wrong"))
        checking = true
        compose.onNodeWithContentDescription("Code").assertIsNotEnabled()
    }

    @Test
    fun `a pick field opens its choices, and not while it is off`() {
        var opened = 0
        var enabled by mutableStateOf(true)
        show { WorkplaceSelect("Department", "Kitchen", onClick = { opened++ }, enabled = enabled) }

        compose.onNodeWithContentDescription("Department").performClick()
        enabled = false
        compose.onNodeWithContentDescription("Department").assertIsNotEnabled().performClick()

        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun `a secret is hidden from the eye and from TalkBack`() {
        show { WorkplaceTextField("garden12", {}, "Password", kind = FieldKind.Secret) }

        compose.onNodeWithContentDescription("Password")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("••••••••")))
    }

    @Test
    fun `each rule says if it is met`() {
        show { WorkplaceRules(listOf(WorkplaceRule("A number", true), WorkplaceRule("A capital letter", false))) }

        compose.onNodeWithText("A number").assert(state("Done"))
        compose.onNodeWithText("A capital letter").assert(state("Not yet"))
    }

    @Test
    fun `the steps say where the person is`() {
        show { WorkplaceSteps(now = 2, count = 3) }

        compose.onNodeWithContentDescription("Step 2 of 3").assertIsDisplayed()
    }
}
