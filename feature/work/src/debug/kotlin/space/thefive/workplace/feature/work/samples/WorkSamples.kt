package space.thefive.workplace.feature.work.samples

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.InviteAnswer
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceEvent
import space.thefive.workplace.feature.work.NewTaskChoices
import space.thefive.workplace.feature.work.ProjectMark
import space.thefive.workplace.feature.work.R
import space.thefive.workplace.feature.work.TaskTimer
import space.thefive.workplace.feature.work.WorkCalendar
import space.thefive.workplace.feature.work.WorkDay
import space.thefive.workplace.feature.work.WorkPerson
import space.thefive.workplace.feature.work.WorkProject
import space.thefive.workplace.feature.work.WorkTask
import space.thefive.workplace.feature.work.WorkValues

internal val sampleCalendar = WorkCalendar(
    today = LocalDate.of(2026, 11, 18),
    nextWeek = LocalDate.of(2026, 11, 23),
    weekStart = DayOfWeek.MONDAY,
    weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
)

/** Work of someone who leads, with the usual amount in it. */
@Composable
internal fun workSample(): WorkValues = WorkValues(
    me = nour().face,
    presence = Presence.Free,
    calendar = sampleCalendar,
    now = LocalTime.of(11, 16),
    mayLead = true,
    people = listOf(nour(), sam(), lee(), rana(), theo()),
    tasks = listOf(flowersSample(), guestsSample(), signSample(), platesSample(), lampsSample(), menuCardsSample()),
    projects = listOf(diningRoomSample(), openingSample(), handbookSample(), terraceSample()),
    events = listOf(WorkDay(sampleCalendar.today, eventsSample()))
)

@Composable
internal fun busyWorkSample(): WorkValues {
    val usual = workSample()
    val late = usual.tasks[1].copy(id = "late", due = sampleCalendar.today.minusDays(2), high = true)
    val running = usual.tasks[0].copy(timer = TaskTimer.Running)
    val soon = usual.tasks[2].copy(id = "soon", due = sampleCalendar.today.plusDays(1))
    val done = usual.tasks[1].copy(id = "done", done = true)
    val more = List(12) { usual.tasks[1].copy(id = "more $it", due = sampleCalendar.nextWeek.plusDays(it.toLong())) }
    val holiday = WorkplaceEvent("holiday", stringResource(R.string.work_sample_event_all), SoftColour.Butter)
    return usual.copy(
        tasks = listOf(late, running, soon, done) + usual.tasks.drop(1) + more,
        events = listOf(WorkDay(sampleCalendar.today, listOf(holiday) + eventsSample()))
    )
}

/** Someone new: nobody else is there yet and nothing was planned. */
@Composable
internal fun emptyWorkSample(): WorkValues =
    workSample().copy(people = listOf(nour()), tasks = emptyList(), projects = emptyList(), events = emptyList())

/** Someone who does not hand out work and may not start projects. */
@Composable
internal fun memberWorkSample(): WorkValues = workSample().run {
    copy(mayLead = false, tasks = tasks.map { it.copy(mayChange = it.person.isMe) })
}

@Composable
internal fun choicesSample(): NewTaskChoices =
    workSample().run { NewTaskChoices(calendar, projects.map { it.mark }, people) }

@Composable
private fun eventsSample(): List<WorkplaceEvent> = listOf(
    WorkplaceEvent(
        id = "round",
        title = stringResource(R.string.work_sample_event_one),
        colour = SoftColour.Sky,
        start = LocalTime.of(9, 10),
        end = LocalTime.of(9, 40),
        people = listOf(sam().face, lee().face),
        past = true
    ),
    WorkplaceEvent(
        id = "layout",
        title = stringResource(R.string.work_sample_event_two),
        colour = SoftColour.Lilac,
        start = LocalTime.of(14, 0),
        end = LocalTime.of(14, 30),
        place = stringResource(R.string.work_sample_room),
        answer = InviteAnswer.Open
    ),
    WorkplaceEvent(
        id = "supplier",
        title = stringResource(R.string.work_sample_event_three),
        colour = SoftColour.Mint,
        start = LocalTime.of(16, 0),
        end = LocalTime.of(16, 45),
        people = listOf(rana().face, theo().face)
    )
)

@Composable
internal fun flowersSample() = WorkTask(
    id = "flowers",
    title = stringResource(R.string.work_sample_flowers),
    person = nour(),
    project = openingSample().mark,
    due = sampleCalendar.today,
    high = true
)

@Composable
private fun guestsSample() = WorkTask(
    id = "guests",
    title = stringResource(R.string.work_sample_guests),
    person = nour(),
    project = openingSample().mark,
    due = sampleCalendar.nextWeek
)

@Composable
private fun signSample() = WorkTask(
    id = "sign",
    title = stringResource(R.string.work_sample_sign),
    person = nour(),
    due = sampleCalendar.nextWeek.plusDays(2)
)

@Composable
internal fun platesSample() = WorkTask(
    id = "plates",
    title = stringResource(R.string.work_sample_plates),
    person = rana(),
    project = diningRoomSample().mark,
    due = sampleCalendar.today.minusDays(2)
)

@Composable
private fun lampsSample() = WorkTask(
    id = "lamps",
    title = stringResource(R.string.work_sample_lamps),
    person = theo(),
    project = diningRoomSample().mark,
    due = sampleCalendar.nextWeek.plusDays(1),
    high = true
)

@Composable
private fun menuCardsSample() = WorkTask(
    id = "cards",
    title = stringResource(R.string.work_sample_cards),
    person = sam(),
    project = diningRoomSample().mark
)

@Composable
internal fun diningRoomSample() = WorkProject(
    mark = ProjectMark("room", stringResource(R.string.work_sample_project_one), SoftColour.Lilac),
    share = 5f / 14,
    progress = stringResource(R.string.work_sample_progress_one),
    due = LocalDate.of(2026, 12, 9),
    daysBehind = 9
)

@Composable
private fun openingSample() = WorkProject(
    mark = ProjectMark(
        "opening",
        stringResource(R.string.work_sample_project_two),
        SoftColour.Mint,
        DesignR.drawable.design_ic_event
    ),
    share = 36f / 60,
    progress = stringResource(R.string.work_sample_progress_two),
    due = LocalDate.of(2026, 12, 12),
    daysBehind = 2
)

@Composable
private fun handbookSample() = WorkProject(
    mark = ProjectMark(
        "handbook",
        stringResource(R.string.work_sample_project_three),
        SoftColour.Butter,
        DesignR.drawable.design_ic_badge
    ),
    share = 0f,
    progress = stringResource(R.string.work_sample_progress_three),
    due = LocalDate.of(2027, 1, 20),
    isPrivate = true
)

@Composable
private fun terraceSample() = WorkProject(
    mark = ProjectMark(
        "terrace",
        stringResource(R.string.work_sample_project_four),
        SoftColour.Sky,
        DesignR.drawable.design_ic_map
    ),
    share = 8f / 10,
    progress = stringResource(R.string.work_sample_progress_four)
)

@Composable
internal fun nour() = person("nour", R.string.work_sample_nour, FaceLook(FaceShape.Sunny, SoftColour.Butter), 3)
    .copy(isMe = true)

@Composable
internal fun sam() = person("sam", R.string.work_sample_sam, FaceLook(FaceShape.Square, SoftColour.Lilac), 1)

@Composable
internal fun lee() = person("lee", R.string.work_sample_lee, FaceLook(FaceShape.Cookie7, SoftColour.Sky), 0)

@Composable
internal fun rana() = person("rana", R.string.work_sample_rana, FaceLook(FaceShape.Gem, SoftColour.Peach), 1)

@Composable
internal fun theo() = person("theo", R.string.work_sample_theo, FaceLook(FaceShape.Clover, SoftColour.Lime), 1)
    .copy(presence = Presence.Focusing)

@Composable
private fun person(id: String, @StringRes name: Int, look: FaceLook, openTasks: Int) = WorkPerson(
    id = id,
    shortName = stringResource(name),
    face = Face(stringResource(name), look),
    presence = Presence.Free,
    openTasks = openTasks
)
