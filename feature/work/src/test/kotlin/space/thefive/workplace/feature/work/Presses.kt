package space.thefive.workplace.feature.work

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput

/** Presses what a person would find under this [name], by eye or with TalkBack. */
internal fun ComposeContentTestRule.press(name: String) {
    onNode(pressable(name)).performClick()
    waitForIdle()
}

/** The same on a sheet, where the page below it may hold the name as well. */
internal fun ComposeContentTestRule.pressOnTop(name: String) {
    onAllNodes(pressable(name)).onLast().performClick()
    waitForIdle()
}

private fun pressable(name: String) = (hasText(name) or hasContentDescription(name)) and hasClickAction()

/** Writes in the only field on the screen. */
internal fun ComposeContentTestRule.write(text: String) {
    onNode(hasSetTextAction()).performTextInput(text)
    waitForIdle()
}
