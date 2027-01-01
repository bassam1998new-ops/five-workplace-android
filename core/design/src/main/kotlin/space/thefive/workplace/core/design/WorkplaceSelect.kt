package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * A field of a form that is filled by picking: it shows what is [chosen], and pressing it opens the choices.
 *
 * @param icon says what opens: a list, or the days.
 */
@Composable
fun WorkplaceSelect(
    label: String,
    chosen: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int = R.drawable.design_ic_expand_more
) {
    val colours = WorkplaceTheme.colours
    FieldFrame(label = label, problem = null, enabled = enabled, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.field)
                .clip(RoundedCornerShape(Corners.medium))
                .background(colours.field)
                .clickable(enabled = enabled, role = Role.DropdownList, onClick = onClick)
                .semantics { contentDescription = label }
                .padding(horizontal = Spacing.fieldSide, vertical = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = chosen, modifier = Modifier.weight(1f), color = colours.text, style = FieldStyle)
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconSmall),
                tint = colours.text
            )
        }
    }
}
