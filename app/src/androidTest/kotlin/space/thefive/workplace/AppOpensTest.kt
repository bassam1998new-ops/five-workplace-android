package space.thefive.workplace

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import android.view.View
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppOpensTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val locales =
        ApplicationProvider.getApplicationContext<Context>().getSystemService(LocaleManager::class.java)

    @After
    fun useThePhoneLanguageAgain() {
        locales.applicationLocales = LocaleList.getEmptyLocaleList()
    }

    @Test
    fun opensInEnglishLeftToRight() = opensIn("en", View.LAYOUT_DIRECTION_LTR)

    @Test
    fun opensInArabicRightToLeft() = opensIn("ar", View.LAYOUT_DIRECTION_RTL)

    private fun opensIn(language: String, layoutDirection: Int) {
        locales.applicationLocales = LocaleList.forLanguageTags(language)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNodeWithText("The Five").assertIsDisplayed()
            scenario.onActivity { activity ->
                assertThat(activity.resources.configuration.layoutDirection).isEqualTo(layoutDirection)
            }
        }
    }
}
