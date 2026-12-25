package space.thefive.workplace.feature.work

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageRefresh

@Composable
internal fun TasksSection(
    work: WorkValues,
    selected: Set<String>,
    place: WorkPlace,
    onAction: (WorkAction) -> Unit,
    padding: PaddingValues,
    refresh: PageRefresh
) {
    val whose = place.whose
    val shown = work.tasks.filter {
        when (whose) {
            WorkPlace.MINE -> it.person.isMe
            null -> true
            else -> it.person.id == whose
        }
    }
    val groups = groupTasks(shown, work.calendar)
    PageList(padding = padding, refresh = refresh) {
        item(key = "whose") { Whose(work, whose, { place.whose = it }) }
        if (shown.all { it.done }) {
            item(key = "none") {
                NoTasks(
                    never = work.tasks.isEmpty(),
                    onAdd = { place.overlay = WorkOverlay.NewTask },
                    modifier = Modifier.animateItem()
                )
            }
        }
        groups.forEach { (group, tasks) ->
            item(key = group.name) {
                WorkplaceSectionTitle(
                    text = stringResource(group.title),
                    modifier = Modifier.animateItem(),
                    count = numberText(tasks.size)
                )
            }
            items(tasks, key = { "task ${it.id}" }) { task ->
                TaskRow(
                    task = task,
                    today = work.calendar.today,
                    onAction = onAction,
                    modifier = Modifier.animateItem(),
                    selection = TaskSelection(
                        selected = if (selected.isEmpty()) null else task.id in selected,
                        onToggle = { if (task.mayChange) place.toggle(task.id) }
                    )
                )
            }
        }
    }
}

/** Whose tasks show. Only someone who leads gets each person apart. */
@Composable
private fun Whose(work: WorkValues, whose: String?, onChoose: (String?) -> Unit) {
    WorkplaceScrollRow(Modifier.padding(top = Spacing.small)) {
        WorkplaceChip(
            text = stringResource(R.string.work_mine),
            onClick = { onChoose(WorkPlace.MINE) },
            selected = whose == WorkPlace.MINE,
            mark = ChipMark(DesignR.drawable.design_ic_person)
        )
        val others = work.people.filterNot { it.isMe }
        if (others.isNotEmpty()) {
            WorkplaceChip(
                text = stringResource(R.string.work_everyone),
                onClick = { onChoose(null) },
                selected = whose == null,
                mark = ChipMark(DesignR.drawable.design_ic_group)
            )
        }
        if (work.mayLead) {
            others.forEach { person ->
                WorkplaceChip(
                    text = person.shortName,
                    onClick = { onChoose(person.id) },
                    selected = whose == person.id,
                    mark = ChipMark(face = person.face)
                )
            }
        }
    }
}

@Composable
private fun NoTasks(never: Boolean, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    WorkplaceEmpty(
        title = stringResource(if (never) R.string.work_no_tasks else R.string.work_all_done),
        modifier = modifier.fillMaxWidth(),
        scrolls = false,
        picture = { PagePicture(DesignR.drawable.design_ic_check, colour = SoftColour.Mint) },
        action = if (never) {
            { WorkplaceButton(stringResource(R.string.work_add_a_task), onAdd) }
        } else {
            null
        }
    )
}
