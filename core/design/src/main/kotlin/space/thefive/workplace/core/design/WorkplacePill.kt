package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription

/**
 * A short state on a card, such as how late something is. An [urgent] one is red. Give a
 * [colour] to one that is not on a coloured card already.
 */
@Composable
fun WorkplacePill(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    urgent: Boolean = false,
    colour: SoftColour? = null
) {
    val colours = WorkplaceTheme.colours
    val content = if (urgent) colours.onUrgent else colours.onSoft
    Row(
        modifier = modifier
            .background(
                if (urgent) colours.urgent else colour?.background ?: colours.veil,
                RoundedCornerShape(Corners.medium)
            )
            .heightIn(min = Sizes.pill)
            .padding(horizontal = Spacing.small, vertical = Spacing.tiny),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconTiny),
                tint = content
            )
        }
        Text(text = text, color = content, style = MaterialTheme.typography.labelMediumEmphasized)
    }
}
