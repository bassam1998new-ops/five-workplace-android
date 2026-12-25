package space.thefive.workplace.core.design

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceProgressTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `tells TalkBack the share`() {
        compose.setContent { WorkplaceTheme(calmMotion = true) { WorkplaceProgress("Report", 0.4f) } }

        compose.onNodeWithContentDescription("Report").assertRangeInfoEquals(ProgressBarRangeInfo(0.4f, 0f..1f))
    }

    @Test
    fun `tells TalkBack when the share is not known`() {
        compose.setContent { WorkplaceTheme(calmMotion = true) { WorkplaceProgress("Report", null) } }

        compose.onNodeWithContentDescription("Report").assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
    }

    @Test
    fun `loading has a spoken name`() {
        compose.setContent { WorkplaceTheme(calmMotion = true) { WorkplaceLoading("Loading messages") } }

        compose.onNodeWithContentDescription("Loading messages")
            .assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
    }
}
