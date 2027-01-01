package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** One of the two buttons of a [WorkplaceWindow]. */
data class WindowAction(val text: String, val enabled: Boolean = true, val onClick: () -> Unit)

/**
 * A small window over the page with two small buttons at its end: a question, or something to set.
 *
 * @param text a quiet line under the title.
 * @param content what there is to set; without it the window only asks.
 */
@Composable
fun WorkplaceWindow(
    title: String,
    other: WindowAction,
    main: WindowAction,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val colours = WorkplaceTheme.colours
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = modifier
                .padding(horizontal = Spacing.window)
                .widthIn(max = Sizes.dialog)
                .fillMaxWidth()
                .semantics { paneTitle = title },
            shape = RoundedCornerShape(Corners.sheet),
            color = colours.sheet,
            contentColor = colours.text
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (content == null) Spacing.window else Spacing.page)
                    .padding(top = Spacing.window, bottom = Spacing.medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
                    Text(
                        text = title,
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    if (text != null) {
                        val style = MaterialTheme.typography.run { if (content == null) bodyMedium else titleSmall }
                        Text(text = text, color = colours.textQuiet, style = style)
                    }
                }
                content?.invoke(this)
                WindowActions(other, main, Modifier.align(Alignment.End))
            }
        }
    }
}

@Composable
private fun WindowActions(other: WindowAction, main: WindowAction, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.End)
    ) {
        WorkplaceButton(
            text = other.text,
            onClick = other.onClick,
            kind = WorkplaceButtonKind.Text,
            size = WorkplaceButtonSize.Small,
            enabled = other.enabled
        )
        WorkplaceButton(
            text = main.text,
            onClick = main.onClick,
            size = WorkplaceButtonSize.Small,
            enabled = main.enabled
        )
    }
}
