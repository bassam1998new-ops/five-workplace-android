package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp

@Immutable
data class WorkplaceChoice(val text: String, @param:DrawableRes val icon: Int? = null)

private const val CHOSEN_WEIGHT = 1.2f

/**
 * Pick one of two to four choices. They share a line, the chosen one rounder and a little wider; when a word
 * would no longer fit, as at the largest text size, they stack.
 */
@Composable
fun WorkplaceButtonGroup(
    choices: List<WorkplaceChoice>,
    chosen: Int,
    onChoose: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    require(choices.size in 2..4) { "a button group holds two to four choices" }
    val word = widestWordWidth(choices.map { it.text }, MaterialTheme.typography.labelLarge)
    val icon = if (choices.any { it.icon != null }) Sizes.iconSmall + Spacing.tiny else Spacing.hair
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val narrowest = (maxWidth - Spacing.tiny * (choices.size - 1)) / (choices.size - 1 + CHOSEN_WEIGHT)
        if (word + icon + Spacing.small * 2 <= narrowest) {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.tiny)
            ) {
                choices.forEachIndexed { index, choice ->
                    val weight by animateFloatAsState(
                        targetValue = if (index == chosen) CHOSEN_WEIGHT else 1f,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "choice width"
                    )
                    Choice(
                        choice = choice,
                        chosen = index == chosen,
                        onChoose = { onChoose(index) },
                        shapes = connectedShapes(index, choices.size, stacked = false),
                        modifier = Modifier.weight(weight).fillMaxHeight()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
            ) {
                choices.forEachIndexed { index, choice ->
                    Choice(
                        choice = choice,
                        chosen = index == chosen,
                        onChoose = { onChoose(index) },
                        shapes = connectedShapes(index, choices.size, stacked = true),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Choice(
    choice: WorkplaceChoice,
    chosen: Boolean,
    onChoose: () -> Unit,
    shapes: ToggleButtonShapes,
    modifier: Modifier = Modifier
) {
    val colours = WorkplaceTheme.colours
    ToggleButton(
        checked = chosen,
        onCheckedChange = { onChoose() },
        modifier = modifier.heightIn(min = Sizes.choice).semantics { role = Role.RadioButton },
        shapes = shapes,
        colors = ToggleButtonDefaults.toggleButtonColors(
            containerColor = colours.field,
            contentColor = colours.text,
            checkedContainerColor = colours.action,
            checkedContentColor = colours.onAction
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = Spacing.small, vertical = Spacing.small)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (choice.icon != null) {
                Icon(painterResource(choice.icon), contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
            }
            Text(text = choice.text, textAlign = TextAlign.Center)
        }
    }
}

/** Round at the two ends of the group, small corners where choices meet, round all over when chosen. */
private fun connectedShapes(index: Int, count: Int, stacked: Boolean): ToggleButtonShapes {
    val round = Sizes.choice / 2
    fun joined(inner: Dp): RoundedCornerShape {
        val first = if (index == 0) round else inner
        val last = if (index == count - 1) round else inner
        return if (stacked) {
            RoundedCornerShape(topStart = first, topEnd = first, bottomEnd = last, bottomStart = last)
        } else {
            RoundedCornerShape(topStart = first, topEnd = last, bottomEnd = last, bottomStart = first)
        }
    }
    return ToggleButtonShapes(
        shape = joined(Corners.small),
        pressedShape = joined(Corners.tiny),
        checkedShape = RoundedCornerShape(round)
    )
}
