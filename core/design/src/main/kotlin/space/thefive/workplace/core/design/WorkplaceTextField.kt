package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization

/**
 * A place to write. It has no ring around it when it is written in.
 *
 * @param name says what to write; shown while the field is empty.
 * @param onDone the person pressed the done key of the keyboard; without it a [tall] field starts a new line.
 */
@Composable
fun WorkplaceTextField(
    text: String,
    onTextChange: (String) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    tall: Boolean = false,
    plain: Boolean = false,
    onDone: (() -> Unit)? = null
) {
    val colours = WorkplaceTheme.colours
    val container = if (plain) Color.Transparent else colours.field
    TextField(
        value = text,
        onValueChange = onTextChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (tall) Sizes.fieldTall else Sizes.field)
            .semantics { contentDescription = name },
        textStyle = MaterialTheme.typography.bodyMedium,
        placeholder = {
            Text(
                text = name,
                modifier = Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.bodyMedium
            )
        },
        singleLine = !tall,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = if (onDone == null) ImeAction.Default else ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        shape = RoundedCornerShape(Corners.medium),
        colors = TextFieldDefaults.colors(
            focusedTextColor = colours.text,
            unfocusedTextColor = colours.text,
            focusedContainerColor = if (plain) Color.Transparent else colours.fieldStrong,
            unfocusedContainerColor = container,
            cursorColor = colours.text,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedPlaceholderColor = colours.textQuiet,
            unfocusedPlaceholderColor = colours.textQuiet
        )
    )
}
