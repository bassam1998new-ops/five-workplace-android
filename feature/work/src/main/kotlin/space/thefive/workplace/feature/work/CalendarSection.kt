package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceCheck
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceEvent
import space.thefive.workplace.core.design.WorkplaceEventRow
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTimelineRow
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.timeText
import space.thefive.workplace.core.design.weekdayLetter
import space.thefive.workplace.core.design.wholeDateText
import space.thefive.workplace.core.design.wholeTimeText
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageRefresh

@Composable
internal fun CalendarSection(
    work: WorkValues,
    place: WorkPlace,
    onAction: (WorkAction) -> Unit,
    padding: PaddingValues,
    refresh: PageRefresh
) {
    val calendar = work.calendar
    val day = place.day ?: calendar.today
    val events = work.eventsOn(day)
    val tasks = work.tasksOn(day)
    PageList(padding = padding, spacing = Spacing.small, refresh = refresh) {
        item(key = "days") { Days(work, day, onChoose = { place.day = it }) }
        item(key = "title") { WorkplaceSectionTitle(dayText(day, calendar.today)) }
        if (events.isEmpty() && tasks.isEmpty()) {
            item(key = "none") { NothingPlanned(weekend = day.dayOfWeek in calendar.weekend) }
        }
        val next = if (day == calendar.today) events.firstOrNull { it.start?.isAfter(work.now) == true } else null
        events.forEach { event ->
            if (event == next) item(key = "now") { NowLine(work.now) }
            item(key = "event $day ${event.id}") {
                WorkplaceEventRow(
                    event = event,
                    onOpen = { onAction(WorkAction.OpenEvent(event.id)) },
                    onAnswer = { onAction(WorkAction.AnswerInvite(event.id, it)) }
                )
            }
        }
        items(tasks, key = { "task $day ${it.id}" }) { task ->
            WorkplaceTimelineRow(
                time = stringResource(R.string.work_task),
                title = task.title,
                onClick = { onAction(TaskAction.Open(task.id)) },
                modifier = Modifier.animateItem(),
                detail = task.project?.name,
                leading = {
                    WorkplaceCheck(
                        checked = false,
                        onCheckedChange = { onAction(TaskAction.Finish(task.id, done = true)) },
                        name = stringResource(R.string.work_task_done, task.title)
                    )
                }
            )
        }
    }
}

private fun WorkValues.eventsOn(day: LocalDate): List<WorkplaceEvent> = events
    .filter { it.day == day }
    .flatMap { it.events }
    .sortedBy { it.start ?: LocalTime.MIN }

private fun WorkValues.tasksOn(day: LocalDate): List<WorkTask> =
    tasks.filter { it.person.isMe && !it.done && it.due == day }

/** This week and the two after it. */
@Composable
private fun Days(work: WorkValues, chosen: LocalDate, onChoose: (LocalDate) -> Unit) {
    val first = work.calendar.nextWeek.minusWeeks(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(start = Spacing.large, end = Spacing.large, top = Spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny)
    ) {
        repeat(DAYS_SHOWN) { index ->
            val day = first.plusDays(index.toLong())
            Day(
                day = day,
                planned = work.eventsOn(day).size + work.tasksOn(day).size,
                isToday = day == work.calendar.today,
                chosen = day == chosen,
                onChoose = { onChoose(day) }
            )
        }
    }
}

@Composable
private fun Day(day: LocalDate, planned: Int, isToday: Boolean, chosen: Boolean, onChoose: () -> Unit) {
    val colours = WorkplaceTheme.colours
    val whole = wholeDateText(day)
    val plan = if (planned == 0) "" else pluralStringResource(R.plurals.work_planned, planned, numberText(planned))
    val content = if (chosen) colours.onAction else colours.text
    val quiet = if (chosen) colours.onAction else colours.textQuiet
    Column(
        modifier = Modifier
            .sizeIn(minWidth = Sizes.weekDayWidth, minHeight = Sizes.weekDayHeight)
            .clip(RoundedCornerShape(if (chosen) Corners.menu else Corners.group))
            .background(
                when {
                    chosen -> colours.action
                    isToday -> colours.field
                    else -> Color.Transparent
                }
            )
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onChoose)
            .semantics {
                contentDescription = whole
                stateDescription = plan
            }
            .padding(horizontal = Spacing.small, vertical = Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.hair, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = weekdayLetter(day.dayOfWeek),
            modifier = Modifier.clearAndSetSemantics {},
            color = quiet,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = numberText(day.dayOfMonth),
            modifier = Modifier.clearAndSetSemantics {},
            color = content,
            style = MaterialTheme.typography.titleLargeEmphasized
        )
        Row(Modifier.height(Sizes.weekDot), horizontalArrangement = Arrangement.spacedBy(Spacing.hair)) {
            repeat(minOf(planned, MOST_DOTS)) { Box(Modifier.size(Sizes.weekDot).background(quiet, CircleShape)) }
        }
    }
}

/** Where the day is now, between what is over and what is next. */
@Composable
private fun NowLine(now: LocalTime) {
    val spoken = stringResource(R.string.work_now_is, wholeTimeText(now))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.large)
            .clearAndSetSemantics { contentDescription = spoken },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = timeText(now),
            modifier = Modifier.widthIn(min = Sizes.timeColumn).padding(horizontal = Spacing.tiny),
            color = WorkplaceTheme.colours.urgentText,
            style = MaterialTheme.typography.labelMediumEmphasized
        )
        Box(Modifier.weight(1f).height(Sizes.nowLine).background(WorkplaceTheme.colours.urgent, CircleShape))
    }
}

@Composable
private fun NothingPlanned(weekend: Boolean) {
    WorkplaceEmpty(
        title = stringResource(if (weekend) R.string.work_weekend else R.string.work_nothing_planned),
        modifier = Modifier.fillMaxWidth(),
        scrolls = false,
        picture = { PagePicture(DesignR.drawable.design_ic_event, colour = SoftColour.Sky) }
    )
}

private const val DAYS_SHOWN = 21
private const val MOST_DOTS = 3
