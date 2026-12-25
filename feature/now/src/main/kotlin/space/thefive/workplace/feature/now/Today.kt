package space.thefive.workplace.feature.now

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.WorkplaceCheck
import space.thefive.workplace.core.design.WorkplaceEvent
import space.thefive.workplace.core.design.WorkplaceEventRow
import space.thefive.workplace.core.design.WorkplaceTimelineRow
import space.thefive.workplace.core.design.WorkplaceTimerButton

@Composable
internal fun TaskOfToday(task: NowTask, onAction: (NowAction) -> Unit, modifier: Modifier = Modifier) {
    WorkplaceTimelineRow(
        time = stringResource(DesignR.string.design_today),
        title = task.title,
        onClick = { onAction(NowAction.OpenTask(task.id)) },
        modifier = modifier,
        detail = task.project,
        leading = {
            WorkplaceCheck(
                checked = false,
                onCheckedChange = { onAction(NowAction.FinishTask(task.id)) },
                name = stringResource(R.string.now_done, task.title)
            )
        },
        trailing = {
            WorkplaceTimerButton(task.timerRuns, task.title, { onAction(NowAction.RunTimer(task.id, it)) })
        }
    )
}

@Composable
internal fun EventOfToday(event: WorkplaceEvent, onAction: (NowAction) -> Unit, modifier: Modifier = Modifier) {
    WorkplaceEventRow(
        event = event,
        onOpen = { onAction(NowAction.OpenEvent(event.id)) },
        onAnswer = { onAction(NowAction.AnswerInvite(event.id, it)) },
        modifier = modifier
    )
}
