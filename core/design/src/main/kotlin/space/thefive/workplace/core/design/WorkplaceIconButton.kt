package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource

enum class WorkplaceIconButtonKind { Plain, Filled, Main }

/** A button that is only an icon, so it must be given a [name] for TalkBack. */
@Composable
fun WorkplaceIconButton(
    @DrawableRes icon: Int,
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: WorkplaceIconButtonKind = WorkplaceIconButtonKind.Plain,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
) {
    val colours = WorkplaceTheme.colours
    val (container, content) = when (kind) {
        WorkplaceIconButtonKind.Plain -> Color.Transparent to LocalContentColor.current
        WorkplaceIconButtonKind.Filled -> colours.field to colours.text
        WorkplaceIconButtonKind.Main -> colours.action to colours.onAction
    }
    IconButton(
        onClick = onClick,
        shapes = IconButtonShapes(shape = CircleShape, pressedShape = RoundedCornerShape(Corners.pressed)),
        modifier = modifier.minimumInteractiveComponentSize().size(Sizes.iconButton),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.faded(ICON_OFF_ALPHA),
            disabledContentColor = content.faded(ICON_OFF_ALPHA)
        ),
        interactionSource = interactionSource
    ) {
        Icon(painterResource(icon), contentDescription = name)
    }
}

/** An icon that stays on or off, such as a microphone. On, it takes the action colour and squarer corners. */
@Composable
fun WorkplaceIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    @DrawableRes icon: Int,
    name: String,
    modifier: Modifier = Modifier,
    @DrawableRes checkedIcon: Int = icon,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
) {
    val colours = WorkplaceTheme.colours
    IconToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = IconToggleButtonShapes(
            shape = CircleShape,
            pressedShape = RoundedCornerShape(Corners.pressed),
            checkedShape = RoundedCornerShape(Corners.small)
        ),
        modifier = modifier.minimumInteractiveComponentSize().size(Sizes.iconButton),
        enabled = enabled,
        colors = IconButtonDefaults.iconToggleButtonColors(
            containerColor = colours.field,
            contentColor = colours.text,
            disabledContainerColor = (if (checked) colours.action else colours.field).faded(ICON_OFF_ALPHA),
            disabledContentColor = (if (checked) colours.onAction else colours.text).faded(ICON_OFF_ALPHA),
            checkedContainerColor = colours.action,
            checkedContentColor = colours.onAction
        ),
        interactionSource = interactionSource
    ) {
        Icon(painterResource(if (checked) checkedIcon else icon), contentDescription = name)
    }
}
