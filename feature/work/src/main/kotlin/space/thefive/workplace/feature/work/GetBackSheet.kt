package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.CheckMark
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetButton
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText

/** Ways for a late project to catch up, found by an [agent]. */
@Immutable
data class GetBackPlan(val agent: Face, val steps: List<GetBackStep>)

/**
 * @param days how many it wins back.
 * @param done it was chosen before, and cannot be chosen again.
 */
@Immutable
data class GetBackStep(val id: String, val title: String, val days: Int, val done: Boolean = false)

/** The person picks what to do and sees at once how many days are left. */
@Composable
internal fun GetBackSheet(
    open: Boolean,
    project: WorkProject,
    plan: GetBackPlan,
    onClose: () -> Unit,
    onDo: (Set<String>) -> Unit
) {
    var chosen by rememberSaveable(open) { mutableStateOf(emptyList<String>()) }
    val left = daysLeft(project.daysBehind, plan.steps, chosen)
    WorkplaceSheet(
        open = open,
        onClose = onClose,
        title = stringResource(R.string.work_get_back),
        subtitle = project.mark.name,
        leading = { WorkplaceFace(plan.agent, size = Sizes.facePick) },
        trailing = { DaysLeft(left) }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
        ) {
            plan.steps.forEach { step ->
                Step(step, chosen = step.id in chosen) { chosen = if (it) chosen + step.id else chosen - step.id }
            }
        }
        if (plan.steps.all { it.done }) {
            WorkplaceSheetButton(stringResource(DesignR.string.design_close), onClick = onClose)
        } else {
            WorkplaceSheetButton(
                text = when {
                    chosen.isEmpty() -> stringResource(R.string.work_pick_one)
                    left == 0 -> stringResource(R.string.work_do_it)
                    else -> pluralStringResource(R.plurals.work_do_it_left, left, numberText(left))
                },
                enabled = chosen.isNotEmpty(),
                onClick = {
                    onDo(chosen.toSet())
                    onClose()
                }
            )
        }
    }
}

/** What stays of the delay once the chosen steps are done. */
internal fun daysLeft(behind: Int, steps: List<GetBackStep>, chosen: List<String>): Int =
    (behind - steps.filter { it.id in chosen && !it.done }.sumOf { it.days }).coerceAtLeast(0)

@Composable
private fun DaysLeft(days: Int) {
    val colours = WorkplaceTheme.colours
    val spoken = behindText(days)
    Box(
        Modifier.clearAndSetSemantics {
            contentDescription = spoken
            liveRegion = LiveRegionMode.Polite
        }
    ) {
        if (days == 0) {
            Icon(
                painterResource(DesignR.drawable.design_ic_check),
                contentDescription = null,
                modifier = Modifier.size(Sizes.milestone),
                tint = colours.good
            )
        } else {
            Text(
                text = stringResource(R.string.work_days_short, numberText(days)),
                color = colours.urgentText,
                style = MaterialTheme.typography.displaySmallEmphasized
            )
        }
    }
}

@Composable
private fun Step(step: GetBackStep, chosen: Boolean, onChoose: (Boolean) -> Unit) {
    val colours = WorkplaceTheme.colours
    val on = chosen || step.done
    Surface(
        checked = on,
        onCheckedChange = onChoose,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Checkbox },
        enabled = !step.done,
        shape = RoundedCornerShape(if (on) Sizes.planStep / 2 else Corners.menu),
        color = if (on) colours.mint else colours.sheetRow,
        contentColor = if (on) colours.onSoft else colours.text
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = Sizes.planStep)
                .padding(horizontal = Spacing.large, vertical = Spacing.small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(Sizes.checkDone), Alignment.Center) { CheckMark(on) }
            Text(step.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (step.done) {
                    stringResource(R.string.work_done)
                } else {
                    pluralStringResource(R.plurals.work_days, step.days, numberText(step.days))
                },
                color = if (on) colours.onSoft else colours.textQuiet,
                style = MaterialTheme.typography.labelMediumEmphasized
            )
        }
    }
}
