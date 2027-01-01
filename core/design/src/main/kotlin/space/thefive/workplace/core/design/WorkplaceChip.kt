package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** What stands before the words of a chip. */
@Immutable
data class ChipMark(@param:DrawableRes val icon: Int? = null, val face: Face? = null)

/**
 * A small button in a row of them. With [selected] set it is one choice of the row, otherwise it does something.
 *
 * @param onClick is null when the chip only tells something.
 * @param colour fills the chip, to tie it to something of that colour.
 */
@Composable
fun WorkplaceChip(
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    mark: ChipMark? = null,
    colour: SoftColour? = null
) {
    val on = selected == true
    val (container, content) = chipColours(on, colour)
    val press = when {
        onClick == null -> Modifier.semantics(mergeDescendants = true) {}
        selected == null -> Modifier.clickable(role = Role.Button, onClick = onClick)
        else -> Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    }
    val corner by animateDpAsState(
        targetValue = if (on || mark?.face != null) Corners.medium else Corners.chip,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "chip corner"
    )
    val shape = RoundedCornerShape(corner.coerceAtLeast(Corners.none))
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = Sizes.chip)
            .clip(shape)
            .background(container)
            .then(
                if (on || colour != null) {
                    Modifier
                } else {
                    Modifier.border(BorderStroke(Sizes.line, WorkplaceTheme.colours.line), shape)
                }
            )
            .then(press)
            .padding(
                start = if (mark?.face != null) Spacing.tiny else Spacing.medium,
                end = Spacing.medium,
                top = Spacing.hair,
                bottom = Spacing.hair
            ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = mark?.icon ?: R.drawable.design_ic_check.takeIf { on && mark == null }
        if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(Sizes.chipIcon),
                tint = content
            )
        }
        if (mark?.face != null) FaceArt(mark.face, Sizes.faceChip)
        Text(text = text, color = content, style = MaterialTheme.typography.titleSmall)
    }
}

/** What fills a chip, and the colour of its words on it. */
@Composable
private fun chipColours(on: Boolean, colour: SoftColour?): Pair<Color, Color> {
    val colours = WorkplaceTheme.colours
    return when {
        on -> colours.action to colours.onAction
        colour != null -> colour.background to colour.content
        else -> Color.Transparent to colours.text
    }
}

/** Chips or faces side by side, scrolled sideways when they need more room than the page has. */
@Composable
fun WorkplaceScrollRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Spacing.page),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) { content() }
}
