package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceEmptyTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `scrolls to its action when the space is too small`() {
        var presses = 0
        compose.setContent {
            WorkplaceTheme {
                WorkplaceEmpty(
                    title = "Nothing here",
                    modifier = Modifier.height(120.dp),
                    text = "A longer line that says what will appear here once there is something to show.",
                    action = { Button(onClick = { presses++ }) { Text("Add") } }
                )
            }
        }

        compose.onNodeWithText("Add").performScrollTo().assertIsDisplayed().performClick()

        assertThat(presses).isEqualTo(1)
    }
}
