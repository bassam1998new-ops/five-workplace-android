package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp

/**
 * How much a button asks for: the thing to do, another way, a quiet outline, only words, something urgent, or on a soft
 * card.
 */
enum class WorkplaceButtonKind { Main, Quiet, Outlined, Text, Danger, OnSoft }

enum class WorkplaceButtonSize(internal val height: Dp, internal val pressedCorner: Dp, internal val side: Dp) {
    Small(Sizes.buttonSmall, Corners.pressed, Spacing.button),

    /** At the end of a row of settings. */
    InRow(Sizes.buttonSmall, Corners.pressed, Spacing.button),

    /** On a page of settings or a page that holds only a message. */
    OnPage(Sizes.buttonOnPage, Corners.pressed, Spacing.wideButton),
    Normal(Sizes.button, Corners.pressed, Spacing.large),

    /** At the foot of a page. */
    Large(Sizes.buttonLarge, Corners.medium, Spacing.large),

    /** Side by side at the end of a sheet with a choice. */
    OnSheet(Sizes.buttonOnSheet, Corners.pressed, Spacing.wideButton);

    /** Beside cards, sheets and rows of settings the lighter quiet colour would be lost. */
    internal val strong: Boolean get() = this == InRow || this == OnPage || this == OnSheet

    internal val textStyle: TextStyle
        @Composable @ReadOnlyComposable
        get() = when (this) {
            Small -> MaterialTheme.typography.labelMedium
            InRow, OnPage, Normal -> MaterialTheme.typography.labelLarge
            Large, OnSheet -> LargeButtonStyle
        }
}

/** How much is left of the colours of something that is off. */
internal const val OFF_ALPHA = 0.42f

/** How much is left of the colours of an icon button that is off. */
internal const val ICON_OFF_ALPHA = 0.4f

/** While [working] is set the button shows those words instead of [text], looks off and cannot be pressed. */
@Composable
fun WorkplaceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: WorkplaceButtonKind = WorkplaceButtonKind.Main,
    size: WorkplaceButtonSize = WorkplaceButtonSize.Normal,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
    working: String? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val colours = WorkplaceTheme.colours
    val active = enabled && working == null
    val (container, content) = when (kind) {
        WorkplaceButtonKind.Main -> colours.action to colours.onAction
        WorkplaceButtonKind.Quiet -> (if (size.strong) colours.fieldStrong else colours.field) to colours.text
        WorkplaceButtonKind.Outlined, WorkplaceButtonKind.Text -> Color.Transparent to colours.text
        WorkplaceButtonKind.Danger -> colours.urgent to colours.onUrgent
        WorkplaceButtonKind.OnSoft -> colours.veil to LocalContentColor.current
    }
    val border = if (kind == WorkplaceButtonKind.Outlined) {
        BorderStroke(Sizes.line, colours.line)
    } else {
        null
    }
    val busy = stringResource(R.string.design_controls_busy)
    Button(
        onClick = onClick,
        shapes = ButtonShapes(
            shape = RoundedCornerShape(size.height / 2),
            pressedShape = RoundedCornerShape(size.pressedCorner)
        ),
        modifier = modifier
            .heightIn(min = size.height)
            .alpha(if (active) 1f else OFF_ALPHA)
            .semantics {
                if (working != null) stateDescription = busy
            },
        enabled = active,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container,
            disabledContentColor = content
        ),
        elevation = null,
        border = border,
        contentPadding = PaddingValues(horizontal = size.side, vertical = Spacing.tiny),
        interactionSource = interactionSource
    ) {
        ButtonLabel(working ?: text, icon, style = size.textStyle)
    }
}

/** The words on a button, after its icon when it has one. */
@Composable
internal fun ButtonLabel(
    text: String,
    @DrawableRes icon: Int?,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    gap: Dp = Spacing.small
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
        }
        Text(text = text, textAlign = TextAlign.Center, style = style)
    }
}

/** An off control keeps its own colours, only fainter, so it still reads on a soft card. */
internal fun Color.faded(factor: Float = OFF_ALPHA): Color = copy(alpha = alpha * factor)
