package space.thefive.workplace.feature.work.samples

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.InviteAnswer
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.timeText
import space.thefive.workplace.feature.work.AgentWork
import space.thefive.workplace.feature.work.EventPerson
import space.thefive.workplace.feature.work.EventRoom
import space.thefive.workplace.feature.work.EventValues
import space.thefive.workplace.feature.work.GetBackPlan
import space.thefive.workplace.feature.work.GetBackStep
import space.thefive.workplace.feature.work.Milestone
import space.thefive.workplace.feature.work.ProjectChat
import space.thefive.workplace.feature.work.ProjectValues
import space.thefive.workplace.feature.work.R
import space.thefive.workplace.feature.work.TaskNote
import space.thefive.workplace.feature.work.TaskSource
import space.thefive.workplace.feature.work.TaskStep
import space.thefive.workplace.feature.work.TaskTimer
import space.thefive.workplace.feature.work.TaskValues

/** One of the person's own tasks, with something in every part of the page. */
@Composable
internal fun taskSample(): TaskValues = TaskValues(
    task = flowersSample(),
    calendar = sampleCalendar,
    plannedMinutes = 30,
    source = TaskSource(stringResource(R.string.work_sample_source), opens = true),
    steps = listOf(
        TaskStep("colours", stringResource(R.string.work_sample_step_one), done = true),
        TaskStep("price", stringResource(R.string.work_sample_step_two)),
        TaskStep("order", stringResource(R.string.work_sample_step_three))
    ),
    people = workSample().people
)

@Composable
internal fun busyTaskSample(): TaskValues = taskSample().run {
    copy(
        task = task.copy(timer = TaskTimer.Running),
        seconds = 4_325,
        source = TaskSource(stringResource(R.string.work_sample_source), opens = false),
        waitsFor = stringResource(R.string.work_sample_waits),
        agentWork = AgentWork("search", agent(R.string.work_sample_scout, FaceShape.Clover, SoftColour.Sky)),
        notes = listOf(
            TaskNote("one", sam().face, stringResource(R.string.work_sample_note), timeText(LocalTime.of(9, 5)))
        )
    )
}

/** A task someone else does. */
@Composable
internal fun othersTaskSample(): TaskValues = TaskValues(platesSample(), sampleCalendar, people = workSample().people)

@Composable
internal fun projectSample(): ProjectValues = ProjectValues(
    project = diningRoomSample(),
    choices = choicesSample(),
    milestones = listOf(
        Milestone("plan", stringResource(R.string.work_sample_milestone_one), LocalDate.of(2026, 11, 3), done = true),
        Milestone("paint", stringResource(R.string.work_sample_milestone_two), LocalDate.of(2026, 11, 27)),
        Milestone("open", stringResource(R.string.work_sample_milestone_three), LocalDate.of(2026, 12, 9))
    ),
    tasks = workSample().tasks.map { it.copy(project = diningRoomSample().mark) },
    team = listOf(rana(), theo(), nour(), sam()),
    chat = ProjectChat("room-talk", stringResource(R.string.work_sample_chat)),
    plan = planSample()
)

/** A project that was only just made. */
@Composable
internal fun newProjectSample(): ProjectValues = projectSample().run {
    copy(
        project = project.copy(
            share = 0f,
            progress = stringResource(R.string.work_sample_progress_new),
            daysBehind = 0,
            due = null
        ),
        milestones = emptyList(),
        tasks = emptyList(),
        team = listOf(nour()),
        chat = null,
        plan = null
    )
}

@Composable
internal fun planSample(): GetBackPlan = GetBackPlan(
    agent = agent(R.string.work_sample_quill, FaceShape.Cookie9, SoftColour.Butter),
    steps = listOf(
        GetBackStep("later", stringResource(R.string.work_sample_plan_one), days = 9),
        GetBackStep("share", stringResource(R.string.work_sample_plan_two), days = 5),
        GetBackStep("ready", stringResource(R.string.work_sample_plan_three), days = 1)
    )
)

@Composable
internal fun eventSample(): EventValues = EventValues(
    title = stringResource(R.string.work_sample_event_two),
    day = sampleCalendar.today,
    today = sampleCalendar.today,
    start = LocalTime.of(14, 0),
    end = LocalTime.of(14, 30),
    answer = InviteAnswer.Open,
    room = EventRoom("garden", stringResource(R.string.work_sample_room), seats = 6, colour = SoftColour.Butter),
    people = listOf(
        EventPerson(sam(), invited = true),
        EventPerson(rana(), job = stringResource(R.string.work_sample_job_one)),
        EventPerson(nour()),
        EventPerson(theo(), job = stringResource(R.string.work_sample_job_two))
    )
)

/** Something for the whole day that nobody was invited to. */
@Composable
internal fun wholeDayEventSample(): EventValues = EventValues(
    title = stringResource(R.string.work_sample_event_all),
    day = sampleCalendar.today.plusDays(1),
    today = sampleCalendar.today,
    remind = false
)

@Composable
private fun agent(@StringRes name: Int, shape: FaceShape, colour: SoftColour) =
    Face(stringResource(name), FaceLook(shape, colour), icon = DesignR.drawable.design_ic_smart_toy_filled)
