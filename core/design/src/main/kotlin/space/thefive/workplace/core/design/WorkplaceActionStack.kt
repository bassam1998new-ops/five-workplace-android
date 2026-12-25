package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

/** One of the things the main action offers. */
@Immutable
data class StackAction(
    val text: String,
    @param:DrawableRes val icon: Int,
    val colour: SoftColour,
    val onClick: () -> Unit
)

/**
 * The choices of a main action, one above another where it was. Put it in the same box as that action: its close
 * button lands on it. Pressing outside or going back closes it.
 */
@Composable
fun WorkplaceActionStack(
    open: Boolean,
    onClose: () -> Unit,
    actions: List<StackAction>,
    modifier: Modifier = Modifier
) {
    if (!open) return
    val shown = remember { MutableTransitionState(false) }.apply { targetState = true }
    Popup(
        alignment = Alignment.BottomEnd,
        onDismissRequest = onClose,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
            horizontalAlignment = Alignment.End
        ) {
            actions.forEach { action ->
                AnimatedVisibility(
                    visibleState = shown,
                    enter = fadeIn() + slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it }
                ) {
                    ActionPill(action) {
                        onClose()
                        action.onClick()
                    }
                }
            }
            CloseButton(onClose)
        }
    }
}

@Composable
private fun ActionPill(action: StackAction, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.heightIn(min = Sizes.buttonLarge),
        shape = CircleShape,
        color = action.colour.background,
        contentColor = action.colour.content
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.page, vertical = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(action.icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
            Text(text = action.text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit) {
    Surface(
        onClick = onClose,
        modifier = Modifier.size(Sizes.buttonLarge),
        shape = CircleShape,
        color = WorkplaceTheme.colours.action,
        contentColor = WorkplaceTheme.colours.onAction
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painterResource(R.drawable.design_ic_close),
                contentDescription = stringResource(R.string.design_close),
                modifier = Modifier.size(Sizes.icon)
            )
        }
    }
}
