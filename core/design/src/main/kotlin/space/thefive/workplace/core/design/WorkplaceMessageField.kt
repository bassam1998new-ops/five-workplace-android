package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDirection

/**
 * Where a message is written. It grows with the message, up to a few lines.
 *
 * @param name says what to write; shown while the field is empty.
 * @param leading and [trailing] stand in the field, before and after the words.
 */
@Composable
fun WorkplaceMessageField(
    message: TextFieldState,
    name: String,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {}
) {
    val colours = WorkplaceTheme.colours
    BasicTextField(
        state = message,
        modifier = modifier.semantics { contentDescription = name },
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = colours.text,
            textDirection = TextDirection.Content
        ),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = MOST_LINES),
        cursorBrush = SolidColor(colours.text),
        decorator = { field ->
            Row(
                modifier = Modifier
                    .background(colours.field, RoundedCornerShape(Corners.project))
                    .heightIn(min = Sizes.field)
                    .padding(horizontal = Spacing.tiny),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leading()
                Box(
                    modifier = Modifier.weight(1f).padding(horizontal = Spacing.tiny, vertical = Spacing.medium),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (message.text.isEmpty()) {
                        Text(
                            text = name,
                            modifier = Modifier.clearAndSetSemantics {},
                            color = colours.textQuiet,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    field()
                }
                trailing()
            }
        }
    )
}

private const val MOST_LINES = 5
