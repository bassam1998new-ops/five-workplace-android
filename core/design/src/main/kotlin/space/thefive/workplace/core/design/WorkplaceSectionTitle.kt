package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** The name of a part of a page, with how many there are or how far it is at the other side. */
@Composable
fun WorkplaceSectionTitle(text: String, modifier: Modifier = Modifier, count: String? = null) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Spacing.page, end = Spacing.page, top = Spacing.large, bottom = Spacing.tiny)
            .semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = WorkplaceTheme.colours.textQuiet,
            style = MaterialTheme.typography.labelLarge
        )
        if (count != null) {
            Text(
                text = count,
                color = WorkplaceTheme.colours.textQuiet,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
