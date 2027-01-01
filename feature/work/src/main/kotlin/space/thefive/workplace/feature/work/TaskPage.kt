package space.thefive.workplace.feature.work

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FieldLook
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceCheck
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceInfoRow
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceTextField
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.PageTitle

/**
 * One task.
 *
 * @param plannedMinutes how long it should take; null when nobody said.
 * @param seconds how long the person worked on it, the running timer included.
 * @param waitsFor what must happen first, in words.
 * @param people who could do it; empty for someone who may not give it away.
 */
@Immutable
data class TaskValues(
    val task: WorkTask,
    val calendar: WorkCalendar,
    val plannedMinutes: Int? = null,
    val seconds: Long = 0,
    val source: TaskSource? = null,
    val waitsFor: String? = null,
    val agentWork: AgentWork? = null,
    val steps: List<TaskStep> = emptyList(),
    val notes: List<TaskNote> = emptyList(),
    val people: List<WorkPerson> = emptyList()
)

/** Where the task came from. [opens] is false when the person cannot go there. */
@Immutable
data class TaskSource(val text: String, val opens: Boolean)

@Immutable
data class AgentWork(val id: String, val agent: Face)

@Immutable
data class TaskStep(val id: String, val title: String, val done: Boolean = false)

@Immutable
data class TaskNote(val id: String, val person: Face, val text: String, val time: String)

/** What the person did on the page of a task. The page itself changes nothing. */
sealed interface TaskPageAction {
    data object Finish : TaskPageAction

    data object OpenAgain : TaskPageAction

    /** Asks the one who does it how it goes. */
    data object Ask : TaskPageAction

    data object AskForCheck : TaskPageAction

    data object MoveLater : TaskPageAction

    data object Share : TaskPageAction

    data object CopyLink : TaskPageAction

    data object Delete : TaskPageAction

    data object OpenSource : TaskPageAction

    data object StopTimer : TaskPageAction

    data class RunTimer(val run: Boolean) : TaskPageAction

    data class SetDue(val day: LocalDate) : TaskPageAction

    data class SetHigh(val high: Boolean) : TaskPageAction

    data class GiveTo(val person: String) : TaskPageAction

    data class OpenProject(val id: String) : TaskPageAction

    data class OpenAgentWork(val id: String) : TaskPageAction

    data class CheckStep(val id: String, val done: Boolean) : TaskPageAction

    data class AddStep(val title: String) : TaskPageAction
}

internal enum class TaskOverlay { Due, Who }

@Composable
fun TaskPage(
    state: PageState<TaskValues>,
    onBack: () -> Unit,
    onAction: (TaskPageAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var overlay by rememberSaveable { mutableStateOf<TaskOverlay?>(null) }
    TaskPage(state, onBack, onAction, overlay, { overlay = it }, modifier)
}

@Composable
internal fun TaskPage(
    state: PageState<TaskValues>,
    onBack: () -> Unit,
    onAction: (TaskPageAction) -> Unit,
    overlay: TaskOverlay?,
    onOverlay: (TaskOverlay?) -> Unit,
    modifier: Modifier = Modifier
) {
    val values = (state as? PageState.Ready)?.value
    InnerPage(
        title = values?.task?.title ?: stringResource(R.string.work_task),
        onBack = onBack,
        modifier = modifier,
        tools = { if (values != null) More(values.task, onAction) },
        bottom = {
            if (values != null && values.task.mayChange) {
                TaskButtons(values, onAction, onGive = { onOverlay(TaskOverlay.Who) })
            }
        }
    ) { padding ->
        PageContent(state, padding, gone = stringResource(R.string.work_task_gone)) { task, inner ->
            PageList(inner) { taskContent(task, onAction, onOverlay) }
        }
    }
    if (values != null) {
        val close = { onOverlay(null) }
        if (overlay == TaskOverlay.Due) {
            DueDialog(values.calendar, values.task.due, close) { onAction(TaskPageAction.SetDue(it)) }
        }
        WhoSheet(
            open = overlay == TaskOverlay.Who,
            people = values.people,
            chosen = values.task.person.id,
            onClose = close,
            onPick = { onAction(TaskPageAction.GiveTo(it)) }
        )
    }
}

private fun LazyListScope.taskContent(
    values: TaskValues,
    onAction: (TaskPageAction) -> Unit,
    onOverlay: (TaskOverlay) -> Unit
) {
    val task = values.task
    item(key = "title") { PageTitle(task.title) }
    item(key = "about") { TaskChips(values, onAction, onOverlay) }
    if (task.person.isMe && !task.done) item(key = "timer") { TimerCard(values, onAction) }
    if (values.source != null) {
        item(key = "source") { SourceRow(values.source, onOpen = { onAction(TaskPageAction.OpenSource) }) }
    }
    if (values.waitsFor != null) {
        item(key = "waits") {
            WorkplaceInfoRow(values.waitsFor, leading = { RowIcon(DesignR.drawable.design_ic_hourglass_top) })
        }
    }
    if (values.agentWork != null) {
        item(key = "agent") {
            WorkplaceListItem(
                title = stringResource(R.string.work_agent_on_it, values.agentWork.agent.name),
                onClick = { onAction(TaskPageAction.OpenAgentWork(values.agentWork.id)) },
                leading = { WorkplaceFace(values.agentWork.agent, size = Sizes.choice) },
                trailing = { RowIcon(DesignR.drawable.design_ic_chevron_right) }
            )
        }
    }
    steps(values, onAction)
    if (values.notes.isNotEmpty()) {
        item(key = "notes") { WorkplaceSectionTitle(stringResource(R.string.work_notes)) }
        items(values.notes, key = { "note ${it.id}" }) { note ->
            WorkplaceInfoRow(
                title = note.text,
                secondLine = note.time,
                leading = { WorkplaceFace(note.person, size = Sizes.faceSmall) }
            )
        }
    }
}

private fun LazyListScope.steps(values: TaskValues, onAction: (TaskPageAction) -> Unit) {
    val mayChange = values.task.mayChange
    if (values.steps.isEmpty() && !mayChange) return
    item(key = "steps") {
        WorkplaceSectionTitle(
            text = stringResource(R.string.work_steps),
            count = if (values.steps.isEmpty()) {
                null
            } else {
                stringResource(
                    R.string.work_some_of,
                    numberText(values.steps.count { it.done }),
                    numberText(values.steps.size)
                )
            }
        )
    }
    items(values.steps, key = { "step ${it.id}" }) { step ->
        WorkplaceInfoRow(
            title = step.title,
            modifier = Modifier.animateItem(),
            start = Spacing.small,
            done = step.done,
            leading = {
                WorkplaceCheck(
                    checked = step.done,
                    onCheckedChange = { onAction(TaskPageAction.CheckStep(step.id, it)) },
                    name = stringResource(R.string.work_task_done, step.title),
                    enabled = mayChange
                )
            }
        )
    }
    if (mayChange) item(key = "add step") { AddStep { onAction(TaskPageAction.AddStep(it)) } }
}

@Composable
private fun TaskChips(
    values: TaskValues,
    onAction: (TaskPageAction) -> Unit,
    onOverlay: (TaskOverlay) -> Unit,
    modifier: Modifier = Modifier
) {
    val task = values.task
    val due = task.due
    val project = task.project
    WorkplaceScrollRow(modifier) {
        WorkplaceChip(
            text = if (due == null) stringResource(R.string.work_due) else dayText(due, values.calendar.today),
            onClick = { onOverlay(TaskOverlay.Due) }.takeIf { task.mayChange },
            mark = ChipMark(DesignR.drawable.design_ic_event)
        )
        if (project != null) {
            WorkplaceChip(
                text = project.name,
                onClick = { onAction(TaskPageAction.OpenProject(project.id)) },
                mark = ChipMark(project.icon),
                colour = project.colour
            )
        }
        WorkplaceChip(
            text = task.person.called,
            onClick = { onOverlay(TaskOverlay.Who) }.takeIf { values.people.isNotEmpty() },
            mark = ChipMark(face = task.person.face)
        )
        if (task.mayChange || task.high) {
            WorkplaceChip(
                text = stringResource(R.string.work_high),
                onClick = { onAction(TaskPageAction.SetHigh(!task.high)) }.takeIf { task.mayChange },
                selected = task.high,
                mark = ChipMark(DesignR.drawable.design_ic_flag_filled)
            )
        }
    }
}

@Composable
private fun SourceRow(source: TaskSource, onOpen: () -> Unit) {
    val icon = @Composable { RowIcon(DesignR.drawable.design_ic_chat_bubble) }
    if (source.opens) {
        WorkplaceListItem(
            title = source.text,
            onClick = onOpen,
            leading = icon,
            trailing = { RowIcon(DesignR.drawable.design_ic_chevron_right) }
        )
    } else {
        WorkplaceInfoRow(source.text, leading = icon)
    }
}

/** An icon in a row that already says what it is about. */
@Composable
internal fun RowIcon(@DrawableRes icon: Int, modifier: Modifier = Modifier) {
    Icon(painterResource(icon), contentDescription = null, modifier = modifier.size(Sizes.icon))
}

@Composable
private fun AddStep(onAdd: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.small, end = Spacing.page),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(Sizes.touch), Alignment.Center) { RowIcon(DesignR.drawable.design_ic_add) }
        WorkplaceTextField(
            text = text,
            onTextChange = { text = it },
            name = stringResource(R.string.work_add_a_step),
            look = FieldLook.Plain,
            onDone = {
                if (text.isNotBlank()) {
                    onAdd(text.trim())
                    text = ""
                }
            }
        )
    }
}
