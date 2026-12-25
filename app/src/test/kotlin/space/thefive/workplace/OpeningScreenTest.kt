package space.thefive.workplace

import android.view.View
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class OpeningScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    @Config(qualifiers = "en")
    fun `opens in English, left to right`() {
        compose.onNodeWithText("The Five").assertIsDisplayed()
        assertThat(layoutDirection()).isEqualTo(View.LAYOUT_DIRECTION_LTR)
    }

    @Test
    @Config(qualifiers = "ar")
    fun `opens in Arabic, right to left`() {
        compose.onNodeWithText("The Five").assertIsDisplayed()
        assertThat(layoutDirection()).isEqualTo(View.LAYOUT_DIRECTION_RTL)
    }

    private fun layoutDirection(): Int = compose.activity.resources.configuration.layoutDirection
}
