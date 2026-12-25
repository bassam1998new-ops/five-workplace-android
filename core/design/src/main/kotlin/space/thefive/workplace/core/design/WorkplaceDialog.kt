package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** A small window in the middle, for one quick choice. */
@Composable
fun WorkplaceDialog(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colours = WorkplaceTheme.colours
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = modifier
                .padding(horizontal = Spacing.large)
                .widthIn(max = Sizes.dialog)
                .semantics { paneTitle = title },
            shape = RoundedCornerShape(Corners.sheet),
            color = colours.sheet,
            contentColor = colours.text
        ) {
            Column(Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.page)) {
                Text(
                    text = title,
                    modifier = Modifier.padding(horizontal = Spacing.medium).semantics { heading() },
                    style = MaterialTheme.typography.headlineMediumEmphasized
                )
                content()
                TextButton(
                    onClick = onClose,
                    modifier = Modifier.align(Alignment.End).heightIn(min = Sizes.touch),
                    colors = ButtonDefaults.textButtonColors(contentColor = colours.text)
                ) { Text(stringResource(R.string.design_close), style = MaterialTheme.typography.labelLarge) }
            }
        }
    }
}
