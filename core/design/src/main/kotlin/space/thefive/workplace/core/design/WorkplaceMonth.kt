package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** One month of days to pick one from. Days before [from] are off. */
@Composable
fun WorkplaceMonth(
    today: LocalDate,
    weekStart: DayOfWeek,
    onChoose: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    chosen: LocalDate? = null,
    from: LocalDate = today
) {
    var shown by rememberSaveable { mutableStateOf(YearMonth.from(chosen ?: today)) }
    Column(modifier) {
        MonthName(shown, earliest = YearMonth.from(from), onShow = { shown = it })
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            repeat(DAYS_IN_WEEK) { day ->
                Text(
                    text = weekdayLetter(weekStart.plus(day.toLong())),
                    modifier = Modifier.weight(1f).padding(bottom = Spacing.tiny),
                    color = WorkplaceTheme.colours.textQuiet,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmallEmphasized
                )
            }
        }
        weeksOf(shown, weekStart).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f).height(Sizes.touch), Alignment.Center) {
                        if (day != null) {
                            Day(day, isToday = day == today, chosen = day == chosen, day >= from) { onChoose(day) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthName(month: YearMonth, earliest: YearMonth, onShow: (YearMonth) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = monthText(month),
            modifier = Modifier.weight(1f).padding(horizontal = Spacing.medium).semantics { heading() },
            style = MaterialTheme.typography.titleSmallEmphasized
        )
        MonthArrow(R.drawable.design_ic_chevron_left, R.string.design_month_before, enabled = month > earliest) {
            onShow(month.minusMonths(1))
        }
        MonthArrow(R.drawable.design_ic_chevron_right, R.string.design_month_after) { onShow(month.plusMonths(1)) }
    }
}

@Composable
private fun MonthArrow(@DrawableRes icon: Int, name: Int, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(Sizes.touch)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else DAY_OFF_ALPHA),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), stringResource(name), Modifier.size(Sizes.icon))
    }
}

@Composable
private fun Day(day: LocalDate, isToday: Boolean, chosen: Boolean, enabled: Boolean, onChoose: () -> Unit) {
    val colours = WorkplaceTheme.colours
    val whole = wholeDateText(day)
    val shape = if (chosen) RoundedCornerShape(Corners.pressed) else CircleShape
    Box(
        modifier = Modifier
            .size(Sizes.touch)
            .padding(Spacing.tiny / 2)
            .alpha(if (enabled) 1f else DAY_OFF_ALPHA)
            .clip(shape)
            .background(if (chosen) colours.action else Color.Transparent)
            .then(
                if (isToday && !chosen) Modifier.border(BorderStroke(Sizes.stroke, colours.text), shape) else Modifier
            )
            .selectable(selected = chosen, enabled = enabled, role = Role.Button, onClick = onChoose)
            .semantics { contentDescription = whole },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = numberText(day.dayOfMonth),
            modifier = Modifier.clearAndSetSemantics {},
            color = if (chosen) colours.onAction else colours.text,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

/** The days of the month in rows of seven; null where a row has a day of another month. */
internal fun weeksOf(month: YearMonth, weekStart: DayOfWeek): List<List<LocalDate?>> {
    val before = (month.atDay(1).dayOfWeek.value - weekStart.value).mod(DAYS_IN_WEEK)
    val days = List<LocalDate?>(before) { null } + (1..month.lengthOfMonth()).map(month::atDay)
    return days.chunked(DAYS_IN_WEEK) { week -> List(DAYS_IN_WEEK) { week.getOrNull(it) } }
}

private const val DAYS_IN_WEEK = 7
private const val DAY_OFF_ALPHA = 0.3f
