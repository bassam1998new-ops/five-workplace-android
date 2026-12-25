package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.LongPress
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.SwipeAction
import space.thefive.workplace.core.design.WorkplaceCheck
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceSwipeRow
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTimerButton
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.shortenedText

/** Selecting several tasks at once; [selected] is null until one is held. */
@Immutable
internal data class TaskSelection(val selected: Boolean?, val onToggle: () -> Unit)

/** One task in a list: done with the check or a swipe, put off with the other swipe, timed with the button. */
@Composable
internal fun TaskRow(
    task: WorkTask,
    today: LocalDate,
    onAction: (TaskAction) -> Unit,
    modifier: Modifier = Modifier,
    selection: TaskSelection? = null
) {
    val selecting = selection?.selected != null
    val swipes = task.mayChange && !selecting
    WorkplaceSwipeRow(
        modifier = modifier,
        start = if (swipes) {
            SwipeAction(
                icon = if (task.done) DesignR.drawable.design_ic_undo else DesignR.drawable.design_ic_check,
                name = stringResource(if (task.done) R.string.work_open_again else R.string.work_done),
                colour = SoftColour.Mint,
                goesAway = false,
                onDone = { onAction(TaskAction.Finish(task.id, !task.done)) }
            )
        } else {
            null
        },
        end = if (swipes && !task.done) {
            SwipeAction(
                icon = DesignR.drawable.design_ic_event_upcoming,
                name = stringResource(R.string.work_move_later),
                colour = SoftColour.Butter,
                goesAway = false,
                onDone = { onAction(TaskAction.MoveLater(task.id)) }
            )
        } else {
            null
        }
    ) { rowModifier ->
        WorkplaceListItem(
            title = task.title,
            onClick = { if (selecting) selection.onToggle() else onAction(TaskAction.Open(task.id)) },
            modifier = rowModifier,
            leading = { Lead(task, onAction) },
            trailing = if (task.person.isMe && !task.done && !selecting) {
                {
                    WorkplaceTimerButton(
                        runs = task.timer == TaskTimer.Running,
                        task = task.title,
                        onRun = { onAction(TaskAction.RunTimer(task.id, it)) }
                    )
                }
            } else {
                null
            },
            selected = selection?.selected,
            longPress = if (selection != null && task.mayChange) {
                LongPress(stringResource(R.string.work_select), selection.onToggle)
            } else {
                null
            },
            done = task.done,
            secondContent = { About(task, today, selected = selection?.selected == true) },
            start = Spacing.small
        )
    }
}

@Composable
private fun Lead(task: WorkTask, onAction: (TaskAction) -> Unit) {
    if (task.person.isMe) {
        WorkplaceCheck(
            checked = task.done,
            onCheckedChange = { onAction(TaskAction.Finish(task.id, it)) },
            name = stringResource(R.string.work_task_done, task.title)
        )
    } else {
        Box(Modifier.size(Sizes.touch), Alignment.Center) {
            WorkplaceFace(task.person.face, size = Sizes.faceSmall)
        }
    }
}

/** Its project, and when it is due unless that is today. */
@Composable
private fun About(task: WorkTask, today: LocalDate, selected: Boolean) {
    val whole = LocalDensity.current.fontScale >= LARGE_TEXT
    val colours = WorkplaceTheme.colours
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProjectDot(task.project)
        Text(
            text = aboutText(task, today, late = if (selected) colours.onSoft else colours.urgentText),
            modifier = Modifier.weight(1f, fill = false).then(if (whole) Modifier else Modifier.shortenedText()),
            style = MaterialTheme.typography.bodySmall,
            maxLines = if (whole) Int.MAX_VALUE else 1,
            overflow = TextOverflow.Ellipsis
        )
        if (task.high) {
            Icon(
                painterResource(DesignR.drawable.design_ic_flag_filled),
                contentDescription = stringResource(R.string.work_high),
                modifier = Modifier.size(Sizes.iconTiny),
                tint = if (selected) colours.onSoft else colours.urgent
            )
        }
    }
}

@Composable
private fun aboutText(task: WorkTask, today: LocalDate, late: Color): AnnotatedString {
    val project = task.project?.name ?: stringResource(R.string.work_no_project)
    val separator = stringResource(DesignR.string.design_list_separator)
    val due = task.due
    val day = if (due == null || due == today) null else dayText(due, today)
    val daysLate = if (due == null || task.done) 0 else ChronoUnit.DAYS.between(due, today).toInt()
    val lateText = if (daysLate > 0) daysLateText(daysLate) else null
    val lateStyle = MaterialTheme.typography.bodySmallEmphasized.toSpanStyle().copy(color = late)
    return buildAnnotatedString {
        append(project)
        if (lateText != null) {
            append(separator)
            withStyle(lateStyle) { append(lateText) }
        } else if (day != null) {
            append(separator)
            append(day)
        }
    }
}

/** The colour of a project, small; the name stands beside it. */
@Composable
internal fun ProjectDot(project: ProjectMark?, modifier: Modifier = Modifier) {
    val colour = project?.colour ?: SoftColour.Cloud
    Box(modifier.size(Sizes.dot).background(colour.background, RoundedCornerShape(Spacing.hair)))
}

@Composable
private fun daysLateText(days: Int): String = pluralStringResource(R.plurals.work_days_late, days, numberText(days))
