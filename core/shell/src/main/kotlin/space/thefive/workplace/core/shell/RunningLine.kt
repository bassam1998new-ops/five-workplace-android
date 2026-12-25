package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceIconToggleButton
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.elapsedText

@Immutable
data class RunningCall(
    val title: String,
    val seconds: Long,
    val microphoneOn: Boolean,
    val onMicrophoneChange: (Boolean) -> Unit,
    val onOpen: () -> Unit,
    val onLeave: () -> Unit
)

@Immutable
data class RunningTimer(
    val title: String,
    val seconds: Long,
    val paused: Boolean,
    val onPausedChange: (Boolean) -> Unit,
    val onOpen: () -> Unit,
    val onStop: () -> Unit
)

/** What is going on, one press away from every tab. A call comes before a timer. */
@Composable
internal fun RunningLine(call: RunningCall?, timer: RunningTimer?, modifier: Modifier = Modifier) {
    when {
        call != null -> CallLine(call, modifier)
        timer != null -> TimerLine(timer, modifier)
    }
}

@Composable
private fun CallLine(call: RunningCall, modifier: Modifier) {
    Line(
        title = call.title,
        seconds = call.seconds,
        icon = DesignR.drawable.design_ic_call_filled,
        colour = WorkplaceTheme.colours.mint,
        onOpen = call.onOpen,
        modifier = modifier
    ) {
        WorkplaceIconToggleButton(
            checked = call.microphoneOn,
            onCheckedChange = call.onMicrophoneChange,
            icon = DesignR.drawable.design_ic_mic_off_filled,
            checkedIcon = DesignR.drawable.design_ic_mic_filled,
            name = stringResource(R.string.shell_call_microphone)
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_logout,
            name = stringResource(R.string.shell_call_leave),
            onClick = call.onLeave
        )
    }
}

@Composable
private fun TimerLine(timer: RunningTimer, modifier: Modifier) {
    Line(
        title = timer.title,
        seconds = timer.seconds,
        icon = DesignR.drawable.design_ic_timer_filled,
        colour = WorkplaceTheme.colours.butter,
        onOpen = timer.onOpen,
        modifier = modifier
    ) {
        WorkplaceIconButton(
            icon = if (timer.paused) {
                DesignR.drawable.design_ic_play_arrow_filled
            } else {
                DesignR.drawable.design_ic_pause_filled
            },
            name = stringResource(if (timer.paused) R.string.shell_timer_go_on else R.string.shell_timer_pause),
            onClick = { timer.onPausedChange(!timer.paused) }
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_stop_filled,
            name = stringResource(R.string.shell_timer_stop),
            onClick = timer.onStop
        )
    }
}

@Composable
private fun Line(
    title: String,
    seconds: Long,
    @DrawableRes icon: Int,
    colour: Color,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    buttons: @Composable () -> Unit
) {
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Sizes.dockLine / 2),
        color = colour,
        contentColor = WorkplaceTheme.colours.onSoft
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = Sizes.dockLine)
                .padding(start = Spacing.page, end = Spacing.small, top = Spacing.tiny, bottom = Spacing.tiny),
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
            Column(Modifier.weight(1f).padding(horizontal = Spacing.small)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = elapsedText(seconds),
                    color = WorkplaceTheme.colours.onSoftQuiet,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            buttons()
        }
    }
}
