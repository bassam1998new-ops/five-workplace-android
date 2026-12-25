package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import space.thefive.workplace.core.design.samples.PartSample
import space.thefive.workplace.core.design.samples.partSamples

enum class Look(val language: String, val night: Boolean = false, val textScale: Float = 1f) {
    DAY("en"),
    NIGHT("en", night = true),
    ARABIC("ar"),
    LARGEST_TEXT("en", textScale = 2f),
    LARGEST_TEXT_ARABIC("ar", textScale = 2f)
}

@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
class PartPicturesTest(private val part: PartSample, private val look: Look) {
    private val compose = createComposeRule()

    /** The screen takes its language and direction when it starts, so the phone is set up before it. */
    private val phone = object : ExternalResource() {
        override fun before() {
            val height = if (part.opensWindow) PHONE_HEIGHT else EVERY_STATE_HEIGHT
            RuntimeEnvironment.setQualifiers("${look.language}-w412dp-h${height}dp-xhdpi")
            RuntimeEnvironment.setFontScale(look.textScale)
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(phone).around(compose)

    @Test
    fun `looks like its picture, cuts no text, and can be pressed and heard`() {
        compose.mainClock.autoAdvance = false
        compose.setContent { WorkplaceTheme(night = look.night, calmMotion = true) { Frame { part.content() } } }
        compose.mainClock.advanceTimeBy(SETTLED_AFTER_MS)

        assertNoTextIsCut()
        assertControlsAreLargeAndNamed()
        val picture = "src/test/pictures/${part.name}-${look.name.lowercase()}.png"
        if (part.opensWindow) {
            captureScreenRoboImage(
                picture
            )
        } else {
            compose.onNodeWithTag(FRAME).captureRoboImage(picture)
        }
    }

    private fun assertNoTextIsCut() {
        val mustFit = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and
            SemanticsMatcher.keyNotDefined(ShortenedText)
        nodes(mustFit, eachText = true).forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            val asked = node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            assertWithMessage("text layout of a node in ${part.name}").that(asked).isTrue()
            layouts.forEach { assertWithMessage("cut text: ${it.layoutInput.text}").that(it.isCut()).isFalse() }
            assertWithMessage("text cut by its box: ${layouts.first().layoutInput.text}")
                .that(node.boundsInRoot.height)
                .isAtLeast(node.size.height - 1f)
        }
    }

    private fun TextLayoutResult.isCut(): Boolean = multiParagraph.didExceedMaxLines ||
        multiParagraph.height > size.height + 1f ||
        (0 until lineCount).any { line ->
            isLineEllipsized(line) || getLineRight(line) - getLineLeft(line) > size.width + 1f
        }

    private fun assertControlsAreLargeAndNamed() {
        nodes(hasClickAction()).forEach { node ->
            val name = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            assertWithMessage("name of a control in ${part.name}").that(name.filter { it.isNotBlank() }).isNotEmpty()

            val touch = node.touchBoundsInRoot
            val least = with(compose.density) { TOUCH.toPx() } - 1f
            assertWithMessage("touch width of $name").that(touch.width).isAtLeast(least)
            assertWithMessage("touch height of $name").that(touch.height).isAtLeast(least)
        }
    }

    private fun nodes(matcher: SemanticsMatcher, eachText: Boolean = false): List<SemanticsNode> =
        compose.onAllNodes(matcher, useUnmergedTree = eachText)
            .fetchSemanticsNodes(atLeastOneRootRequired = false)

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        Box(
            Modifier
                .testTag(FRAME)
                .background(WorkplaceTheme.colours.page)
                .fillMaxWidth()
                .padding(Spacing.large)
        ) { content() }
    }

    companion object {
        private const val FRAME = "frame"
        private const val PHONE_HEIGHT = 915
        private const val EVERY_STATE_HEIGHT = 4800
        private const val SETTLED_AFTER_MS = 2_000L
        private val TOUCH = 48.dp

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun every(): List<Array<Any>> = partSamples.flatMap { part -> Look.entries.map { arrayOf(part, it) } }
    }
}
