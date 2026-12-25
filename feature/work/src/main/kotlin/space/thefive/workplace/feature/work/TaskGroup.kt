package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import java.time.LocalDate
import space.thefive.workplace.core.design.R as DesignR

/** The parts of a list of tasks, in the order they need the person. */
internal enum class TaskGroup(@param:StringRes val title: Int) {
    Late(R.string.work_late),
    Today(DesignR.string.design_today),
    ThisWeek(R.string.work_this_week),
    NextWeek(R.string.work_next_week),
    Later(R.string.work_later),
    Done(R.string.work_done)
}

/** Every group with something in it, and in it the tasks by day. A task without a day comes last. */
internal fun groupTasks(tasks: List<WorkTask>, calendar: WorkCalendar): Map<TaskGroup, List<WorkTask>> = tasks
    .sortedBy { it.due ?: LocalDate.MAX }
    .groupBy { groupOf(it, calendar) }
    .toSortedMap()

private fun groupOf(task: WorkTask, calendar: WorkCalendar): TaskGroup {
    val due = task.due
    return when {
        task.done -> TaskGroup.Done
        due == null -> TaskGroup.Later
        due < calendar.today -> TaskGroup.Late
        due == calendar.today -> TaskGroup.Today
        due < calendar.nextWeek -> TaskGroup.ThisWeek
        due < calendar.nextWeek.plusWeeks(1) -> TaskGroup.NextWeek
        else -> TaskGroup.Later
    }
}
