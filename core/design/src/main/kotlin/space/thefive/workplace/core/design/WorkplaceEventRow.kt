package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalTime

/** What the person said to an invitation; [Open] while they have not. */
enum class InviteAnswer { Open, Going, Maybe, Declined }

/**
 * Something planned.
 *
 * @param start is null for something that lasts all day; [end] too.
 * @param answer is null when nobody invited the person.
 */
@Immutable
data class WorkplaceEvent(
    val id: String,
    val title: String,
    val colour: SoftColour,
    val start: LocalTime? = null,
    val end: LocalTime? = null,
    val place: String? = null,
    val people: List<Face> = emptyList(),
    val answer: InviteAnswer? = null,
    val past: Boolean = false
)

/** An event at its time of the day, with the answers to it while the person has not given one. */
@Composable
fun WorkplaceEventRow(
    event: WorkplaceEvent,
    onOpen: () -> Unit,
    onAnswer: (going: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val start = event.start
    WorkplaceTimelineRow(
        time = if (start == null) stringResource(R.string.design_all_day) else timeText(start),
        title = event.title,
        onClick = onOpen,
        modifier = modifier,
        detail = if (start == null || event.end == null) event.place else timeSpanText(start, event.end, event.place),
        colour = event.colour,
        past = event.past,
        trailing = {
            when (event.answer) {
                InviteAnswer.Going ->
                    WorkplacePill(stringResource(R.string.design_going), icon = R.drawable.design_ic_check)

                InviteAnswer.Maybe -> WorkplacePill(stringResource(R.string.design_maybe))

                InviteAnswer.Declined -> WorkplacePill(stringResource(R.string.design_declined))

                InviteAnswer.Open -> Unit

                null -> if (event.people.isNotEmpty()) WorkplaceFaceStack(event.people, size = Sizes.faceTiny)
            }
        },
        below = if (event.answer == InviteAnswer.Open && !event.past) {
            { Invitation(onAnswer) }
        } else {
            null
        }
    )
}

@Composable
private fun Invitation(onAnswer: (going: Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
        WorkplaceButton(
            text = stringResource(R.string.design_decline),
            onClick = { onAnswer(false) },
            modifier = Modifier.weight(1f),
            kind = WorkplaceButtonKind.Quiet,
            size = WorkplaceButtonSize.Small
        )
        WorkplaceButton(
            text = stringResource(R.string.design_accept),
            onClick = { onAnswer(true) },
            modifier = Modifier.weight(1f),
            size = WorkplaceButtonSize.Small
        )
    }
}
