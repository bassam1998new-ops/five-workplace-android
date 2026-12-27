package space.thefive.workplace.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role

/** A stack of single-choice rows where the chosen row takes the lilac highlight and full corners. */
@Composable
fun WorkplaceOptionList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(Spacing.tiny),
        content = content
    )
}

/** One choice in a [WorkplaceOptionList], with a radio ring at its end. */
@Composable
fun WorkplaceOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondLine: String? = null,
    leading: (@Composable () -> Unit)? = null,
    place: RowPlace = RowPlace.Alone,
    onSheet: Boolean = true
) {
    val colours = WorkplaceTheme.colours
    val container = when {
        selected -> colours.lilac
        onSheet -> colours.sheetRow
        else -> colours.bar
    }
    val contentColour = if (selected) colours.onSoft else colours.text
    val quietColour = if (selected) colours.onSoftQuiet else colours.textQuiet
    val shape = if (selected) RoundedCornerShape(Corners.group) else place.optionShape
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = container,
        contentColor = contentColour
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.row)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .padding(horizontal = Spacing.large, vertical = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (secondLine != null) {
                    Text(text = secondLine, color = quietColour, style = MaterialTheme.typography.bodySmall)
                }
            }
            RadioMark(selected = selected, colour = if (selected) colours.onSoft else colours.textQuiet)
        }
    }
}

@Composable
private fun RadioMark(selected: Boolean, colour: Color) {
    val stroke = if (selected) Sizes.radioSelectedStroke else Sizes.radioStroke
    Canvas(Modifier.size(Sizes.radio)) {
        val width = stroke.toPx()
        drawCircle(
            color = colour,
            radius = (size.minDimension - width) / 2f,
            style = Stroke(width = width)
        )
    }
}

private val RowPlace.optionShape: RoundedCornerShape
    get() {
        val outer = Corners.group
        val inner = Corners.optionInner
        return when (this) {
            RowPlace.Plain, RowPlace.Alone -> RoundedCornerShape(outer)
            RowPlace.First -> RoundedCornerShape(outer, outer, inner, inner)
            RowPlace.Middle -> RoundedCornerShape(inner)
            RowPlace.Last -> RoundedCornerShape(inner, inner, outer, outer)
        }
    }
