package space.thefive.workplace.core.design

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PickersTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 11, 20)
    private val days = mutableListOf<LocalDate>()
    private val times = mutableListOf<LocalTime>()

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { WorkplaceTheme(calmMotion = true) { content() } }
    }

    private fun showTime(time: LocalTime, note: TimeNote? = null) =
        show { WorkplaceTimeWindow("To", time, onSet = { times += it }, onClose = {}, note = { note }) }

    private fun press(name: String) = compose.onNodeWithContentDescription(name).performClick()

    private fun set() = compose.onNodeWithText("Set").performClick()

    @Test
    fun `a day is given back only after Set`() {
        show { WorkplaceDayWindow("Ends on", today, DayOfWeek.SUNDAY, onSet = { days += it }, onClose = {}) }

        compose.onNodeWithText("Pick a day").assertIsDisplayed()
        compose.onNodeWithText("Set").assertIsNotEnabled()
        press("Wednesday, November 25")
        assertThat(days).isEmpty()
        set()

        assertThat(days).containsExactly(LocalDate.of(2026, 11, 25))
    }

    @Test
    fun `five minutes after 12 55 is 1 00`() {
        showTime(LocalTime.of(12, 55))

        press("Minutes later")
        compose.onNodeWithText(":00").assertIsSelected()
        set()

        assertThat(times).containsExactly(LocalTime.of(13, 0))
    }

    @Test
    fun `an hour after 11 PM is 12 AM`() {
        showTime(LocalTime.of(23, 0))

        compose.onNodeWithText("PM").performClick()
        press("Hour later")
        set()

        assertThat(times).containsExactly(LocalTime.MIDNIGHT)
    }

    @Test
    fun `a quarter and the half of the day change only their part`() {
        showTime(LocalTime.of(9, 5))

        compose.onNodeWithText(":45").performClick()
        compose.onNodeWithText("PM").performClick()
        set()

        assertThat(times).containsExactly(LocalTime.of(21, 45))
    }

    @Test
    fun `a wrong time says why and cannot be set`() {
        showTime(LocalTime.of(9, 0), TimeNote("The end must be after the start", wrong = true))

        compose.onNodeWithText("The end must be after the start").assertIsDisplayed()
        compose.onNodeWithText("Set").assertIsNotEnabled()
    }

    @Test
    fun `a phone with 24 hours shows no AM and PM`() {
        val phone = ApplicationProvider.getApplicationContext<android.content.Context>()
        Settings.System.putString(phone.contentResolver, Settings.System.TIME_12_24, "24")
        showTime(LocalTime.of(21, 0))

        compose.onNodeWithText("21").assertIsDisplayed()
        compose.onNodeWithText("PM").assertDoesNotExist()
        compose.onNodeWithText("Set").assertIsEnabled()
    }

    @Test
    fun `search finds a word without its capitals and marks, and keeps its place`() {
        val picked = mutableListOf<Int>()
        val items = listOf("Berlin", "القاهرة", "مُحَمَّد").map { PickItem(it) }
        show { WorkplacePickList(items, chosen = 0, onPick = { picked += it }, search = true) }

        compose.onNodeWithText("Berlin").assertIsSelected()
        compose.onNodeWithText("القاهرة").assertIsNotSelected()
        compose.onNodeWithContentDescription("Search").performTextInput("محمد")
        compose.onNodeWithText("Berlin").assertDoesNotExist()
        compose.onNodeWithText("مُحَمَّد").performClick()
        compose.onNodeWithContentDescription("Search").performTextClearance()
        compose.onNodeWithContentDescription("Search").performTextInput("bERL")
        compose.onNodeWithText("Berlin").performClick()

        assertThat(picked).containsExactly(2, 0).inOrder()
    }

    @Test
    fun `a search that finds nothing says so`() {
        show { WorkplacePickList(listOf(PickItem("Berlin")), chosen = null, onPick = {}, search = true) }

        compose.onNodeWithContentDescription("Search").performTextInput("xyz")

        compose.onNodeWithText("Nothing with “xyz”").assertIsDisplayed()
    }

    @Test
    fun `a photo is picked by its name`() {
        val picked = mutableListOf<Int>()
        show { WorkplacePhotoGrid(List(4) { "Photo $it" }, onPick = { picked += it }) {} }

        press("Photo 3")

        assertThat(picked).containsExactly(3)
    }
}
