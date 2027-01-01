package space.thefive.workplace.core.design

import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import java.time.LocalTime

/** What the time in a [WorkplaceTimeWindow] means, such as how long it lasts. A [wrong] time cannot be set. */
@Immutable
data class TimeNote(val text: String, val wrong: Boolean = false)

/**
 * Pick a time with arrows, a quarter of an hour at once, and AM or PM when the phone uses them. It goes around at
 * midnight. Nothing is chosen until the person presses Set.
 */
@Composable
fun WorkplaceTimeWindow(
    title: String,
    time: LocalTime,
    onSet: (LocalTime) -> Unit,
    onClose: () -> Unit,
    note: @Composable (LocalTime) -> TimeNote? = { null }
) {
    var picked by rememberSaveable { mutableStateOf(time) }
    val said = note(picked)
    WorkplaceWindow(
        title = title,
        other = WindowAction(stringResource(R.string.design_cancel), onClick = onClose),
        main = WindowAction(stringResource(R.string.design_set), enabled = said?.wrong != true) { onSet(picked) },
        onClose = onClose
    ) {
        Column(Modifier.padding(top = Spacing.tiny), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            HourAndMinutes(picked, onPick = { picked = it })
            Quarters(picked, onPick = { picked = it })
            if (!DateFormat.is24HourFormat(LocalContext.current)) HalfOfDay(picked, onPick = { picked = it })
            if (said != null) Note(said)
        }
    }
}

@Composable
private fun HourAndMinutes(time: LocalTime, onPick: (LocalTime) -> Unit) {
    val colours = WorkplaceTheme.colours
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.narrow)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
            Arrow(R.drawable.design_ic_expand_less, R.string.design_hour_later) { onPick(time.plusHours(1)) }
            Number(hourText(time), colours.lilac, colours.onSoft)
            Arrow(R.drawable.design_ic_expand_more, R.string.design_hour_earlier) { onPick(time.minusHours(1)) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
            Arrow(R.drawable.design_ic_expand_less, R.string.design_minutes_later) { onPick(time.plusMinutes(STEP)) }
            Number(minuteText(time), colours.fieldStrong, colours.text)
            Arrow(R.drawable.design_ic_expand_more, R.string.design_minutes_earlier) { onPick(time.minusMinutes(STEP)) }
        }
    }
}

@Composable
private fun Arrow(@DrawableRes icon: Int, name: Int, onClick: () -> Unit) {
    val colours = WorkplaceTheme.colours
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = Sizes.choice)
            .clip(RoundedCornerShape(Corners.switchedOn))
            .background(colours.field)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), stringResource(name), Modifier.size(Sizes.icon), tint = colours.text)
    }
}

@Composable
private fun Number(text: String, container: Color, content: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.fieldTall)
            .background(container, RoundedCornerShape(Corners.group))
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = content, style = TimeStyle)
    }
}

@Composable
private fun Quarters(time: LocalTime, onPick: (LocalTime) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.CenterHorizontally)
    ) {
        for (minutes in 0 until MINUTES_IN_HOUR step QUARTER) {
            val quarter = time.withMinute(minutes)
            WorkplaceChip(
                text = ":" + minuteText(quarter),
                onClick = { onPick(quarter) },
                selected = time.minute == minutes,
                mark = ChipMark()
            )
        }
    }
}

@Composable
private fun HalfOfDay(time: LocalTime, onPick: (LocalTime) -> Unit) {
    val morning = time.hour < HOURS_IN_HALF
    WorkplaceButtonGroup(
        choices = listOf(
            WorkplaceChoice(halfOfDayText(afternoon = false)),
            WorkplaceChoice(halfOfDayText(afternoon = true))
        ),
        chosen = if (morning) 0 else 1,
        onChoose = { half -> if ((half == 0) != morning) onPick(time.plusHours(HOURS_IN_HALF.toLong())) },
        low = true
    )
}

@Composable
private fun Note(note: TimeNote) {
    val colours = WorkplaceTheme.colours
    val type = MaterialTheme.typography
    Text(
        text = note.text,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = if (note.wrong) colours.urgentText else colours.textQuiet,
        style = if (note.wrong) type.labelLarge else type.titleSmall
    )
}

private const val STEP = 5L
private const val QUARTER = 15
private const val MINUTES_IN_HOUR = 60
private const val HOURS_IN_HALF = 12
