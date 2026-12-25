package space.thefive.workplace.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** The round mark in front of something that can be done. Done, it turns into a green cookie. */
@Composable
fun WorkplaceCheck(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .size(Sizes.touch)
            .clip(CircleShape)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) { CheckMark(checked) }
}

/** The mark alone, for a row that is itself the thing to press. */
@Composable
fun CheckMark(checked: Boolean, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val shape = rememberMorphingShape(if (checked) MaterialShapes.Cookie9Sided else MaterialShapes.Circle)
    val size = if (checked) Sizes.checkDone else Sizes.check
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(
                if (checked) {
                    Modifier.background(colours.good)
                } else {
                    Modifier.border(BorderStroke(Sizes.dotRim, colours.textQuiet), shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                painterResource(R.drawable.design_ic_check),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconSmall),
                tint = colours.onGood
            )
        }
    }
}
