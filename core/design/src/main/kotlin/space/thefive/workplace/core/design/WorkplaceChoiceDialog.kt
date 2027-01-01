package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** A centred modal choice with a title and two pill actions, matching the frozen Android dialogs. */
@Composable
fun WorkplaceChoiceDialog(
    title: String,
    secondaryText: String,
    onSecondary: () -> Unit,
    primaryText: String,
    onPrimary: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null
) {
    val colours = WorkplaceTheme.colours
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.section)
                .widthIn(max = Sizes.dialog)
                .semantics { paneTitle = title },
            shape = RoundedCornerShape(Corners.sheet),
            color = colours.sheet,
            contentColor = colours.text
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = Spacing.page,
                        end = Spacing.page,
                        top = Spacing.section,
                        bottom = Spacing.page
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.page)
            ) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
                if (text != null) {
                    Text(
                        text = text,
                        color = colours.textQuiet,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                WorkplaceButtonRow(
                    secondaryText = secondaryText,
                    onSecondary = onSecondary,
                    primaryText = primaryText,
                    onPrimary = onPrimary
                )
            }
        }
    }
}
