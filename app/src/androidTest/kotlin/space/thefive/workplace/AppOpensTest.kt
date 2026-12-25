package space.thefive.workplace

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import android.view.View
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.pressBack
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
    fun walksThroughTheAppInEnglish() = walkThrough(
        language = "en",
        layoutDirection = View.LAYOUT_DIRECTION_LTR,
        tabs = listOf("Now", "Office", "Chat", "Work", "Agents"),
        lastAction = "Give a task"
    )

    @Test
    fun walksThroughTheAppInArabic() = walkThrough(
        language = "ar",
        layoutDirection = View.LAYOUT_DIRECTION_RTL,
        tabs = listOf("الآن", "المكتب", "الدردشة", "العمل", "الوكلاء"),
        lastAction = "إسناد مهمة"
    )

    private fun walkThrough(language: String, layoutDirection: Int, tabs: List<String>, lastAction: String) {
        locales.applicationLocales = LocaleList.forLanguageTags(language)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertThat(activity.resources.configuration.layoutDirection).isEqualTo(layoutDirection)
            }
            tabs.forEach { name ->
                tab(name).performClick()
                tab(name).assertIsSelected()
                heading(name).assertIsDisplayed()
            }

            compose.onNode(hasContentDescription(lastAction)).performClick()
            heading(lastAction).assertIsDisplayed()
            pressBack()
            heading(lastAction).assertDoesNotExist()
            tab(tabs.last()).assertIsSelected()

            pressBack()
            tab(tabs.first()).assertIsSelected()
        }
    }

    private fun tab(name: String) =
        compose.onNode(hasText(name) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

    private fun heading(name: String) = compose.onNode(hasText(name) and isHeading())
}
