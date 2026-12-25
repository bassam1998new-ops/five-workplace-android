package space.thefive.workplace.feature.work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceFacePick
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceTextField
import space.thefive.workplace.core.design.dayText

/** @param project the one the sheet was opened from. */
@Composable
internal fun NewTaskSheet(
    open: Boolean,
    choices: NewTaskChoices,
    onClose: () -> Unit,
    onAdd: (NewTask) -> Unit,
    project: String? = null
) {
    WorkplaceSheet(open = open, onClose = onClose, title = stringResource(R.string.work_new_task)) {
        val calendar = choices.calendar
        val me = choices.people.first { it.isMe }.id
        var title by rememberSaveable { mutableStateOf("") }
        var due by rememberSaveable { mutableStateOf(calendar.today) }
        var chosenProject by rememberSaveable { mutableStateOf(project ?: choices.projects.firstOrNull()?.id) }
        var person by rememberSaveable { mutableStateOf(me) }
        FirstField(title, { title = it }, stringResource(R.string.work_what_needs_doing), tall = true)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
            WorkplaceScrollRow(Modifier.padding(top = Spacing.small).selectableGroup()) {
                newTaskDays(calendar).forEach { day ->
                    WorkplaceChip(dayText(day, calendar.today), { due = day }, selected = day == due)
                }
            }
            if (choices.projects.isNotEmpty()) {
                WorkplaceScrollRow(Modifier.selectableGroup()) {
                    choices.projects.forEach {
                        WorkplaceChip(
                            text = it.name,
                            onClick = { chosenProject = it.id },
                            selected = it.id == chosenProject,
                            mark = ChipMark(it.icon)
                        )
                    }
                }
            }
            if (choices.people.size > 1) {
                WorkplaceScrollRow(Modifier.padding(top = Spacing.tiny)) {
                    choices.people.forEach {
                        WorkplaceFacePick(it.face, it.called, { person = it.id }, selected = it.id == person)
                    }
                }
            }
        }
        SheetButton(stringResource(R.string.work_add), enabled = title.isNotBlank()) {
            onAdd(NewTask(title.trim(), due, chosenProject, person))
            onClose()
        }
    }
}

/** Today and three days of next week; any other day is chosen on the task. */
private fun newTaskDays(calendar: WorkCalendar): List<LocalDate> =
    listOf(calendar.today) + listOf(0L, 2L, 4L).map(calendar.nextWeek::plusDays)

/** The field a sheet starts with: writing can begin at once. */
@Composable
internal fun FirstField(text: String, onTextChange: (String) -> Unit, name: String, tall: Boolean = false) {
    val focus = remember { FocusRequester() }
    WorkplaceTextField(
        text = text,
        onTextChange = onTextChange,
        name = name,
        modifier = Modifier.padding(horizontal = Spacing.page).focusRequester(focus),
        tall = tall
    )
    LaunchedEffect(focus) { focus.requestFocus() }
}

/** What a sheet is for, at its lower edge. */
@Composable
internal fun SheetButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    WorkplaceButton(
        text = text,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.page, end = Spacing.page, top = Spacing.large),
        size = WorkplaceButtonSize.Large,
        enabled = enabled
    )
}
