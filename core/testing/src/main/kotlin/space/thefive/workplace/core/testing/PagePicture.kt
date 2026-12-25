package space.thefive.workplace.core.testing

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import space.thefive.workplace.core.design.WorkplaceTheme

/** Draws a page, checks that it can be read and used in this [look], and compares it with its picture. */
@OptIn(ExperimentalRoborazziApi::class)
fun ComposeContentTestRule.assertPageLooksRight(name: String, look: Look, content: @Composable () -> Unit) {
    mainClock.autoAdvance = false
    setContent { WorkplaceTheme(calmMotion = true, content = content) }
    mainClock.advanceTimeBy(SETTLED_AFTER_MS)

    assertNoTextIsCut()
    assertControlsAreLargeAndNamed()
    captureScreenRoboImage("src/test/pictures/$name-${look.name.lowercase()}.png")
}

private const val SETTLED_AFTER_MS = 2_000L
