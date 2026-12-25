package space.thefive.workplace.feature.now

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonKind
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceCheck
import space.thefive.workplace.core.design.WorkplaceFaceStack
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceIconButtonKind
import space.thefive.workplace.core.design.WorkplacePill
import space.thefive.workplace.core.design.WorkplaceTimelineRow
import space.thefive.workplace.core.design.timeSpanText
import space.thefive.workplace.core.design.timeText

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
            WorkplaceIconButton(
                icon = if (task.timerRuns) {
                    DesignR.drawable.design_ic_pause_filled
                } else {
                    DesignR.drawable.design_ic_play_arrow_filled
                },
                name = stringResource(
                    if (task.timerRuns) R.string.now_pause_timer else R.string.now_start_timer,
                    task.title
                ),
                onClick = { onAction(NowAction.RunTimer(task.id, run = !task.timerRuns)) },
                kind = WorkplaceIconButtonKind.Filled
            )
        }
    )
}

@Composable
internal fun EventOfToday(event: NowEvent, onAction: (NowAction) -> Unit, modifier: Modifier = Modifier) {
    val start = event.start
    WorkplaceTimelineRow(
        time = if (start == null) stringResource(R.string.now_all_day) else timeText(start),
        title = event.title,
        onClick = { onAction(NowAction.OpenEvent(event.id)) },
        modifier = modifier,
        detail = if (start == null || event.end == null) event.place else timeSpanText(start, event.end, event.place),
        colour = event.colour,
        past = event.past,
        trailing = {
            when (event.answer) {
                InviteAnswer.Going -> WorkplacePill(
                    stringResource(R.string.now_going),
                    icon = DesignR.drawable.design_ic_check
                )

                InviteAnswer.Declined -> WorkplacePill(stringResource(R.string.now_declined))

                InviteAnswer.Open -> Unit

                null -> if (event.people.isNotEmpty()) WorkplaceFaceStack(event.people, size = Sizes.faceTiny)
            }
        },
        below = if (event.answer == InviteAnswer.Open) {
            { Invitation { onAction(NowAction.AnswerInvite(event.id, going = it)) } }
        } else {
            null
        }
    )
}

@Composable
private fun Invitation(onAnswer: (going: Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
        WorkplaceButton(
            text = stringResource(R.string.now_decline),
            onClick = { onAnswer(false) },
            modifier = Modifier.weight(1f),
            kind = WorkplaceButtonKind.Quiet,
            size = WorkplaceButtonSize.Small
        )
        WorkplaceButton(
            text = stringResource(R.string.now_accept),
            onClick = { onAnswer(true) },
            modifier = Modifier.weight(1f),
            size = WorkplaceButtonSize.Small
        )
    }
}
