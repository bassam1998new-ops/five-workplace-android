package space.thefive.workplace.core.design

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkplaceChatBubbleTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()

    private fun show() {
        compose.setContent {
            WorkplaceTheme {
                WorkplaceChatBubble(
                    text = "Hello",
                    own = true,
                    delivery = WorkplaceDelivery.NotSent,
                    onRetry = { events += "retry" },
                    reactions = listOf(WorkplaceReaction("👍", "thumbs up", count = 2, chosen = true)),
                    onReaction = { events += it.name },
                    onLongPress = { events += "options" }
                )
            }
        }
    }

    @Test
    fun `a long press and its TalkBack action open the options`() {
        show()

        compose.onNodeWithText("Hello").performTouchInput { longClick() }
        val named = SemanticsMatcher("long press is called Message options") {
            it.config.getOrElseNullable(SemanticsActions.OnLongClick) { null }?.label == "Message options"
        }
        compose.onNode(named).performSemanticsAction(SemanticsActions.OnLongClick)

        assertThat(events).containsExactly("options", "options")
    }

    @Test
    fun `a message that was not sent can be sent again`() {
        show()

        compose.onNodeWithText("Not sent. Try again").performClick()

        assertThat(events).containsExactly("retry")
    }

    @Test
    fun `a reaction is told in words, shows that it is chosen and can be pressed`() {
        show()

        compose.onNodeWithContentDescription("thumbs up, 2 reactions").assertIsSelected().performClick()

        assertThat(events).containsExactly("thumbs up")
    }
}
