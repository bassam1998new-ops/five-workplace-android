package space.thefive.workplace.feature.now

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import java.time.LocalDate
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.dateText
import space.thefive.workplace.core.design.durationText
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.PageTitle

/**
 * The person's hours of last week.
 *
 * @param to who the hours go to.
 */
@Immutable
data class HoursValues(
    val monday: LocalDate,
    val days: List<DayHours>,
    val projects: List<ProjectHours>,
    val to: String,
    val sent: Boolean = false,
    val sending: Boolean = false
)

@Immutable
data class ProjectHours(
    val id: String,
    val name: String,
    val colour: SoftColour,
    val minutes: Int,
    @param:DrawableRes val icon: Int = DesignR.drawable.design_ic_folder
)

@Composable
fun HoursPage(state: PageState<HoursValues>, onBack: () -> Unit, onSend: () -> Unit, modifier: Modifier = Modifier) {
    val values = (state as? PageState.Ready)?.value
    InnerPage(
        title = stringResource(R.string.now_last_week),
        onBack = onBack,
        modifier = modifier,
        bottom = { if (values != null) SendHours(values, onSend) }
    ) { padding ->
        PageContent(state, padding) { hours, inner ->
            PageList(inner) {
                item(key = "title") {
                    PageTitle(
                        stringResource(R.string.now_hours_last_week, durationText(hours.days.sumOf { it.minutes }))
                    )
                }
                item(key = "dates") { Dates(hours) }
                item(key = "chart") {
                    HoursOfWeek(hours.days, Modifier.padding(horizontal = Spacing.page, vertical = Spacing.medium))
                }
                items(hours.projects, key = { it.id }) { HoursOfProject(it) }
            }
        }
    }
}

@Composable
private fun Dates(hours: HoursValues) {
    val last = hours.days.maxOf { it.day }
    Text(
        text = stringResource(
            DesignR.string.design_time_span,
            dateText(hours.monday),
            dateText(hours.monday.plusDays((last.value - 1).toLong()))
        ),
        modifier = Modifier.padding(horizontal = Spacing.page),
        color = WorkplaceTheme.colours.textQuiet,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun HoursOfProject(project: ProjectHours) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.row)
            .padding(horizontal = Spacing.page, vertical = Spacing.small)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WorkplaceTile(project.icon, project.colour, shape = FaceShape.Square)
        Text(text = project.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        Text(text = durationText(project.minutes), style = MaterialTheme.typography.titleSmallEmphasized)
    }
}

@Composable
private fun SendHours(hours: HoursValues, onSend: () -> Unit) {
    Box(Modifier.navigationBarsPadding().padding(horizontal = Spacing.large, vertical = Spacing.medium)) {
        if (hours.sent) {
            Sent(stringResource(R.string.now_sent_to, hours.to))
        } else {
            WorkplaceButton(
                text = stringResource(R.string.now_send_to, hours.to),
                onClick = onSend,
                modifier = Modifier.fillMaxWidth(),
                size = WorkplaceButtonSize.Large,
                working = if (hours.sending) stringResource(R.string.now_sending) else null
            )
        }
    }
}

@Composable
private fun Sent(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = CircleShape,
        color = SoftColour.Mint.background,
        contentColor = SoftColour.Mint.content
    ) {
        Row(
            modifier = Modifier.heightIn(min = Sizes.buttonLarge).padding(horizontal = Spacing.page),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(DesignR.drawable.design_ic_check), null, Modifier.size(Sizes.iconSmall))
            Text(text = text, style = MaterialTheme.typography.titleSmall)
        }
    }
}
