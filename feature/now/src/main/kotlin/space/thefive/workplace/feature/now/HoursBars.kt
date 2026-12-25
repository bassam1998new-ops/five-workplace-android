package space.thefive.workplace.feature.now

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.durationText
import space.thefive.workplace.core.design.weekdayLetter
import space.thefive.workplace.core.design.weekdayShort
import space.thefive.workplace.core.design.weekdayText

/** The hours of a week inside a decision card, with their sum. */
@Composable
internal fun HoursOfCard(days: List<DayHours>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = Spacing.small).spokenHours(days),
        verticalAlignment = Alignment.Bottom
    ) {
        Row(Modifier.weight(1f), Arrangement.spacedBy(Spacing.small), Alignment.Bottom) {
            days.forEach { day ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
                ) {
                    Bar(day, days, Sizes.chart, Modifier.width(Sizes.bar))
                    Text(weekdayLetter(day.day), style = MaterialTheme.typography.labelMediumEmphasized)
                }
            }
        }
        Text(durationText(days.sumOf { it.minutes }), style = MaterialTheme.typography.displayMediumEmphasized)
    }
}

/** The hours of a week over the whole width, with the hours of each day. */
@Composable
internal fun HoursOfWeek(days: List<DayHours>, modifier: Modifier = Modifier) {
    val large = LocalDensity.current.fontScale >= LARGE_TEXT
    Surface(
        modifier = modifier.fillMaxWidth().spokenHours(days),
        shape = RoundedCornerShape(Corners.group),
        color = SoftColour.Lilac.background,
        contentColor = SoftColour.Lilac.content
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.page),
            Arrangement.spacedBy(Spacing.small)
        ) {
            days.forEach { day ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
                ) {
                    Bar(day, days, Sizes.chartTall, Modifier.fillMaxWidth().padding(horizontal = Spacing.small))
                    Text(
                        text = hoursText(day),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMediumEmphasized
                    )
                    Text(
                        text = if (large) weekdayLetter(day.day) else weekdayShort(day.day),
                        color = WorkplaceTheme.colours.onSoftQuiet,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun Bar(day: DayHours, week: List<DayHours>, tallest: Dp, modifier: Modifier = Modifier) {
    val share = day.minutes.toFloat() / week.maxOf { it.minutes }.coerceAtLeast(1)
    val start = if (WorkplaceTheme.calmMotion) 1f else 0f
    val grown = remember { Animatable(start) }
    val motion = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(Unit) { grown.animateTo(1f, motion) }
    Box(modifier.height(tallest), Alignment.BottomCenter) {
        Box(
            Modifier
                .fillMaxWidth()
                .height((tallest * share * grown.value).coerceAtLeast(Spacing.tiny))
                .background(SoftColour.Lilac.content, RoundedCornerShape(Corners.small))
        )
    }
}

@Composable
private fun hoursText(day: DayHours): String =
    if (day.minutes == 0) stringResource(R.string.now_day_off) else durationText(day.minutes)

/** TalkBack hears the days as one sentence instead of ten loose words. */
@Composable
private fun Modifier.spokenHours(days: List<DayHours>): Modifier {
    val spoken = days.map { stringResource(R.string.now_day_hours, weekdayText(it.day), hoursText(it)) }
    return this.clearAndSetSemantics { contentDescription = spoken.joinToString() }
}
