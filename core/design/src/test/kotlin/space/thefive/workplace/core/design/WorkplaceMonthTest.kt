package space.thefive.workplace.core.design

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceMonthTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 11, 20)

    @Test
    fun `picks a day of the next month, and no day that is over`() {
        val picked = mutableListOf<LocalDate>()
        compose.setContent {
            WorkplaceTheme { WorkplaceMonth(today, DayOfWeek.SUNDAY, onChoose = { picked += it }, chosen = today) }
        }

        compose.onNodeWithContentDescription("Friday, November 20").assertIsSelected()
        compose.onNodeWithContentDescription("Thursday, November 19").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Month before").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Next month").performClick()
        compose.onNodeWithContentDescription("Friday, December 4").performClick()

        assertThat(picked).containsExactly(LocalDate.of(2026, 12, 4))
    }

    @Test
    fun `a month starts under its weekday`() {
        val weeks = weeksOf(YearMonth.of(2026, 11), DayOfWeek.SATURDAY)

        assertThat(weeks.first().map { it?.dayOfMonth }).containsExactly(null, 1, 2, 3, 4, 5, 6).inOrder()
        assertThat(weeks.last().map { it?.dayOfMonth }).containsExactly(28, 29, 30, null, null, null, null).inOrder()
    }
}
