package space.thefive.workplace.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDirection

/**
 * A place to write. While it is written in, it shows an outer green ring.
 *
 * @param name says what to write; shown while the field is empty.
 * @param plain no fill and no ring, for a field that stands in a list; its words line up with the words of the rows.
 * @param onDone the person pressed the done key of the keyboard; without it a [tall] field starts a new line.
 * @param label short heading above the field.
 * @param problem shown below the field in urgent colour and read by TalkBack.
 */
@Composable
fun WorkplaceTextField(
    text: String,
    onTextChange: (String) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    tall: Boolean = false,
    plain: Boolean = false,
    onDone: (() -> Unit)? = null,
    label: String? = null,
    problem: String? = null,
    enabled: Boolean = true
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
        FieldInput(text, onTextChange, name, tall, plain, onDone, problem, enabled)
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

@Composable
private fun FieldInput(
    text: String,
    onTextChange: (String) -> Unit,
    name: String,
    tall: Boolean,
    plain: Boolean,
    onDone: (() -> Unit)?,
    problem: String?,
    enabled: Boolean
) {
    val colours = WorkplaceTheme.colours
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                contentDescription = name
                if (problem != null) error(problem)
            },
        enabled = enabled,
        textStyle = FieldStyle.copy(color = colours.text, textDirection = TextDirection.Content),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = if (onDone == null) ImeAction.Default else ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        singleLine = !tall,
        cursorBrush = SolidColor(colours.text),
        decorationBox = { innerTextField ->
            FieldBox(text.isEmpty(), name, tall, plain, focused, problem != null, innerTextField)
        }
    )
}

@Composable
private fun FieldBox(
    empty: Boolean,
    name: String,
    tall: Boolean,
    plain: Boolean,
    focused: Boolean,
    wrong: Boolean,
    innerTextField: @Composable () -> Unit
) {
    val colours = WorkplaceTheme.colours
    val shape = RoundedCornerShape(Corners.medium)
    val fill = if (plain) Color.Transparent else colours.field
    val vertical = if (tall) Spacing.fieldVertical else Spacing.medium
    val border = if (wrong && !plain) {
        Modifier.border(BorderStroke(Sizes.stroke, colours.urgent), shape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (tall) Sizes.fieldTall else Sizes.field)
            .then(if (focused && !plain) Modifier.focusRing(colours.good) else Modifier)
            .background(fill, shape)
            .then(border)
            .padding(horizontal = if (plain) Spacing.tiny else Spacing.fieldSide, vertical = vertical),
        contentAlignment = if (tall) Alignment.TopStart else Alignment.CenterStart
    ) {
        if (empty) {
            Text(
                text = name,
                modifier = Modifier.clearAndSetSemantics {},
                color = colours.textQuiet,
                style = FieldStyle
            )
        }
        innerTextField()
    }
}

private fun Modifier.focusRing(colour: Color): Modifier = drawBehind {
    val stroke = Sizes.focusRing.toPx()
    val outset = Sizes.stroke.toPx() + stroke / 2f
    val corner = Corners.medium.toPx() + outset
    drawRoundRect(
        color = colour,
        topLeft = Offset(-outset, -outset),
        size = Size(size.width + outset * 2, size.height + outset * 2),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = stroke)
    )
}
