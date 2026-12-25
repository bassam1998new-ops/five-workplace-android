package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

@Immutable
data class WorkplaceMenuItem(
    val text: String,
    @param:DrawableRes val icon: Int,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    /** Deletes or removes something. */
    val dangerous: Boolean = false,
    /** The current choice; shows a check. */
    val chosen: Boolean = false
)

/**
 * A menu at its anchor: put it in the same box as the button that opens it. A line separates the [groups].
 * Picking an item closes the menu.
 */
@Composable
fun WorkplaceMenu(
    open: Boolean,
    onClose: () -> Unit,
    groups: List<List<WorkplaceMenuItem>>,
    modifier: Modifier = Modifier
) {
    val colours = WorkplaceTheme.colours
    DropdownMenu(
        expanded = open,
        onDismissRequest = onClose,
        modifier = modifier,
        shape = RoundedCornerShape(Corners.menu),
        containerColor = colours.sheet
    ) {
        groups.forEachIndexed { index, items ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.tiny),
                    color = colours.line
                )
            }
            items.forEach { MenuRow(it, onClose) }
        }
    }
}

@Composable
private fun MenuRow(item: WorkplaceMenuItem, onClose: () -> Unit) {
    val colours = WorkplaceTheme.colours
    val colour = if (item.dangerous) colours.urgentText else colours.text
    DropdownMenuItem(
        text = { Text(text = item.text, style = MaterialTheme.typography.labelLarge) },
        onClick = {
            onClose()
            item.onClick()
        },
        modifier = Modifier
            .padding(horizontal = Spacing.small - Spacing.hair)
            .sizeIn(minWidth = Sizes.menuWidth, minHeight = Sizes.menuRow)
            .clip(RoundedCornerShape(Corners.pressed))
            .then(if (item.chosen) Modifier.semantics { selected = true } else Modifier),
        leadingIcon = { Icon(painterResource(item.icon), contentDescription = null) },
        trailingIcon = if (item.chosen) {
            { Icon(painterResource(R.drawable.design_ic_check), contentDescription = null) }
        } else {
            null
        },
        enabled = item.enabled,
        colors = MenuDefaults.itemColors(textColor = colour, leadingIconColor = colour, trailingIconColor = colour)
    )
}
