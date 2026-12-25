package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp

/**
 * The width of the longest single word in [texts]. A button narrower than this would break a word in two, so
 * buttons that share a line use it to decide when to stack.
 */
@Composable
internal fun widestWordWidth(texts: List<String>, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(texts, style, density, measurer) {
        val pixels = texts.flatMap { it.split(' ') }
            .maxOfOrNull { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }
        with(density) { (pixels ?: 0).toDp() }
    }
}
