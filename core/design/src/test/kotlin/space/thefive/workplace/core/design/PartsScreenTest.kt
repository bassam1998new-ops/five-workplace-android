package space.thefive.workplace.core.design

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.samples.PartsActivity
import space.thefive.workplace.core.design.samples.partSamples

@RunWith(RobolectricTestRunner::class)
class PartsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<PartsActivity>()

    @Test
    fun `lists every part, opens one and comes back`() {
        partSamples.forEach { compose.onNodeWithText(it.name).performScrollTo().assertIsDisplayed() }

        compose.onNodeWithText("text").performScrollTo().performClick()
        compose.onNodeWithText("button").assertDoesNotExist()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("text").performScrollTo().assertIsDisplayed()
    }
}
