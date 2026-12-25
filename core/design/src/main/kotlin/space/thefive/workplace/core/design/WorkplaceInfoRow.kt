package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp

/**
 * A row that tells something and is not itself pressed; what is in it can be.
 *
 * @param start less when [leading] brings its own room, such as a check.
 * @param done the title is struck through.
 */
@Composable
fun WorkplaceInfoRow(
    title: String,
    modifier: Modifier = Modifier,
    secondLine: String? = null,
    start: Dp = Spacing.page,
    done: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colours = WorkplaceTheme.colours
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.menuRow)
            .padding(start = start, end = Spacing.page, top = Spacing.tiny, bottom = Spacing.tiny),
        horizontalArrangement = Arrangement.spacedBy(if (start < Spacing.page) Spacing.tiny else Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            Text(
                text = title,
                color = if (done) colours.textQuiet else colours.text,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                style = MaterialTheme.typography.titleMedium
            )
            if (secondLine != null) {
                Text(text = secondLine, color = colours.textQuiet, style = MaterialTheme.typography.bodySmall)
            }
        }
        trailing?.invoke()
    }
}
