package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

/** Starts or pauses the time of a task. [task] tells TalkBack which one. */
@Composable
fun WorkplaceTimerButton(
    runs: Boolean,
    task: String,
    onRun: (run: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    kind: WorkplaceIconButtonKind = WorkplaceIconButtonKind.Filled
) {
    WorkplaceIconButton(
        icon = if (runs) R.drawable.design_ic_pause_filled else R.drawable.design_ic_play_arrow_filled,
        name = stringResource(if (runs) R.string.design_timer_pause else R.string.design_timer_start, task),
        onClick = { onRun(!runs) },
        modifier = modifier,
        kind = kind
    )
}
