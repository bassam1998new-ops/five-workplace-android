package space.thefive.workplace.core.design

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** An on or off setting with a check or a cross in its thumb. [name] says what it switches. */
@Composable
fun WorkplaceSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
) {
    val colours = WorkplaceTheme.colours
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier
            .alpha(if (enabled) 1f else OFF_ALPHA)
            .semantics { contentDescription = name },
        thumbContent = {
            Icon(
                painterResource(if (checked) R.drawable.design_ic_check else R.drawable.design_ic_close),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconTiny)
            )
        },
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colours.onAction,
            checkedTrackColor = colours.action,
            checkedIconColor = colours.action,
            uncheckedThumbColor = colours.textQuiet,
            uncheckedTrackColor = colours.fieldStrong,
            uncheckedBorderColor = Color.Transparent,
            uncheckedIconColor = colours.fieldStrong,
            disabledCheckedThumbColor = colours.onAction,
            disabledCheckedTrackColor = colours.action,
            disabledCheckedIconColor = colours.action,
            disabledUncheckedThumbColor = colours.textQuiet,
            disabledUncheckedTrackColor = colours.fieldStrong,
            disabledUncheckedBorderColor = Color.Transparent,
            disabledUncheckedIconColor = colours.fieldStrong
        ),
        interactionSource = interactionSource
    )
}
