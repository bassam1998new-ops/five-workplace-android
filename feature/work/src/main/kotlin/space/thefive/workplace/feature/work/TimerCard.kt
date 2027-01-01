package space.thefive.workplace.feature.work

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceIconButtonKind
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTimerButton
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.durationText
import space.thefive.workplace.core.design.elapsedText

/** The time spent on a task, beside what was planned for it. */
@Composable
internal fun TimerCard(values: TaskValues, onAction: (TaskPageAction) -> Unit, modifier: Modifier = Modifier) {
    val timer = values.task.timer
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.large, vertical = Spacing.small),
        shape = RoundedCornerShape(Corners.dialog),
        color = SoftColour.Butter.background,
        contentColor = SoftColour.Butter.content
    ) {
        Row(
            modifier = Modifier.heightIn(min = Sizes.timerCard).padding(horizontal = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkplaceTimerButton(
                runs = timer == TaskTimer.Running,
                task = values.task.title,
                onRun = { onAction(TaskPageAction.RunTimer(it)) },
                modifier = Modifier.size(Sizes.timerButton),
                kind = WorkplaceIconButtonKind.Main
            )
            FlowRow(
                modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = elapsedText(values.seconds),
                    style = MaterialTheme.typography.displayMediumEmphasized.copy(fontFeatureSettings = SAME_WIDTH)
                )
                if (values.plannedMinutes != null) {
                    Text(
                        text = stringResource(R.string.work_of_time, durationText(values.plannedMinutes)),
                        color = WorkplaceTheme.colours.onSoftQuiet,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            if (timer != TaskTimer.Off) {
                WorkplaceIconButton(
                    icon = DesignR.drawable.design_ic_stop_filled,
                    name = stringResource(R.string.work_stop_timer),
                    onClick = { onAction(TaskPageAction.StopTimer) }
                )
            }
        }
    }
}

/** Digits of one width, so that the running time does not shake. */
private const val SAME_WIDTH = "tnum"
