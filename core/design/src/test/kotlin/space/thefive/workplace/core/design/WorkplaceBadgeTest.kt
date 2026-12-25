package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class WorkplaceBadgeTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(vararg counts: Int) {
        compose.setContent { WorkplaceTheme { Column { counts.forEach { WorkplaceBadge(it) } } } }
    }

    @Test
    fun `speaks the count as words and stops at 99`() {
        show(1, 100)

        compose.onNodeWithContentDescription("1 new").assertExists()
        compose.onNodeWithContentDescription("More than 99 new").assertExists()
    }

    @Test
    @Config(qualifiers = "ar")
    fun `speaks two new things in Arabic`() {
        show(2)

        compose.onNodeWithContentDescription("عنصران جديدان").assertExists()
    }

    @Test
    fun `shows nothing for zero`() {
        show(0)

        compose.onRoot().onChildren().assertCountEquals(0)
    }
}
