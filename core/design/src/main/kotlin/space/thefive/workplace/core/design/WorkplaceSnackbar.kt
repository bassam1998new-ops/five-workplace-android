package space.thefive.workplace.core.design

import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay

internal class SnackbarMessage(val text: String, val actionLabel: String?) {
    val actionPressed = CompletableDeferred<Boolean>()
}

/** The one message on the screen. Material's own host queues messages; here the newest replaces the old one. */
@Stable
class WorkplaceSnackbarState {
    internal var current: SnackbarMessage? by mutableStateOf(null)
        private set

    /** Shows the message and waits until it is gone. True when its action was pressed. */
    suspend fun show(message: String, actionLabel: String? = null): Boolean {
        val mine = SnackbarMessage(message, actionLabel)
        current?.actionPressed?.complete(false)
        current = mine
        try {
            return mine.actionPressed.await()
        } finally {
            if (current === mine) current = null
        }
    }
}

/** Where the messages of [state] appear; put it at the bottom of the screen. */
@Composable
fun WorkplaceSnackbarHost(state: WorkplaceSnackbarState, modifier: Modifier = Modifier) {
    state.current?.let { TimeOut(it) }
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val slide = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    AnimatedContent(
        targetState = state.current,
        modifier = modifier,
        transitionSpec = {
            fadeIn(effects) + scaleIn(spatial, initialScale = SMALL) + slideInVertically(slide) { it } togetherWith
                fadeOut(effects) + scaleOut(effects, targetScale = SMALL)
        },
        label = "snackbar"
    ) { message ->
        if (message == null) {
            Box(Modifier.fillMaxWidth())
        } else {
            SnackbarBar(
                text = message.text,
                actionLabel = message.actionLabel,
                onAction = { message.actionPressed.complete(true) },
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    dismiss { message.actionPressed.complete(false) }
                }
            )
        }
    }
}

@Composable
private fun TimeOut(message: SnackbarMessage) {
    val context = LocalContext.current
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(message) {
        val hasAction = message.actionLabel != null
        val usual = if (hasAction) WITH_ACTION_MS else PLAIN_MS
        // "Time to take action" in the phone's settings; TalkBack alone does not change it.
        val asked = accessibility?.calculateRecommendedTimeoutMillis(
            originalTimeoutMillis = usual,
            containsIcons = false,
            containsText = true,
            containsControls = hasAction
        ) ?: usual
        val talkBack = context.getSystemService(AccessibilityManager::class.java).isTouchExplorationEnabled
        delay(if (talkBack) maxOf(asked, TALKBACK_MS) else asked)
        message.actionPressed.complete(false)
    }
}

@Composable
internal fun SnackbarBar(text: String, actionLabel: String?, onAction: () -> Unit, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    Snackbar(
        modifier = modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small),
        action = actionLabel?.let { label ->
            {
                TextButton(
                    onClick = onAction,
                    colors = ButtonDefaults.textButtonColors(contentColor = colours.snackAction)
                ) {
                    Text(text = label, style = MaterialTheme.typography.labelLargeEmphasized)
                }
            }
        },
        shape = RoundedCornerShape(Corners.snack),
        containerColor = colours.action,
        contentColor = colours.onAction
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(vertical = Spacing.tiny),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private const val PLAIN_MS = 3_000L
private const val WITH_ACTION_MS = 5_200L
private const val TALKBACK_MS = 10_000L
private const val SMALL = 0.9f
