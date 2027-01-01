package space.thefive.workplace.core.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.roundToIntRect
import kotlin.math.roundToInt

/**
 * Pick one of two to four choices. They share one track with a sliding thumb; when a word would no longer fit, as at
 * the largest text size, they stack and the thumb slides up and down.
 */
@Composable
fun WorkplaceSlidingChoice(
    choices: List<WorkplaceChoice>,
    chosen: Int,
    onChoose: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    require(choices.size in 2..4) { "a sliding choice holds two to four choices" }
    val word = widestWordWidth(choices.map { it.text }, MaterialTheme.typography.labelLarge)
    val icon = if (choices.any { it.icon != null }) Sizes.iconSmall + Spacing.tiny else Spacing.hair
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val slot = (maxWidth - Spacing.tiny * 2) / choices.size
        val stacked = word + icon + Spacing.small * 2 > slot
        SlidingTrack(choices = choices, chosen = chosen, stacked = stacked, onChoose = onChoose)
    }
}

@Composable
private fun SlidingTrack(choices: List<WorkplaceChoice>, chosen: Int, stacked: Boolean, onChoose: (Int) -> Unit) {
    val colours = WorkplaceTheme.colours
    val calm = WorkplaceTheme.calmMotion
    val position by animateFloatAsState(
        targetValue = chosen.toFloat(),
        animationSpec = if (calm) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "choice thumb"
    )
    val trackShape = RoundedCornerShape(Corners.track)
    Layout(
        content = {
            Box(Modifier.background(colours.action, RoundedCornerShape(Corners.bubble)))
            choices.forEachIndexed { index, choice ->
                Choice(choice = choice, chosen = index == chosen, onChoose = { onChoose(index) })
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(colours.field, trackShape)
            .selectableGroup()
    ) { measurables, constraints ->
        measureChoices(measurables.first(), measurables.drop(1), constraints, position, stacked)
    }
}

/** Every choice gets its own place on the track, and the [thumb] lies between the two places [position] is between. */
private fun MeasureScope.measureChoices(
    thumb: Measurable,
    words: List<Measurable>,
    constraints: Constraints,
    position: Float,
    stacked: Boolean
): MeasureResult {
    val edge = Spacing.tiny.roundToPx()
    val inner = constraints.maxWidth - edge * 2
    val width = if (stacked) inner else inner / words.size
    val height = if (stacked) {
        Sizes.touch.roundToPx()
    } else {
        maxOf(Sizes.choice.roundToPx(), words.maxOf { it.maxIntrinsicHeight(width) })
    }
    val choices = words.map { it.measure(Constraints(minWidth = width, maxWidth = width, minHeight = height)) }
    var end = Offset(edge.toFloat(), edge.toFloat())
    val places = choices.map { choice ->
        Rect(end, Size(choice.width.toFloat(), choice.height.toFloat())).also {
            end = if (stacked) it.bottomLeft else it.topRight
        }
    }
    val within = position.coerceIn(0f, places.lastIndex.toFloat())
    val from = within.toInt()
    val under = lerp(places[from], places[minOf(from + 1, places.lastIndex)], within - from).roundToIntRect()
    val moving = thumb.measure(Constraints.fixed(under.width, under.height))
    return layout(constraints.maxWidth, places.last().bottom.roundToInt() + edge) {
        moving.placeRelative(under.topLeft)
        choices.forEachIndexed { index, choice -> choice.placeRelative(places[index].topLeft.round()) }
    }
}

@Composable
private fun Choice(choice: WorkplaceChoice, chosen: Boolean, onChoose: () -> Unit) {
    val colours = WorkplaceTheme.colours
    val colour by animateColorAsState(
        targetValue = if (chosen) colours.onAction else colours.text,
        animationSpec = if (WorkplaceTheme.calmMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "choice colour"
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(Corners.bubble))
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onChoose)
            .padding(Spacing.small),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides colour) {
            ButtonLabel(choice.text, choice.icon, style = MaterialTheme.typography.labelLarge, gap = Spacing.tiny)
        }
    }
}
