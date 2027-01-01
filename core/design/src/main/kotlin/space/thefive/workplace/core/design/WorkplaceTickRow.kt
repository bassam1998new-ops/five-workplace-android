package space.thefive.workplace.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role

/** A row with a square tick box in front; pressing anywhere on it toggles [checked]. */
@Composable
fun WorkplaceTickRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    secondLine: String? = null,
    locked: Boolean = false,
    leading: (@Composable () -> Unit)? = null
) {
    val colours = WorkplaceTheme.colours
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.tickRow)
            .toggleable(
                value = checked,
                enabled = !locked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(vertical = Spacing.rowVertical),
        horizontalArrangement = Arrangement.spacedBy(Spacing.rowGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TickBox(checked = checked, locked = locked)
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(text = title, color = colours.text, style = MaterialTheme.typography.titleSmall)
            if (secondLine != null) {
                Text(text = secondLine, color = colours.textQuiet, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (locked) {
            Icon(
                painterResource(R.drawable.design_ic_lock),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconSmall),
                tint = colours.text
            )
        }
    }
}

@Composable
private fun TickBox(checked: Boolean, locked: Boolean) {
    val colours = WorkplaceTheme.colours
    val shape = RoundedCornerShape(Corners.tick)
    Box(
        modifier = Modifier
            .alpha(if (locked) LOCKED_ALPHA else 1f)
            .size(Sizes.check)
            .clip(shape)
            .then(
                if (checked) {
                    Modifier.background(colours.action)
                } else {
                    Modifier.border(BorderStroke(Sizes.radioStroke, colours.textQuiet), shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                painterResource(R.drawable.design_ic_check),
                contentDescription = null,
                modifier = Modifier.size(Sizes.chipIcon),
                tint = colours.onAction
            )
        }
    }
}

private const val LOCKED_ALPHA = 0.5f
