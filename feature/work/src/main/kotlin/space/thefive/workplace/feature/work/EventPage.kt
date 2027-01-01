package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.InviteAnswer
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButtonGroup
import space.thefive.workplace.core.design.WorkplaceChoice
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceInfoRow
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceSwitch
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.timeText
import space.thefive.workplace.core.design.wholeTimeText
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.MainAction
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.PageTitle

/**
 * One event.
 *
 * @param start is null for something that lasts all day; [end] too.
 * @param answer is null when nobody invited the person.
 * @param live people are there now.
 */
@Immutable
data class EventValues(
    val title: String,
    val day: LocalDate,
    val today: LocalDate,
    val start: LocalTime? = null,
    val end: LocalTime? = null,
    val answer: InviteAnswer? = null,
    val room: EventRoom? = null,
    val people: List<EventPerson> = emptyList(),
    val remind: Boolean = true,
    val live: Boolean = false
)

@Immutable
data class EventRoom(val id: String, val name: String, val seats: Int, val colour: SoftColour)

/**
 * @param job what the person does in the company.
 * @param invited it was them who asked the others to come.
 */
@Immutable
data class EventPerson(val person: WorkPerson, val job: String? = null, val invited: Boolean = false)

/** What the person did on the page of an event. The page itself changes nothing. */
sealed interface EventAction {
    data object WalkOver : EventAction

    data class Answer(val answer: InviteAnswer) : EventAction

    data class OpenRoom(val id: String) : EventAction

    data class OpenPerson(val id: String) : EventAction

    data class Remind(val on: Boolean) : EventAction
}

@Composable
fun EventPage(
    state: PageState<EventValues>,
    onBack: () -> Unit,
    onAction: (EventAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val values = (state as? PageState.Ready)?.value
    InnerPage(
        title = values?.title ?: stringResource(R.string.work_event),
        onBack = onBack,
        modifier = modifier,
        action = if (values?.live == true) {
            MainAction(
                text = stringResource(R.string.work_walk_over),
                icon = DesignR.drawable.design_ic_directions_walk,
                onClick = { onAction(EventAction.WalkOver) }
            )
        } else {
            null
        }
    ) { padding ->
        PageContent(state, padding, gone = stringResource(R.string.work_event_gone)) { event, inner ->
            PageList(inner) { eventContent(event, onAction) }
        }
    }
}

private fun LazyListScope.eventContent(event: EventValues, onAction: (EventAction) -> Unit) {
    item(key = "title") { PageTitle(event.title) }
    item(key = "when") {
        Text(
            text = whenText(event),
            modifier = Modifier.padding(horizontal = Spacing.page),
            color = WorkplaceTheme.colours.textQuiet,
            style = MaterialTheme.typography.bodyMedium
        )
    }
    if (event.answer != null) {
        item(key = "answer") { Answers(event.answer) { onAction(EventAction.Answer(it)) } }
    }
    if (event.room != null) {
        item(key = "room") {
            WorkplaceListItem(
                title = event.room.name,
                onClick = { onAction(EventAction.OpenRoom(event.room.id)) },
                secondLine =
                    pluralStringResource(R.plurals.work_seats, event.room.seats, numberText(event.room.seats)),
                leading = { WorkplaceTile(DesignR.drawable.design_ic_groups_filled, event.room.colour) },
                trailing = { RowIcon(DesignR.drawable.design_ic_chevron_right) }
            )
        }
    }
    if (event.people.isNotEmpty()) {
        item(key = "people") { WorkplaceSectionTitle(stringResource(R.string.work_people)) }
        items(event.people, key = { "person ${it.person.id}" }) { person ->
            PersonRow(person, event.answer) { onAction(EventAction.OpenPerson(person.person.id)) }
        }
    }
    item(key = "before") { WorkplaceSectionTitle(stringResource(R.string.work_before_you_go)) }
    item(key = "remind") { Reminder(event.remind) { onAction(EventAction.Remind(it)) } }
}

@Composable
private fun whenText(event: EventValues): String {
    val day = dayText(event.day, event.today)
    val start = event.start
    val end = event.end
    val separator = stringResource(DesignR.string.design_list_separator)
    return when {
        start == null -> day
        end == null -> day + separator + wholeTimeText(start)
        else -> day + separator + stringResource(DesignR.string.design_time_span, timeText(start), wholeTimeText(end))
    }
}

@Composable
private fun Answers(answer: InviteAnswer, onAnswer: (InviteAnswer) -> Unit) {
    val answers = listOf(InviteAnswer.Going, InviteAnswer.Maybe, InviteAnswer.Declined)
    WorkplaceButtonGroup(
        choices = listOf(
            WorkplaceChoice(stringResource(DesignR.string.design_going), DesignR.drawable.design_ic_check),
            WorkplaceChoice(stringResource(DesignR.string.design_maybe), DesignR.drawable.design_ic_question_mark),
            WorkplaceChoice(stringResource(R.string.work_not_going_short), DesignR.drawable.design_ic_close)
        ),
        chosen = answers.indexOf(answer),
        onChoose = { onAnswer(answers[it]) },
        modifier = Modifier.padding(horizontal = Spacing.page, vertical = Spacing.medium)
    )
}

@Composable
private fun PersonRow(person: EventPerson, mine: InviteAnswer?, onOpen: () -> Unit) {
    val who = person.person
    val face = @Composable { WorkplaceFace(who.face, size = Sizes.choice) }
    if (who.isMe) {
        WorkplaceInfoRow(
            title = who.called,
            modifier = Modifier.heightIn(min = Sizes.row),
            secondLine = mine?.let { answerText(it) },
            leading = face
        )
    } else {
        val note = if (person.invited) stringResource(R.string.work_invited_you) else person.job
        WorkplaceListItem(who.face.name, onOpen, secondLine = note, leading = face)
    }
}

@Composable
private fun answerText(answer: InviteAnswer): String = stringResource(
    when (answer) {
        InviteAnswer.Open -> R.string.work_no_answer
        InviteAnswer.Going -> DesignR.string.design_going
        InviteAnswer.Maybe -> DesignR.string.design_maybe
        InviteAnswer.Declined -> R.string.work_not_going
    }
)

@Composable
private fun Reminder(on: Boolean, onChange: (Boolean) -> Unit) {
    val title = stringResource(R.string.work_remind_me)
    WorkplaceInfoRow(
        title = title,
        modifier = Modifier.heightIn(min = Sizes.row),
        secondLine = stringResource(R.string.work_ten_minutes),
        leading = {
            WorkplaceTile(DesignR.drawable.design_ic_notifications_filled, SoftColour.Cloud, shape = FaceShape.Circle)
        },
        trailing = { WorkplaceSwitch(on, onChange, title) }
    )
}
