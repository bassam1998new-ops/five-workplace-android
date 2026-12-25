package space.thefive.workplace.core.design

import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class WorkplaceSnackbarTest {
    @get:Rule
    val compose = createComposeRule()

    private val state = WorkplaceSnackbarState()
    private lateinit var scope: CoroutineScope

    private fun start() {
        compose.setContent {
            scope = rememberCoroutineScope()
            WorkplaceTheme { WorkplaceSnackbarHost(state) }
        }
        compose.mainClock.autoAdvance = false
    }

    private fun show(message: String, action: String? = null) =
        compose.runOnIdle { scope.async { state.show(message, action) } }

    private fun after(milliseconds: Long) {
        compose.mainClock.advanceTimeBy(milliseconds)
    }

    @Test
    fun `the newest message replaces the old one and is announced`() {
        start()
        val first = show("First")
        after(500)
        show("Second")
        show("Third")
        after(1_000)

        compose.onNodeWithText("First").assertDoesNotExist()
        compose.onNodeWithText("Second").assertDoesNotExist()
        compose.onNodeWithText("Third").assertExists()
        compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            .assertExists()
        assertThat(first.isCompleted).isTrue()
    }

    @Test
    fun `pressing the action answers true and takes the message away`() {
        start()
        var answer: Boolean? = null
        compose.runOnIdle { scope.launch { answer = state.show("Deleted", "Undo") } }
        after(500)

        compose.onNodeWithText("Undo").performClick()
        after(1_000)

        assertThat(answer).isTrue()
        compose.onNodeWithText("Deleted").assertDoesNotExist()
    }

    @Test
    fun `a message with an action stays longer`() {
        start()
        val plain = show("Copied")
        after(4_000)
        assertThat(plain.isCompleted).isTrue()

        val withAction = show("Deleted", "Undo")
        after(4_000)
        assertThat(withAction.isCompleted).isFalse()
        after(2_000)
        assertThat(withAction.isCompleted).isTrue()
    }

    @Test
    fun `stays longer while TalkBack is on`() {
        val manager = RuntimeEnvironment.getApplication().getSystemService(AccessibilityManager::class.java)
        shadowOf(manager).setTouchExplorationEnabled(true)
        start()
        val message = show("Copied")

        after(8_000)
        assertThat(message.isCompleted).isFalse()
        after(3_000)
        assertThat(message.isCompleted).isTrue()
    }
}
