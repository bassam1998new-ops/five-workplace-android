package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Says that something is going on right now. */
@Composable
fun WorkplaceLivePill(text: String, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    Row(
        modifier = modifier
            .background(colours.urgentSoft, RoundedCornerShape(Corners.medium))
            .heightIn(min = Sizes.pill)
            .padding(horizontal = Spacing.medium, vertical = Spacing.tiny),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(Spacing.small).background(colours.urgent, CircleShape))
        Text(text = text, color = colours.onUrgentSoft, style = MaterialTheme.typography.labelMediumEmphasized)
    }
}
