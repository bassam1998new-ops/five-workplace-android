package space.thefive.workplace.feature.work

import androidx.compose.runtime.getValue
import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Test
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.SoftColour

class TaskGroupTest {
    private val wednesday = LocalDate.of(2026, 11, 18)
    private val calendar = WorkCalendar(
        today = wednesday,
        nextWeek = LocalDate.of(2026, 11, 23),
        weekStart = DayOfWeek.MONDAY,
        weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
    )

    @Test
    fun `every day falls into the group a person would look in`() {
        val days = mapOf(
            wednesday.minusDays(1) to TaskGroup.Late,
            wednesday to TaskGroup.Today,
            wednesday.plusDays(1) to TaskGroup.ThisWeek,
            LocalDate.of(2026, 11, 22) to TaskGroup.ThisWeek,
            LocalDate.of(2026, 11, 23) to TaskGroup.NextWeek,
            LocalDate.of(2026, 11, 29) to TaskGroup.NextWeek,
            LocalDate.of(2026, 11, 30) to TaskGroup.Later,
            null to TaskGroup.Later
        )

        days.forEach { (day, group) ->
            assertThat(groupTasks(listOf(task(day)), calendar).keys).containsExactly(group)
        }
    }

    @Test
    fun `a finished task is done, however late it was`() {
        assertThat(groupTasks(listOf(task(wednesday.minusDays(9), done = true)), calendar).keys)
            .containsExactly(TaskGroup.Done)
    }

    @Test
    fun `groups come in order, their tasks by day and the ones without a day last`() {
        val open = task(null)
        val far = task(wednesday.plusMonths(1))
        val farther = task(wednesday.plusMonths(2))
        val late = task(wednesday.minusDays(1))

        val groups = groupTasks(listOf(open, farther, far, late), calendar)

        assertThat(groups.keys).containsExactly(TaskGroup.Late, TaskGroup.Later).inOrder()
        assertThat(groups[TaskGroup.Later]).containsExactly(far, farther, open).inOrder()
    }

    @Test
    fun `the plan takes off the days of chosen steps, never below none and never twice`() {
        val steps = listOf(
            GetBackStep("a", "", days = 5),
            GetBackStep("b", "", days = 9),
            GetBackStep("c", "", days = 3, done = true)
        )

        assertThat(daysLeft(9, steps, emptyList())).isEqualTo(9)
        assertThat(daysLeft(9, steps, listOf("a", "c"))).isEqualTo(4)
        assertThat(daysLeft(9, steps, listOf("a", "b"))).isEqualTo(0)
    }

    private fun task(due: LocalDate?, done: Boolean = false) = WorkTask(
        id = "$due $done",
        title = "",
        person = WorkPerson("me", "", Face("", FaceLook(FaceShape.Sunny, SoftColour.Butter)), isMe = true),
        due = due,
        done = done
    )
}
