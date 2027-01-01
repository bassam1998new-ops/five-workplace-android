package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

/**
 * Where a field stands: in a form; alone on a page or above a list, where it is a little lower; or in a list, where it
 * has no fill and no ring.
 */
enum class FieldLook { Form, Low, Plain }

/** What is written in a field. It decides which keyboard opens. */
enum class FieldKind(internal val keyboard: KeyboardType, internal val capitals: KeyboardCapitalization) {
    Words(KeyboardType.Text, KeyboardCapitalization.Sentences),
    Name(KeyboardType.Text, KeyboardCapitalization.Words),
    Email(KeyboardType.Email, KeyboardCapitalization.None),
    Number(KeyboardType.Number, KeyboardCapitalization.None),

    /** Hidden while it is written, such as a password or a key. */
    Secret(KeyboardType.Password, KeyboardCapitalization.None),

    /** A short code in capital letters, such as the code of a company. */
    Capitals(KeyboardType.Ascii, KeyboardCapitalization.Characters)
}

/** What every field of a form shares: its [label] above it, and what is wrong with it below. */
@Composable
internal fun FieldFrame(
    label: String?,
    problem: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colours = WorkplaceTheme.colours
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else OFF_ALPHA),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        if (label != null) {
            Text(
                text = label,
                modifier = Modifier.padding(start = Spacing.tiny),
                color = colours.text,
                style = MaterialTheme.typography.titleSmall
            )
        }
        content()
        if (problem != null) {
            Text(
                text = problem,
                modifier = Modifier.padding(start = Spacing.tiny),
                color = colours.urgentText,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
