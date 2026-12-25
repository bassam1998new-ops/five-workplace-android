package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import kotlin.math.roundToInt
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplacePill
import space.thefive.workplace.core.design.WorkplaceProgress
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.dateText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageRefresh

/** @param onNew is null for someone who may not start a project. */
@Composable
internal fun ProjectsSection(
    projects: List<WorkProject>,
    onOpen: (String) -> Unit,
    onNew: (() -> Unit)?,
    padding: PaddingValues,
    refresh: PageRefresh
) {
    PageList(padding = padding, spacing = Spacing.small, refresh = refresh) {
        item(key = "top") { Spacer(Modifier.height(Spacing.tiny)) }
        if (projects.isEmpty()) {
            item(key = "none") {
                WorkplaceEmpty(
                    title = stringResource(R.string.work_no_projects),
                    modifier = Modifier.fillMaxWidth(),
                    scrolls = false,
                    picture = { PagePicture(DesignR.drawable.design_ic_folder, colour = SoftColour.Lilac) },
                    action = onNew?.let { { WorkplaceButton(stringResource(R.string.work_new_project), it) } }
                )
            }
        }
        items(projects, key = { it.mark.id }) { project ->
            ProjectCard(
                project = project,
                onClick = { onOpen(project.mark.id) },
                modifier = Modifier.animateItem().padding(horizontal = Spacing.large)
            )
        }
    }
}

@Composable
private fun ProjectCard(project: WorkProject, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.project),
        color = project.mark.colour.background,
        contentColor = project.mark.colour.content
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            NameAndState(project)
            WorkplaceProgress(
                name = shareText(project),
                share = project.share,
                colour = project.mark.colour.content
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                Text(
                    text = project.progress,
                    modifier = Modifier.weight(1f),
                    color = colours.onSoftQuiet,
                    style = MaterialTheme.typography.bodySmall
                )
                val due = project.due
                if (due != null) Text(dateText(due), style = MaterialTheme.typography.labelMediumEmphasized)
            }
        }
    }
}

@Composable
private fun NameAndState(project: WorkProject) {
    val name = @Composable { modifier: Modifier ->
        Text(
            text = project.mark.name,
            modifier = modifier,
            style = MaterialTheme.typography.titleLargeEmphasized
        )
    }
    val state = @Composable {
        if (project.isPrivate) {
            Icon(
                painterResource(DesignR.drawable.design_ic_lock),
                contentDescription = stringResource(R.string.work_private),
                modifier = Modifier.size(Sizes.iconSmall)
            )
        }
        WorkplacePill(behindText(project.daysBehind), urgent = project.daysBehind > SOME_DAYS)
    }
    if (LocalDensity.current.fontScale >= LARGE_TEXT) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            name(Modifier)
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) { state() }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            name(Modifier.weight(1f))
            state()
        }
    }
}

@Composable
internal fun behindText(days: Int): String = if (days > 0) {
    pluralStringResource(R.plurals.work_days_behind, days, numberText(days))
} else {
    stringResource(R.string.work_on_time)
}

@Composable
internal fun percentText(project: WorkProject): String =
    stringResource(R.string.work_percent, numberText((project.share * WHOLE).roundToInt()))

@Composable
internal fun shareText(project: WorkProject): String = stringResource(R.string.work_share_done, percentText(project))

/** From here on a project is in trouble, and says so in red. */
private const val SOME_DAYS = 5
private const val WHOLE = 100
