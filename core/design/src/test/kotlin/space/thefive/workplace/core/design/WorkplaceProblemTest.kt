package space.thefive.workplace.core.design

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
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
class WorkplaceProblemTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `tries once and cannot be pressed while trying`() {
        var retrying by mutableStateOf(false)
        var tries = 0
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                WorkplaceProblem(
                    title = "Could not load",
                    onRetry = {
                        tries++
                        retrying = true
                    },
                    retrying = retrying
                )
            }
        }

        compose.onNodeWithText("Try again").performClick()
        compose.onNodeWithContentDescription("Try again").assertIsNotEnabled().performClick()

        assertThat(tries).isEqualTo(1)
    }
}
