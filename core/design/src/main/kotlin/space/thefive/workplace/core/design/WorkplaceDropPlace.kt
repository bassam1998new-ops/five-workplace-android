package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** A place on the page while a card is being dragged over it. It says by its ring whether the card may land there. */
@Composable
fun WorkplaceDropPlace(
    title: String,
    allowed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val colours = WorkplaceTheme.colours
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (allowed) 1f else REFUSED_ALPHA)
            .background(colours.bar, RoundedCornerShape(Corners.place))
            .dashedRing(if (allowed) colours.good else colours.urgent)
            .padding(Spacing.wideButton),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Text(text = title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

private fun Modifier.dashedRing(colour: Color) = drawWithCache {
    val line = Sizes.dropLine.toPx()
    val dashes = PathEffect.dashPathEffect(floatArrayOf(line * 2, line))
    val corner = CornerRadius(Corners.place.toPx() - line / 2)
    onDrawWithContent {
        drawContent()
        drawRoundRect(
            color = colour,
            topLeft = Offset(line / 2, line / 2),
            size = Size(size.width - line, size.height - line),
            cornerRadius = corner,
            style = Stroke(width = line, pathEffect = dashes)
        )
    }
}

private const val REFUSED_ALPHA = 0.6f
