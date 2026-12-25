package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.design.samples.PartSample
import space.thefive.workplace.core.design.samples.partSamples
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PHONE_HEIGHT
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertControlsAreLargeAndNamed
import space.thefive.workplace.core.testing.assertNoTextIsCut

@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
class PartPicturesTest(private val part: PartSample, private val look: Look) {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(PhoneRule(look, height = if (part.opensWindow) PHONE_HEIGHT else EVERY_STATE_HEIGHT))
        .around(compose)

    @Test
    fun `looks like its picture, cuts no text, and can be pressed and heard`() {
        compose.mainClock.autoAdvance = false
        compose.setContent { WorkplaceTheme(calmMotion = true) { Frame { part.content() } } }
        compose.mainClock.advanceTimeBy(SETTLED_AFTER_MS)

        compose.assertNoTextIsCut()
        compose.assertControlsAreLargeAndNamed()
        val picture = "src/test/pictures/${part.name}-${look.name.lowercase()}.png"
        if (part.opensWindow) {
            captureScreenRoboImage(
                picture
            )
        } else {
            compose.onNodeWithTag(FRAME).captureRoboImage(picture)
        }
    }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        Surface(Modifier.testTag(FRAME).fillMaxWidth(), color = WorkplaceTheme.colours.page) {
            Box(Modifier.padding(Spacing.large)) { content() }
        }
    }

    companion object {
        private const val FRAME = "frame"
        private const val EVERY_STATE_HEIGHT = 4800
        private const val SETTLED_AFTER_MS = 2_000L

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = partSamples.flatMap { part -> Look.entries.map { arrayOf(part, it) } }
    }
}
