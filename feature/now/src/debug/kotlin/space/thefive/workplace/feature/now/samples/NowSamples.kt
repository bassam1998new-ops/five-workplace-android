package space.thefive.workplace.feature.now.samples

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
import space.thefive.workplace.feature.now.DayHours
import space.thefive.workplace.feature.now.Decision
import space.thefive.workplace.feature.now.FirstDay
import space.thefive.workplace.feature.now.FirstStep
import space.thefive.workplace.feature.now.HoursValues
import space.thefive.workplace.feature.now.LiveMeeting
import space.thefive.workplace.feature.now.NowTask
import space.thefive.workplace.feature.now.NowValues
import space.thefive.workplace.feature.now.ProjectHours
import space.thefive.workplace.feature.now.R

/** Now with the usual amount in it. */
@Composable
internal fun nowSample(): NowValues = NowValues(
    me = person(R.string.now_sample_me, FaceShape.Sunny, SoftColour.Butter),
    presence = Presence.Free,
    live = LiveMeeting("live", stringResource(R.string.now_sample_live), listOf(sam(), lee()), minutes = 16),
    decisions = listOf(readySample(), questionSample(), lateSample(), hoursSample()),
    tasks = listOf(taskSample()),
    events = listOf(
        WorkplaceEvent(
            id = "layout",
            title = stringResource(R.string.now_sample_event_two),
            colour = SoftColour.Lilac,
            start = LocalTime.of(14, 0),
            end = LocalTime.of(14, 30),
            place = stringResource(R.string.now_sample_room),
            answer = InviteAnswer.Open
        ),
        WorkplaceEvent(
            id = "supplier",
            title = stringResource(R.string.now_sample_event_three),
            colour = SoftColour.Mint,
            start = LocalTime.of(16, 0),
            end = LocalTime.of(16, 45),
            place = stringResource(R.string.now_sample_room),
            people = listOf(sam(), lee())
        )
    )
)

/** Now on a day with everything at once. */
@Composable
internal fun busyNowSample(): NowValues {
    val usual = nowSample()
    val round = WorkplaceEvent(
        id = "round",
        title = stringResource(R.string.now_sample_event_one),
        colour = SoftColour.Sky,
        start = LocalTime.of(9, 10),
        end = LocalTime.of(9, 40),
        people = listOf(sam(), lee(), rana(), sam()),
        past = true
    )
    return usual.copy(
        decisions = listOf(stuckSample()) + usual.decisions + List(7) { lateSample().copy(id = "late $it") },
        tasks = listOf(
            taskSample().copy(timerRuns = true),
            NowTask(
                "guests",
                stringResource(R.string.now_sample_task_two),
                stringResource(R.string.now_sample_project_two)
            )
        ),
        events = listOf(
            WorkplaceEvent("holiday", stringResource(R.string.now_sample_event_all), SoftColour.Butter),
            round,
            usual.events[0].copy(id = "going", answer = InviteAnswer.Going),
            usual.events[1].copy(id = "declined", answer = InviteAnswer.Declined)
        )
    )
}

/** Nothing waits, but something comes next. */
@Composable
internal fun clearNowSample(): NowValues = nowSample().run {
    copy(live = null, decisions = emptyList(), tasks = emptyList(), events = events.takeLast(1))
}

@Composable
internal fun firstDaySample(vararg done: FirstStep): NowValues = NowValues(
    me = person(R.string.now_sample_me, FaceShape.Sunny, SoftColour.Butter),
    presence = Presence.Free,
    firstDay = FirstDay(
        stringResource(R.string.now_sample_me),
        stringResource(R.string.now_sample_company),
        done.toSet()
    )
)

@Composable
internal fun nowWith(decision: Decision): NowValues = nowSample().copy(live = null, decisions = listOf(decision))

@Composable
internal fun readySample(): Decision = Decision.Ready(
    id = "menu",
    title = stringResource(R.string.now_sample_menu),
    agent = agent(R.string.now_sample_quill, FaceShape.Cookie9, SoftColour.Butter),
    version = 3,
    preview = listOf(stringResource(R.string.now_sample_menu_en)),
    size = stringResource(R.string.now_sample_size)
)

@Composable
internal fun questionSample(): Decision = Decision.Question(
    id = "oven",
    question = stringResource(R.string.now_sample_question),
    task = stringResource(R.string.now_sample_question_task),
    agent = agent(R.string.now_sample_scout, FaceShape.Clover, SoftColour.Sky),
    answers = listOf(
        stringResource(R.string.now_sample_answer_one),
        stringResource(R.string.now_sample_answer_two),
        stringResource(R.string.now_sample_answer_three)
    )
)

@Composable
internal fun stuckSample(): Decision = Decision.Question(
    id = "photos",
    question = stringResource(R.string.now_sample_stuck),
    task = stringResource(R.string.now_sample_stuck_task),
    agent = agent(R.string.now_sample_scout, FaceShape.Clover, SoftColour.Sky),
    answers = listOf(stringResource(R.string.now_sample_stuck_one), stringResource(R.string.now_sample_stuck_two)),
    stuck = true
)

@Composable
internal fun lateSample(): Decision.Late = Decision.Late(
    id = "plates",
    title = stringResource(R.string.now_sample_late),
    project = stringResource(R.string.now_sample_project),
    person = rana(),
    days = 2,
    nextDay = DayOfWeek.MONDAY
)

internal fun hoursSample(): Decision = Decision.Hours("hours", weekSample, sendBefore = DayOfWeek.WEDNESDAY)

private val weekSample = listOf(
    DayHours(DayOfWeek.MONDAY, minutes = 420),
    DayHours(DayOfWeek.TUESDAY, minutes = 450),
    DayHours(DayOfWeek.WEDNESDAY, minutes = 480),
    DayHours(DayOfWeek.THURSDAY, minutes = 0),
    DayHours(DayOfWeek.FRIDAY, minutes = 390)
)

@Composable
internal fun hoursPageSample(sent: Boolean = false): HoursValues = HoursValues(
    monday = LocalDate.of(2026, 11, 9),
    days = weekSample,
    projects = listOf(
        ProjectHours("room", stringResource(R.string.now_sample_project), SoftColour.Lilac, minutes = 1290),
        ProjectHours("opening", stringResource(R.string.now_sample_project_two), SoftColour.Mint, minutes = 450)
    ),
    to = stringResource(R.string.now_sample_rana),
    sent = sent
)

@Composable
private fun taskSample() = NowTask(
    "flowers",
    stringResource(R.string.now_sample_task_one),
    stringResource(R.string.now_sample_project_two)
)

@Composable
private fun sam() = person(R.string.now_sample_sam, FaceShape.Square, SoftColour.Lilac)

@Composable
private fun lee() = person(R.string.now_sample_lee, FaceShape.Cookie7, SoftColour.Sky)

@Composable
private fun rana() = person(R.string.now_sample_rana, FaceShape.Gem, SoftColour.Peach)

@Composable
private fun person(@StringRes name: Int, shape: FaceShape, colour: SoftColour) =
    Face(stringResource(name), FaceLook(shape, colour))

@Composable
private fun agent(@StringRes name: Int, shape: FaceShape, colour: SoftColour) =
    Face(stringResource(name), FaceLook(shape, colour), icon = DesignR.drawable.design_ic_smart_toy_filled)
