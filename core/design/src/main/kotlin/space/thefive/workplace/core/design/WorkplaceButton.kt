package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp

/** How much a button asks for: the thing to do, another way, something urgent, or an action on a soft card. */
enum class WorkplaceButtonKind { Main, Quiet, Danger, OnSoft }

enum class WorkplaceButtonSize(internal val height: Dp, internal val pressedCorner: Dp, internal val side: Dp) {
    Small(Sizes.buttonSmall, Corners.pressed, Spacing.button),

    /** On a page of settings or a page that holds only a message. */
    OnPage(Sizes.buttonOnPage, Corners.pressed, Spacing.wideButton),
    Normal(Sizes.button, Corners.pressed, Spacing.large),

    /** At the foot of a page. */
    Large(Sizes.buttonLarge, Corners.medium, Spacing.large),

    /** Side by side at the end of a sheet with a choice. */
    OnSheet(Sizes.buttonOnSheet, Corners.pressed, Spacing.wideButton);

    /** These sizes lie on cards and sheets, where the lighter quiet colour would be lost. */
    internal val strong: Boolean get() = this == OnPage || this == OnSheet

    internal val textStyle: TextStyle
        @Composable @ReadOnlyComposable
        get() = when (this) {
            Small -> MaterialTheme.typography.labelMedium
            OnPage, Normal -> MaterialTheme.typography.labelLarge
            Large, OnSheet -> LargeButtonStyle
        }
}

/** How much is left of the colours of something that is off. */
internal const val OFF_ALPHA = 0.4f

/** While [loading] the button keeps its size, shows that it is working and cannot be pressed. */
@Composable
fun WorkplaceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: WorkplaceButtonKind = WorkplaceButtonKind.Main,
    size: WorkplaceButtonSize = WorkplaceButtonSize.Normal,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    interactionSource: MutableInteractionSource? = null
) {
    val colours = WorkplaceTheme.colours
    val (container, content) = when (kind) {
        WorkplaceButtonKind.Main -> colours.action to colours.onAction
        WorkplaceButtonKind.Quiet -> (if (size.strong) colours.fieldStrong else colours.field) to colours.text
        WorkplaceButtonKind.Danger -> colours.urgent to colours.onUrgent
        WorkplaceButtonKind.OnSoft -> colours.veil to LocalContentColor.current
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
            .semantics {
                if (loading) {
                    contentDescription = text
                    stateDescription = busy
                }
            },
        enabled = enabled && !loading,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = if (loading) container else container.faded(),
            disabledContentColor = if (loading) content else content.faded()
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = size.side, vertical = Spacing.tiny),
        interactionSource = interactionSource
    ) {
        Box(contentAlignment = Alignment.Center) {
            ButtonLabel(text, icon, Modifier.alpha(if (loading) 0f else 1f), size.textStyle)
            if (loading) Working(content)
        }
    }
}

/** The words on a button, after its icon when it has one. */
@Composable
internal fun ButtonLabel(
    text: String,
    @DrawableRes icon: Int?,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
        }
        Text(text = text, textAlign = TextAlign.Center, style = style)
    }
}

@Composable
private fun Working(colour: Color) {
    val modifier = Modifier.size(Sizes.icon).clearAndSetSemantics {}
    if (WorkplaceTheme.calmMotion) {
        LoadingIndicator(progress = { 1f }, modifier = modifier, color = colour)
    } else {
        LoadingIndicator(modifier = modifier, color = colour)
    }
}

/** An off control keeps its own colours, only fainter, so it still reads on a soft card. */
internal fun Color.faded(): Color = copy(alpha = alpha * OFF_ALPHA)
