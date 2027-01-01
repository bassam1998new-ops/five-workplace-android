package space.thefive.workplace.core.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * The code from an email or a text message, one box for each digit. It runs left to right in Arabic too.
 *
 * @param problem shown below the boxes, which shake once when it appears.
 * @param checking the code is being looked at: the boxes are faint and cannot be written in.
 */
@Composable
fun WorkplaceCodeField(
    code: String,
    onCodeChange: (String) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    length: Int = 6,
    problem: String? = null,
    checking: Boolean = false,
    onDone: () -> Unit = {}
) {
    val shake = remember { Animatable(0f) }
    val calm = WorkplaceTheme.calmMotion
    LaunchedEffect(problem) { if (problem != null && !calm) shake.animateTo(0f, shakeSpec) }
    FieldFrame(label = null, problem = problem, enabled = !checking, modifier = modifier) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BasicTextField(
                value = code,
                onValueChange = { typed -> onCodeChange(typed.filter { it in '0'..'9' }.take(length)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shake.value.dp.roundToPx(), 0) }
                    .semantics {
                        contentDescription = name
                        contentType = ContentType.SmsOtpCode
                        if (problem != null) error(problem)
                    },
                enabled = !checking,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                singleLine = true,
                decorationBox = { typedText ->
                    Box {
                        Box(Modifier.matchParentSize().alpha(0f)) { typedText() }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.narrow)) {
                            repeat(length) { DigitBox(digit = code.getOrNull(it), next = it == code.length) }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun RowScope.DigitBox(digit: Char?, next: Boolean) {
    val colours = WorkplaceTheme.colours
    val corner by animateDpAsState(
        targetValue = if (digit == null) Corners.medium else Sizes.digit / 2,
        animationSpec = if (WorkplaceTheme.calmMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "digit corner"
    )
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = Sizes.digit)
            .background(if (digit == null) colours.field else colours.lilac, shape)
            .then(if (next) Modifier.border(Sizes.radioStroke, colours.text, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (digit != null) Text(text = digit.toString(), color = colours.onSoft, style = DigitStyle)
    }
}

/** To one side, the other and back, in dp. */
private val shakeSpec = keyframes {
    durationMillis = 400
    -9f at 100
    8f at 200
    -5f at 300
}
