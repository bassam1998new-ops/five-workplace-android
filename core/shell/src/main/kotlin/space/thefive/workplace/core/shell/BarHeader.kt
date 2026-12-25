package space.thefive.workplace.core.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.shortenedText

/**
 * Who or what an inner page is about, as the header of its bar.
 *
 * @param line stands under the title, such as what a person does right now.
 * @param onOpen opens more about it.
 */
@Composable
fun BarHeader(
    title: String,
    line: String?,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
    onOpen: (() -> Unit)? = null
) {
    val press = if (onOpen == null) {
        Modifier.padding(start = Spacing.small)
    } else {
        Modifier.clip(RoundedCornerShape(Corners.project)).clickable(role = Role.Button, onClick = onOpen)
    }
    Row(
        modifier = modifier
            .then(press)
            .fillMaxWidth()
            .heightIn(min = Sizes.field)
            .padding(end = Spacing.small, top = Spacing.tiny, bottom = Spacing.tiny),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        picture?.invoke()
        Column {
            HeaderLine(title, MaterialTheme.typography.titleMedium, Modifier.semantics { heading() })
            if (line != null) {
                HeaderLine(
                    text = line,
                    style = MaterialTheme.typography.bodySmall.copy(color = WorkplaceTheme.colours.textQuiet)
                )
            }
        }
    }
}

/** One line, until the phone's text is large. */
@Composable
private fun HeaderLine(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val whole = LocalDensity.current.fontScale >= LARGE_TEXT
    Text(
        text = text,
        modifier = if (whole) modifier else modifier.shortenedText(),
        maxLines = if (whole) Int.MAX_VALUE else 1,
        overflow = TextOverflow.Ellipsis,
        style = style
    )
}
