package space.thefive.workplace.feature.work

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonKind
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceMenu
import space.thefive.workplace.core.design.WorkplaceMenuItem
import space.thefive.workplace.core.design.WorkplaceSplitButton

/** What to do with the whole task, at the lower edge of its page. */
@Composable
internal fun TaskButtons(
    values: TaskValues,
    onAction: (TaskPageAction) -> Unit,
    onGive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val task = values.task
    Box(modifier.navigationBarsPadding().padding(horizontal = Spacing.large, vertical = Spacing.medium)) {
        if (task.done) {
            WorkplaceButton(
                text = stringResource(R.string.work_open_again),
                onClick = { onAction(TaskPageAction.OpenAgain) },
                modifier = Modifier.fillMaxWidth(),
                kind = WorkplaceButtonKind.Quiet,
                size = WorkplaceButtonSize.Large
            )
        } else {
            var open by remember { mutableStateOf(false) }
            val mine = task.person.isMe
            WorkplaceSplitButton(
                text = if (mine) {
                    stringResource(R.string.work_done)
                } else {
                    stringResource(R.string.work_ask, task.person.shortName)
                },
                onClick = { onAction(if (mine) TaskPageAction.Finish else TaskPageAction.Ask) },
                moreName = stringResource(R.string.work_more_ways),
                onMore = { open = true },
                icon = if (mine) DesignR.drawable.design_ic_check else DesignR.drawable.design_ic_chat_bubble,
                menu = { OtherWays(open, { open = false }, onGive.takeIf { values.people.isNotEmpty() }, onAction) }
            )
        }
    }
}

/** @param onGive is null for someone who may not give the task away. */
@Composable
private fun OtherWays(open: Boolean, onClose: () -> Unit, onGive: (() -> Unit)?, onAction: (TaskPageAction) -> Unit) {
    val give = onGive?.let {
        WorkplaceMenuItem(stringResource(R.string.work_give), DesignR.drawable.design_ic_person, it)
    }
    val check = WorkplaceMenuItem(
        text = stringResource(R.string.work_ask_for_check),
        icon = DesignR.drawable.design_ic_visibility,
        onClick = { onAction(TaskPageAction.AskForCheck) }
    )
    val later = WorkplaceMenuItem(
        text = stringResource(R.string.work_move_a_day),
        icon = DesignR.drawable.design_ic_event_upcoming,
        onClick = { onAction(TaskPageAction.MoveLater) }
    )
    WorkplaceMenu(open, onClose, listOf(listOfNotNull(give, check, later)))
}

@Composable
internal fun More(task: WorkTask, onAction: (TaskPageAction) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val share = WorkplaceMenuItem(
        text = stringResource(R.string.work_share),
        icon = DesignR.drawable.design_ic_share,
        onClick = { onAction(TaskPageAction.Share) }
    )
    val copy = WorkplaceMenuItem(
        text = stringResource(R.string.work_copy_link),
        icon = DesignR.drawable.design_ic_content_copy,
        onClick = { onAction(TaskPageAction.CopyLink) }
    )
    val delete = WorkplaceMenuItem(
        text = stringResource(R.string.work_delete),
        icon = DesignR.drawable.design_ic_delete,
        onClick = { onAction(TaskPageAction.Delete) },
        dangerous = true
    )
    Box(modifier) {
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_more_vert,
            name = stringResource(R.string.work_more),
            onClick = { open = true }
        )
        WorkplaceMenu(
            open = open,
            onClose = { open = false },
            groups = listOfNotNull(listOf(share, copy), listOf(delete).takeIf { task.mayChange })
        )
    }
}
