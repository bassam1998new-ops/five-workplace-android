package space.thefive.workplace.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.launch

/**
 * A voice note that is being recorded.
 *
 * @param levels how loud it was, from 0 to 1, oldest first.
 */
@Immutable
data class VoiceRecording(val seconds: Long, val levels: List<Float> = emptyList())

/** What the person does with the microphone. The page itself records nothing. */
sealed interface VoiceAction {
    data object Start : VoiceAction

    /** Also comes after a [Start] that recorded nothing, as when the microphone is not allowed yet. */
    data object Send : VoiceAction

    data object Cancel : VoiceAction
}

/**
 * How loud a voice is, as a row of lines.
 *
 * @param played the share that was heard already; the rest is fainter. Null while it is not being played.
 */
@Composable
fun WorkplaceVoiceWave(levels: List<Float>, modifier: Modifier = Modifier, played: Float? = null) {
    val colour = LocalContentColor.current
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.height(Sizes.voiceWave)) {
        if (levels.isEmpty()) return@Canvas
        val step = size.width / levels.size
        val line = minOf(Sizes.voiceLine.toPx(), step * WIDEST_LINE)
        levels.forEachIndexed { index, level ->
            val tall = (size.height * level.coerceIn(0f, 1f)).coerceAtLeast(line)
            val start = index * step + (step - line) / 2
            val heard = played == null || index < played * levels.size
            drawRoundRect(
                color = if (heard) colour else colour.copy(alpha = NOT_HEARD),
                topLeft = Offset(if (mirrored) size.width - start - line else start, (size.height - tall) / 2),
                size = Size(line, tall),
                cornerRadius = CornerRadius(line / 2)
            )
        }
    }
}

/** Takes the place of the message field while a voice note is being recorded. */
@Composable
internal fun RecordingBar(recording: VoiceRecording, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val spoken = stringResource(R.string.design_voice_recording, elapsedText(recording.seconds))
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Corners.project),
        color = colours.urgentSoft,
        contentColor = colours.onUrgentSoft
    ) {
        Row(
            modifier = Modifier.heightIn(min = Sizes.field).padding(start = Spacing.large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(Spacing.small).background(colours.urgent, CircleShape))
            Text(
                text = elapsedText(recording.seconds),
                modifier = Modifier.clearAndSetSemantics { contentDescription = spoken },
                style = MaterialTheme.typography.titleMedium
            )
            WorkplaceVoiceWave(recording.levels.takeLast(SHOWN_LEVELS), Modifier.weight(1f))
            TextButton(
                onClick = onCancel,
                colors = ButtonDefaults.textButtonColors(contentColor = colours.onUrgentSoft)
            ) {
                Icon(
                    painterResource(R.drawable.design_ic_chevron_left),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSmall)
                )
                Text(
                    text = stringResource(R.string.design_voice_slide),
                    style = MaterialTheme.typography.labelMediumEmphasized
                )
            }
        }
    }
}

/**
 * Held, it records; let go, it sends; slid towards the start, it cancels. TalkBack starts and sends with a double tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VoiceButton(recording: Boolean, onVoice: (VoiceAction) -> Unit, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val haptics = LocalHapticFeedback.current
    val latest by rememberUpdatedState(onVoice)
    val isRecording by rememberUpdatedState(recording)
    val towardsStart = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1 else -1
    val name = stringResource(if (recording) R.string.design_voice_send else R.string.design_voice_record)
    val hold = stringResource(R.string.design_voice_hold)
    val tooltip = rememberTooltipState()
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(
        targetValue = if (recording) HELD_SCALE else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "microphone"
    )
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(hold) } },
        state = tooltip,
        enableUserInput = false
    ) {
        Box(
            modifier = modifier
                .size(Sizes.field)
                .scale(scale)
                .clip(if (recording) CircleShape else RoundedCornerShape(Corners.menu))
                .background(if (recording) colours.urgent else colours.action)
                .semantics {
                    role = Role.Button
                    contentDescription = name
                    onClick {
                        latest(if (isRecording) VoiceAction.Send else VoiceAction.Start)
                        true
                    }
                }
                .pointerInput(towardsStart) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val held = awaitLongPressOrCancellation(down.id)
                        if (held == null) {
                            scope.launch { tooltip.show() }
                            return@awaitEachGesture
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        latest(VoiceAction.Start)
                        latest(if (slidAway(down, towardsStart)) VoiceAction.Cancel else VoiceAction.Send)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.design_ic_mic),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = if (recording) colours.onUrgent else colours.onAction
            )
        }
    }
}

/** Follows the finger until it lets go, or until it has gone far enough towards the start. */
private suspend fun AwaitPointerEventScope.slidAway(down: PointerInputChange, towardsStart: Int): Boolean {
    val far = Sizes.slideToCancel.toPx()
    while (true) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: return true
        val slid = (change.position.x - down.position.x) * towardsStart
        change.consume()
        if (slid > far) return true
        if (change.changedToUpIgnoreConsumed()) return false
    }
}

private const val SHOWN_LEVELS = 22
private const val WIDEST_LINE = 0.6f
private const val NOT_HEARD = 0.4f
private const val HELD_SCALE = 1.25f
