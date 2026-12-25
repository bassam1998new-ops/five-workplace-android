package space.thefive.workplace.feature.work

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceBigNumber
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceProgress
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.dateText
import space.thefive.workplace.core.design.percentText
import space.thefive.workplace.core.design.rememberMorphingShape
import space.thefive.workplace.core.shell.PageTitle

/** How the project stands. Its colour runs on into the bar above. */
@Composable
internal fun ProjectHero(values: ProjectValues, onGetBack: () -> Unit, modifier: Modifier = Modifier) {
    val project = values.project
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(bottomStart = Corners.hero, bottomEnd = Corners.hero),
        color = project.mark.colour.background,
        contentColor = project.mark.colour.content
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.page),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            Column {
                PageTitle(project.mark.name)
                Share(project, Modifier.padding(horizontal = Spacing.page))
            }
            WorkplaceProgress(
                name = shareText(project),
                share = project.share,
                modifier = Modifier.padding(horizontal = Spacing.page),
                colour = project.mark.colour.content
            )
            if (project.daysBehind > 0) {
                Behind(project.daysBehind, values.plan, onGetBack, Modifier.padding(horizontal = Spacing.page))
            }
        }
    }
}

@Composable
private fun Share(project: WorkProject, modifier: Modifier = Modifier) {
    val due = project.due
    val quiet = WorkplaceTheme.colours.onSoftQuiet
    FlowRow(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        itemVerticalAlignment = Alignment.Bottom
    ) {
        WorkplaceBigNumber(percentText(project.share))
        Column(Modifier.padding(bottom = Spacing.small)) {
            Text(project.progress, color = quiet, style = MaterialTheme.typography.titleSmall)
            if (due != null) {
                Text(
                    text = stringResource(R.string.work_due_on, dateText(due)),
                    color = quiet,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun Behind(days: Int, plan: GetBackPlan?, onGetBack: () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(behindText(days), style = MaterialTheme.typography.titleMediumEmphasized)
        if (plan != null) {
            val started = plan.steps.any { it.done }
            WorkplaceButton(
                text = stringResource(if (started) R.string.work_see_plan else R.string.work_get_back),
                onClick = onGetBack,
                size = WorkplaceButtonSize.Small,
                icon = DesignR.drawable.design_ic_auto_awesome
            )
        }
    }
}

@Composable
internal fun Milestones(milestones: List<Milestone>, modifier: Modifier = Modifier) {
    Column(modifier) {
        milestones.forEachIndexed { index, milestone ->
            MilestoneRow(milestone, milestones.getOrNull(index - 1), last = index == milestones.lastIndex)
        }
    }
}

/** The line to the next milestone is green once this one is done. */
@Composable
private fun MilestoneRow(milestone: Milestone, before: Milestone?, last: Boolean) {
    val colours = WorkplaceTheme.colours
    val colourOf = { of: Milestone -> if (of.done) colours.good else colours.fieldStrong }
    val doneWords = stringResource(R.string.work_done)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = Sizes.milestoneRow)
            .semantics(mergeDescendants = true) { if (milestone.done) stateDescription = doneWords },
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(Sizes.milestone).fillMaxHeight(), Alignment.Center) {
            Column(Modifier.width(Sizes.nowLine).fillMaxHeight()) {
                val above = if (before == null) Color.Transparent else colourOf(before)
                val below = if (last) Color.Transparent else colourOf(milestone)
                Box(Modifier.weight(1f).fillMaxWidth().background(above))
                Box(Modifier.weight(1f).fillMaxWidth().background(below))
            }
            Box(
                modifier = Modifier
                    .size(Sizes.milestone)
                    .background(colourOf(milestone), rememberMorphingShape(MaterialShapes.Cookie7Sided)),
                contentAlignment = Alignment.Center
            ) {
                if (milestone.done) {
                    Icon(
                        painterResource(DesignR.drawable.design_ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.iconSmall),
                        tint = colours.onGood
                    )
                }
            }
        }
        Text(milestone.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(dateText(milestone.day), color = colours.textQuiet, style = MaterialTheme.typography.titleSmall)
    }
}
