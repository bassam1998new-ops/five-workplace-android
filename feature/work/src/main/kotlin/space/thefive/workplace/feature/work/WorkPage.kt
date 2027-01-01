package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.StackAction
import space.thefive.workplace.core.design.WorkplaceActionStack
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceTabs
import space.thefive.workplace.core.design.weekdayText
import space.thefive.workplace.core.shell.AccountButton
import space.thefive.workplace.core.shell.MainAction
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageRefresh
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.SelectionBar
import space.thefive.workplace.core.shell.TabPage

enum class WorkSection(@param:StringRes internal val title: Int) {
    Tasks(R.string.work_tasks),
    Projects(R.string.work_projects),
    Calendar(R.string.work_calendar)
}

/** What lies over the page. */
internal enum class WorkOverlay { Choices, NewTask, NewProject, PickTimer }

/** Where the person is on the page; none of it leaves the phone. */
@Stable
internal class WorkPlace(section: WorkSection = WorkSection.Tasks, overlay: WorkOverlay? = null) {
    var section by mutableStateOf(section)
    var overlay by mutableStateOf(overlay)

    /** Whose tasks show: a person's id, or null for everyone's. */
    var whose by mutableStateOf<String?>(MINE)
    var day by mutableStateOf<LocalDate?>(null)
    var selected by mutableStateOf(emptySet<String>())

    fun toggle(id: String) {
        selected = if (id in selected) selected - id else selected + id
    }

    companion object {
        const val MINE = "mine"

        val Saver: Saver<WorkPlace, Any> = listSaver<WorkPlace, String?>(
            save = { listOf(it.section.name, it.whose, it.day?.toString()) },
            restore = { (section, whose, day) ->
                WorkPlace(WorkSection.valueOf(checkNotNull(section))).also {
                    it.whose = whose
                    it.day = day?.let(LocalDate::parse)
                }
            }
        )
    }
}

/**
 * Tasks, projects and the calendar.
 *
 * @param section the one it opens on.
 */
@Composable
fun WorkPage(
    state: PageState<WorkValues>,
    onAction: (WorkAction) -> Unit,
    modifier: Modifier = Modifier,
    section: WorkSection = WorkSection.Tasks
) {
    WorkPage(state, onAction, rememberSaveable(saver = WorkPlace.Saver) { WorkPlace(section) }, modifier)
}

@Composable
internal fun WorkPage(
    state: PageState<WorkValues>,
    onAction: (WorkAction) -> Unit,
    place: WorkPlace,
    modifier: Modifier = Modifier
) {
    val ready = state as? PageState.Ready
    val values = ready?.value
    // One that was finished or deleted elsewhere in the meantime is no longer selected.
    val selected = place.selected.intersect(values?.tasks.orEmpty().map { it.id }.toSet())
    val selecting = selected.isNotEmpty() && place.section == WorkSection.Tasks
    TabPage(
        title = stringResource(R.string.work_title),
        modifier = modifier,
        action = if (values == null || selecting) {
            null
        } else {
            MainAction(
                text = stringResource(R.string.work_new),
                icon = DesignR.drawable.design_ic_add,
                onClick = { place.overlay = WorkOverlay.Choices }
            )
        },
        dimmed = place.overlay == WorkOverlay.Choices,
        tools = { if (values != null) Tools(values, onAction) },
        below = {
            WorkplaceTabs(
                names = WorkSection.entries.map { stringResource(it.title) },
                open = place.section.ordinal,
                onOpen = {
                    place.section = WorkSection.entries[it]
                    place.selected = emptySet()
                }
            )
        },
        selection = if (values == null || !selecting) {
            null
        } else {
            { SelectionTools(selected, values.calendar.nextWeek, place, onAction) }
        },
        menu = { if (values != null) Choices(values, place, onAction) }
    ) { padding ->
        PageContent(state, padding) { work, inner ->
            val refresh = PageRefresh(ready?.refreshing == true) { onAction(WorkAction.Refresh) }
            key(place.section) {
                when (place.section) {
                    WorkSection.Tasks -> TasksSection(work, selected, place, onAction, inner, refresh)

                    WorkSection.Projects -> ProjectsSection(
                        projects = work.projects,
                        onOpen = { onAction(WorkAction.OpenProject(it)) },
                        onNew = { place.overlay = WorkOverlay.NewProject }.takeIf { work.mayLead },
                        padding = inner,
                        refresh = refresh
                    )

                    WorkSection.Calendar -> CalendarSection(work, place, onAction, inner, refresh)
                }
            }
        }
    }
    if (values != null) Sheets(values, place, onAction)
}

@Composable
private fun Tools(values: WorkValues, onAction: (WorkAction) -> Unit) {
    WorkplaceIconButton(
        icon = DesignR.drawable.design_ic_search,
        name = stringResource(R.string.work_search),
        onClick = { onAction(WorkAction.Search) }
    )
    AccountButton(values.me, values.presence, { onAction(WorkAction.OpenAccount) })
}

@Composable
private fun SelectionTools(
    selected: Set<String>,
    nextWeek: LocalDate,
    place: WorkPlace,
    onAction: (WorkAction) -> Unit
) {
    fun act(action: WorkAction) {
        place.selected = emptySet()
        onAction(action)
    }
    SelectionBar(selected.size, onClose = { place.selected = emptySet() }) {
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_task_alt,
            name = stringResource(R.string.work_done),
            onClick = { act(WorkAction.FinishTasks(selected)) }
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_event_upcoming,
            name = stringResource(R.string.work_move_to, weekdayText(nextWeek.dayOfWeek)),
            onClick = { act(WorkAction.MoveTasks(selected, nextWeek)) }
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_delete,
            name = stringResource(R.string.work_delete),
            onClick = { act(WorkAction.DeleteTasks(selected)) }
        )
    }
}

@Composable
private fun Choices(values: WorkValues, place: WorkPlace, onAction: (WorkAction) -> Unit) {
    val second = if (values.mayLead) {
        StackAction(stringResource(R.string.work_project), DesignR.drawable.design_ic_folder, SoftColour.Mint) {
            place.overlay = WorkOverlay.NewProject
        }
    } else {
        StackAction(
            stringResource(R.string.work_ask_for_work),
            DesignR.drawable.design_ic_pan_tool_alt,
            SoftColour.Mint
        ) { onAction(WorkAction.AskForWork) }
    }
    WorkplaceActionStack(
        open = place.overlay == WorkOverlay.Choices,
        onClose = { place.overlay = null },
        actions = listOf(
            StackAction(stringResource(R.string.work_task), DesignR.drawable.design_ic_add_task, SoftColour.Lilac) {
                place.overlay = WorkOverlay.NewTask
            },
            second,
            StackAction(stringResource(R.string.work_timer), DesignR.drawable.design_ic_timer, SoftColour.Peach) {
                place.overlay = WorkOverlay.PickTimer
            }
        )
    )
}

@Composable
private fun Sheets(values: WorkValues, place: WorkPlace, onAction: (WorkAction) -> Unit) {
    val close = { place.overlay = null }
    NewTaskSheet(
        open = place.overlay == WorkOverlay.NewTask,
        choices = NewTaskChoices(values.calendar, values.projects.map { it.mark }, values.people),
        onClose = close,
        onAdd = { onAction(WorkAction.AddTask(it)) }
    )
    NewProjectSheet(
        open = place.overlay == WorkOverlay.NewProject,
        people = values.people.filterNot { it.isMe },
        onClose = close,
        onCreate = { onAction(WorkAction.AddProject(it)) }
    )
    PickTimerSheet(
        open = place.overlay == WorkOverlay.PickTimer,
        tasks = values.tasks.filter { it.person.isMe && !it.done },
        onClose = close,
        onPick = { onAction(TaskAction.RunTimer(it, run = true)) }
    )
}
