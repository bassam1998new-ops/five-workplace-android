package space.thefive.workplace.feature.work

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceEvent

/**
 * What Work shows.
 *
 * @param tasks everything the person may see, of others too.
 * @param events of the days the calendar shows.
 */
@Immutable
data class WorkValues(
    val me: Face,
    val presence: Presence,
    val calendar: WorkCalendar,
    val now: LocalTime,
    val mayLead: Boolean,
    val people: List<WorkPerson>,
    val tasks: List<WorkTask> = emptyList(),
    val projects: List<WorkProject> = emptyList(),
    val events: List<WorkDay> = emptyList()
)

/**
 * How the company's weeks run.
 *
 * @param nextWeek the first working day of next week.
 * @param weekStart the first column of a month.
 */
@Immutable
data class WorkCalendar(
    val today: LocalDate,
    val nextWeek: LocalDate,
    val weekStart: DayOfWeek,
    val weekend: Set<DayOfWeek>
)

@Immutable
data class WorkDay(val day: LocalDate, val events: List<WorkplaceEvent>)

/** @param openTasks how many the person has to do. */
@Immutable
data class WorkPerson(
    val id: String,
    val shortName: String,
    val face: Face,
    val presence: Presence? = null,
    val openTasks: Int = 0,
    val isMe: Boolean = false
)

/** How a project shows on the things that belong to it. */
@Immutable
data class ProjectMark(
    val id: String,
    val name: String,
    val colour: SoftColour,
    @param:DrawableRes val icon: Int = DesignR.drawable.design_ic_folder
)

/** @param mayChange the person may finish, move or give it away. */
@Immutable
data class WorkTask(
    val id: String,
    val title: String,
    val person: WorkPerson,
    val project: ProjectMark? = null,
    val due: LocalDate? = null,
    val high: Boolean = false,
    val done: Boolean = false,
    val timer: TaskTimer = TaskTimer.Off,
    val mayChange: Boolean = true
)

enum class TaskTimer { Off, Running, Paused }

/**
 * @param share of the project that is done, from 0 to 1.
 * @param progress the same in the project's own words, such as "7 of 12 pages".
 */
@Immutable
data class WorkProject(
    val mark: ProjectMark,
    val share: Float,
    val progress: String,
    val due: LocalDate? = null,
    val daysBehind: Int = 0,
    val isPrivate: Boolean = false
)

/** What a new task can be about and who can do it. */
@Immutable
data class NewTaskChoices(val calendar: WorkCalendar, val projects: List<ProjectMark>, val people: List<WorkPerson>)

@Immutable
data class NewTask(val title: String, val due: LocalDate, val project: String?, val person: String)

@Immutable
data class NewProject(val name: String, val colour: SoftColour, val people: Set<String>)

/** What the person did on Work. The page itself changes nothing. */
sealed interface WorkAction {
    data object Refresh : WorkAction

    data object Search : WorkAction

    data object OpenAccount : WorkAction

    data class FinishTasks(val ids: Set<String>) : WorkAction

    data class MoveTasks(val ids: Set<String>, val to: LocalDate) : WorkAction

    data class DeleteTasks(val ids: Set<String>) : WorkAction

    data class AddTask(val task: NewTask) : WorkAction

    data class AddProject(val project: NewProject) : WorkAction

    /** Someone who does not hand out work asks for some. */
    data object AskForWork : WorkAction

    data class OpenProject(val id: String) : WorkAction

    data class OpenEvent(val id: String) : WorkAction

    data class AnswerInvite(val event: String, val going: Boolean) : WorkAction
}

/** What a person can do to a task in any list of them. */
sealed interface TaskAction :
    WorkAction,
    ProjectAction {
    data class Open(val id: String) : TaskAction

    data class Finish(val id: String, val done: Boolean) : TaskAction

    /** To the next working day. */
    data class MoveLater(val id: String) : TaskAction

    data class RunTimer(val id: String, val run: Boolean) : TaskAction
}

/** The person themselves are "You". */
internal val WorkPerson.called: String
    @Composable get() = if (isMe) stringResource(R.string.work_you) else shortName
