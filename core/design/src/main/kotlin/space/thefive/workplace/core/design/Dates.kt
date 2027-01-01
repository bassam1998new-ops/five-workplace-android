package space.thefive.workplace.core.design

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

/** The language the app is shown in, which can differ from the phone's. */
@Composable
private fun locale(): Locale = LocalConfiguration.current.locales[0]

/** Words in the language of the app, digits as [numberText] writes them. */
@Composable
private fun formatter(pattern: String): DateTimeFormatter =
    DateTimeFormatter.ofPattern(pattern, locale()).withDecimalStyle(DecimalStyle.STANDARD)

/** 2:00, or 14:00 when the phone uses the 24-hour clock. */
@Composable
fun timeText(time: LocalTime): String =
    formatter(if (DateFormat.is24HourFormat(LocalContext.current)) "H:mm" else "h:mm").format(time)

/** 2:30 PM, or 14:30 when the phone uses the 24-hour clock. */
@Composable
fun wholeTimeText(time: LocalTime): String =
    formatter(if (DateFormat.is24HourFormat(LocalContext.current)) "H:mm" else "h:mm a").format(time)

/** Today, Tomorrow, Yesterday, or the weekday and the day: Wed 25. A day of another month also names its month. */
@Composable
fun dayText(day: LocalDate, today: LocalDate): String = when {
    day == today -> stringResource(R.string.design_today)
    day == today.minusDays(1) -> stringResource(R.string.design_yesterday)
    day == today.plusDays(1) -> stringResource(R.string.design_tomorrow)
    YearMonth.from(day) == YearMonth.from(today) -> formatter("EEE d").format(day)
    else -> dateText(day)
}

/** Dec 4, in the order the language uses. */
@Composable
fun dateText(day: LocalDate): String = formatter(DateFormat.getBestDateTimePattern(locale(), "MMMd")).format(day)

/** The whole date for TalkBack, where a lone number says too little. */
@Composable
fun wholeDateText(day: LocalDate): String =
    formatter(DateFormat.getBestDateTimePattern(locale(), "EEEEMMMMd")).format(day)

@Composable
fun monthText(month: YearMonth): String =
    formatter(DateFormat.getBestDateTimePattern(locale(), "MMMMyyyy")).format(month)

/** The one letter that stands for a weekday above a column of days. */
@Composable
fun weekdayLetter(day: DayOfWeek): String = day.getDisplayName(JavaTextStyle.NARROW_STANDALONE, locale())

@Composable
fun weekdayShort(day: DayOfWeek): String = day.getDisplayName(JavaTextStyle.SHORT, locale())

/** 30 min, 4h or 7h 30m. */
@Composable
fun durationText(minutes: Int): String {
    val hours = numberText(minutes / MINUTES_IN_HOUR)
    val rest = minutes % MINUTES_IN_HOUR
    return when {
        minutes < MINUTES_IN_HOUR -> stringResource(R.string.design_minutes, numberText(minutes))
        rest == 0 -> stringResource(R.string.design_hours, hours)
        else -> stringResource(R.string.design_hours_minutes, hours, numberText(rest))
    }
}

private const val MINUTES_IN_HOUR = 60

/** Monday, in the form that stands inside a sentence. */
@Composable
fun weekdayText(day: DayOfWeek): String = day.getDisplayName(JavaTextStyle.FULL, locale())

/** 2:00 to 2:30, and where when there is a [place]. */
@Composable
fun timeSpanText(start: LocalTime, end: LocalTime, place: String? = null): String = if (place == null) {
    stringResource(R.string.design_time_span, timeText(start), timeText(end))
} else {
    stringResource(R.string.design_time_span_in, timeText(start), timeText(end), place)
}

/** The hour alone: 2, or 14 when the phone uses the 24-hour clock. */
@Composable
internal fun hourText(time: LocalTime): String =
    formatter(if (DateFormat.is24HourFormat(LocalContext.current)) "H" else "h").format(time)

@Composable
internal fun minuteText(time: LocalTime): String = formatter("mm").format(time)

/** AM or PM. */
@Composable
internal fun halfOfDayText(afternoon: Boolean): String =
    formatter("a").format(if (afternoon) LocalTime.NOON else LocalTime.MIDNIGHT)

/** Thu, Nov 26, 2026, in the order the language uses. */
@Composable
internal fun fullDateText(day: LocalDate): String =
    formatter(DateFormat.getBestDateTimePattern(locale(), "EEEdMMMMyyyy")).format(day)
