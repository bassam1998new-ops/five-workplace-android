package space.thefive.workplace.core.testing

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertWithMessage
import space.thefive.workplace.core.design.ShortenedText

private val TOUCH = 48.dp

/** No text on the screen is cut, except what is marked as shortened on purpose. Scrolled out of sight is not cut. */
fun ComposeTestRule.assertNoTextIsCut() {
    val mustFit = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and
        SemanticsMatcher.keyNotDefined(ShortenedText)
    nodes(mustFit, eachText = true).forEach { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        val asked = node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        assertWithMessage("layout of a text").that(asked).isTrue()
        layouts.forEach { assertWithMessage("cut text: ${it.layoutInput.text}").that(it.isCut()).isFalse() }
        layouts.forEach { assertWithMessage("text with a broken word").that(it.brokenWord()).isNull() }
        if (!node.isInScroller()) {
            assertWithMessage("text cut by its box: ${layouts.first().layoutInput.text}")
                .that(node.boundsInRoot.height)
                .isAtLeast(node.size.height - 1f)
        }
    }
}

/** Every control has a name for TalkBack and is large enough to touch. One half scrolled away is not measured. */
fun ComposeTestRule.assertControlsAreLargeAndNamed() {
    val least = with(density) { TOUCH.toPx() } - 1f
    nodes(hasClickAction()).forEach { node ->
        val name = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
            node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        assertWithMessage("name of a control").that(name.filter { it.isNotBlank() }).isNotEmpty()
        val whole = node.boundsInRoot.width >= node.size.width - 1f && node.boundsInRoot.height >= node.size.height - 1f
        if (!whole && node.isInScroller()) return@forEach
        assertWithMessage("touch width of $name").that(node.touchBoundsInRoot.width).isAtLeast(least)
        assertWithMessage("touch height of $name").that(node.touchBoundsInRoot.height).isAtLeast(least)
    }
}

/** A word is never broken over two lines. */
private fun TextLayoutResult.brokenWord(): String? = (0 until lineCount - 1).firstNotNullOfOrNull { line ->
    val end = getLineEnd(line)
    val text = layoutInput.text.text
    if (text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()) text else null
}

private fun SemanticsNode.isInScroller(): Boolean = generateSequence(parent) { it.parent }.any {
    SemanticsProperties.HorizontalScrollAxisRange in it.config ||
        SemanticsProperties.VerticalScrollAxisRange in it.config
}

private fun TextLayoutResult.isCut(): Boolean = multiParagraph.didExceedMaxLines ||
    multiParagraph.height > size.height + 1f ||
    (0 until lineCount).any { line ->
        isLineEllipsized(line) ||
            // A text free to be as wide as it likes, such as in a scrolled row, always fits.
            (layoutInput.constraints.hasBoundedWidth && getLineRight(line) - getLineLeft(line) > size.width + 1f)
    }

private fun ComposeTestRule.nodes(matcher: SemanticsMatcher, eachText: Boolean = false): List<SemanticsNode> =
    onAllNodes(matcher, useUnmergedTree = eachText).fetchSemanticsNodes(atLeastOneRootRequired = false)
