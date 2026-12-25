package space.thefive.workplace.feature.office

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import java.time.LocalTime
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceFacePick
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetButton
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.hourText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.timeText

/** @param room whose sheet is open; null closes it. */
@Composable
internal fun RoomSheet(
    room: OfficeRoom?,
    values: OfficeValues,
    onClose: () -> Unit,
    onPerson: (String) -> Unit,
    onAction: (OfficeAction) -> Unit
) {
    // What it showed stays in sight while it closes.
    var shown by remember { mutableStateOf(room) }
    if (room != null) shown = room
    val seen = shown ?: return
    val people = values.peopleIn(seen.id)
    fun act(action: OfficeAction) {
        onClose()
        onAction(action)
    }
    WorkplaceSheet(
        open = room != null,
        onClose = onClose,
        title = seen.name,
        subtitle = if (people.isEmpty()) {
            pluralStringResource(R.plurals.office_free_seats, seen.seats, numberText(seen.seats))
        } else {
            stringResource(R.string.office_of_seats_in, numberText(people.size), numberText(seen.seats))
        },
        leading = { WorkplaceTile(seen.icon, seen.colour, size = Sizes.buttonLarge) }
    ) {
        if (people.isNotEmpty()) {
            WorkplaceScrollRow(Modifier.padding(bottom = Spacing.medium)) {
                people.forEach { person ->
                    val isMe = person.id == values.me.id
                    WorkplaceFacePick(
                        face = person.face,
                        name = if (isMe) stringResource(R.string.office_you) else person.shortName,
                        onClick = { if (isMe) act(OfficeAction.OpenAccount) else onPerson(person.id) },
                        presence = person.presence
                    )
                }
            }
        }
        DayBar(seen.today, values.now, Modifier.padding(horizontal = Spacing.page))
        seen.today.filter { it.end > values.now }.forEach { event ->
            WorkplaceListItem(
                title = event.title,
                onClick = { act(OfficeAction.OpenEvent(event.id)) },
                secondLine = stringResource(R.string.office_until, timeText(event.end)),
                leading = {
                    Text(
                        text = timeText(event.start),
                        modifier = Modifier.widthIn(min = Sizes.timeColumn),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            )
        }
        val here = values.me.room == seen.id && seen.meeting == null
        WorkplaceSheetButton(
            text = stringResource(
                when {
                    here -> R.string.office_you_are_here
                    seen.meeting != null -> R.string.office_join
                    else -> R.string.office_walk_over
                }
            ),
            onClick = {
                act(if (seen.meeting != null) OfficeAction.JoinMeeting(seen.id) else OfficeAction.WalkToRoom(seen.id))
            },
            enabled = !here
        )
    }
}

/** The day of a room at a glance: hatched where it is taken, with a line where the day is now. */
@Composable
private fun DayBar(events: List<RoomEvent>, now: LocalTime, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val first = minOf(DAY_START, events.minOfOrNull { it.start.hour } ?: DAY_START)
    val last = maxOf(DAY_END, events.maxOfOrNull { hoursOf(it.end) } ?: DAY_END)
    val hours = (last - first).toFloat()
    fun share(time: LocalTime) = (time.toSecondOfDay() / SECONDS_IN_HOUR - first) / hours
    // The rows below say the same in words.
    Column(modifier.fillMaxWidth().clearAndSetSemantics {}) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(Sizes.chip)
                .clip(RoundedCornerShape(Corners.small))
                .background(colours.field)
        ) {
            val mirrored = layoutDirection == LayoutDirection.Rtl
            fun place(share: Float) = size.width * if (mirrored) 1 - share else share
            events.forEach { event ->
                val ends = listOf(place(share(event.start)), place(share(event.end))).sorted()
                hatch(ends.first(), ends.last(), colours.textQuiet)
            }
            if (share(now) in 0f..1f) {
                drawRect(
                    color = colours.urgent,
                    topLeft = Offset(place(share(now)) - Sizes.nowLine.toPx() / 2, 0f),
                    size = Size(Sizes.nowLine.toPx(), size.height)
                )
            }
        }
        Row(Modifier.padding(top = Spacing.tiny)) {
            for (hour in first until last step 2) {
                Text(
                    text = hourText(LocalTime.of(hour, 0)),
                    modifier = Modifier.weight(minOf(2, last - hour).toFloat()),
                    color = colours.textQuiet,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private fun hoursOf(end: LocalTime): Int = if (end.minute > 0) end.hour + 1 else end.hour

private fun DrawScope.hatch(left: Float, right: Float, colour: Color) = clipRect(left = left, right = right) {
    val step = Spacing.small.toPx()
    var x = left - size.height
    while (x < right) {
        drawLine(
            color = colour,
            start = Offset(x, size.height),
            end = Offset(x + size.height, 0f),
            strokeWidth = Sizes.line.toPx(),
            alpha = HATCH_ALPHA
        )
        x += step
    }
}

private const val DAY_START = 9
private const val DAY_END = 18
private const val SECONDS_IN_HOUR = 3600f
private const val HATCH_ALPHA = 0.6f
