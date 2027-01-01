package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * A place to write. While it is written in, it shows an outer green ring.
 *
 * @param name says what to write; shown while the field is empty.
 * @param look in a [FieldLook.Plain] field the words line up with the words of the rows around it.
 * @param next the keyboard leads to the field after this one; off for the last field.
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
    look: FieldLook = FieldLook.Form,
    kind: FieldKind = FieldKind.Words,
    next: Boolean = false,
    onDone: (() -> Unit)? = null,
    label: String? = null,
    problem: String? = null,
    enabled: Boolean = true
) {
    val colours = WorkplaceTheme.colours
    var focused by remember { mutableStateOf(false) }
    // Words in the other direction, such as an email in Arabic, still stand on the side of the label.
    val side = if (LocalLayoutDirection.current == LayoutDirection.Rtl) TextAlign.Right else TextAlign.Left
    val style = if (look == FieldLook.SignIn) SignInFieldStyle else FieldStyle
    FieldFrame(label = label, problem = problem, enabled = enabled, modifier = modifier) {
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .semantics {
                    contentDescription = name
                    if (kind == FieldKind.Secret) password()
                    if (problem != null) error(problem)
                },
            enabled = enabled,
            textStyle = style.copy(color = colours.text, textAlign = side, textDirection = TextDirection.Content),
            keyboardOptions = KeyboardOptions(
                capitalization = kind.capitals,
                keyboardType = kind.keyboard,
                imeAction = when {
                    next -> ImeAction.Next
                    onDone != null -> ImeAction.Done
                    else -> ImeAction.Default
                }
            ),
            keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
            singleLine = !tall,
            visualTransformation = if (kind == FieldKind.Secret) hidden else VisualTransformation.None,
            cursorBrush = SolidColor(colours.text),
            decorationBox = { typedText ->
                FieldBox(look, tall, focused = focused, wrong = problem != null) {
                    if (text.isEmpty()) {
                        Text(
                            text = name,
                            modifier = Modifier.clearAndSetSemantics {},
                            color = colours.textQuiet,
                            style = style
                        )
                    }
                    Box(Modifier.fillMaxWidth()) { typedText() }
                }
            }
        )
    }
}

@Composable
private fun FieldBox(
    look: FieldLook,
    tall: Boolean,
    focused: Boolean,
    wrong: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val colours = WorkplaceTheme.colours
    val signIn = look == FieldLook.SignIn
    val corner = if (signIn) Corners.pressed else Corners.medium
    val shape = RoundedCornerShape(corner)
    val filled = if (look == FieldLook.Plain) {
        Modifier.padding(horizontal = Spacing.tiny)
    } else {
        Modifier
            .then(if (focused) Modifier.focusRing(colours.good, corner) else Modifier)
            .background(colours.field, shape)
            .then(if (wrong) Modifier.border(Sizes.stroke, colours.urgent, shape) else Modifier)
            .padding(horizontal = if (signIn) Spacing.large else Spacing.fieldSide)
    }
    val height = when {
        tall -> Sizes.fieldTall
        signIn -> Sizes.buttonLarge
        else -> Sizes.field
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .then(filled)
            .padding(vertical = if (tall) Spacing.fieldVertical else Spacing.medium),
        contentAlignment = if (tall) Alignment.TopStart else Alignment.CenterStart,
        content = content
    )
}

private val hidden = PasswordVisualTransformation()

private fun Modifier.focusRing(colour: Color, around: Dp): Modifier = drawBehind {
    val stroke = Sizes.focusRing.toPx()
    val outset = Sizes.stroke.toPx() + stroke / 2f
    val corner = around.toPx() + outset
    drawRoundRect(
        color = colour,
        topLeft = Offset(-outset, -outset),
        size = Size(size.width + outset * 2, size.height + outset * 2),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = stroke)
    )
}
