package space.thefive.workplace.feature.now

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceProgress
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content

internal fun LazyListScope.firstDay(day: FirstDay, onStep: (FirstStep) -> Unit) {
    val allDone = day.done.size == FirstStep.entries.size
    item(key = "welcome") {
        Greeting(
            title = if (allDone) {
                stringResource(R.string.now_you_are_set)
            } else {
                stringResource(R.string.now_welcome, day.name)
            },
            text = stringResource(R.string.now_first_day_at, day.company),
            icon = if (allDone) DesignR.drawable.design_ic_check else DesignR.drawable.design_ic_waving_hand,
            colour = SoftColour.Lilac
        )
    }
    item(key = "progress") {
        WorkplaceProgress(
            name = stringResource(R.string.now_first_steps),
            share = day.done.size.toFloat() / FirstStep.entries.size,
            modifier = Modifier.padding(horizontal = Spacing.page, vertical = Spacing.medium)
        )
    }
    items(FirstStep.entries, key = { it.name }) { step ->
        StepButton(step, done = step in day.done, onClick = { onStep(step) })
    }
}

@Composable
private fun StepButton(step: FirstStep, done: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colour = when (step) {
        FirstStep.SayHello -> SoftColour.Peach
        FirstStep.LookAround -> SoftColour.Mint
    }
    val icon = when (step) {
        FirstStep.SayHello -> DesignR.drawable.design_ic_waving_hand
        FirstStep.LookAround -> DesignR.drawable.design_ic_map
    }
    val doneWord = stringResource(R.string.now_step_done)
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.large)
            .alpha(if (done) DONE_ALPHA else 1f)
            .semantics { if (done) stateDescription = doneWord },
        shape = RoundedCornerShape(Corners.group),
        color = colour.background,
        contentColor = colour.content
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = Sizes.firstStep)
                .padding(horizontal = Spacing.page, vertical = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(if (done) DesignR.drawable.design_ic_check else icon),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon)
            )
            Text(
                text = when (step) {
                    FirstStep.SayHello -> stringResource(R.string.now_say_hello)
                    FirstStep.LookAround -> stringResource(R.string.now_look_around)
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            Icon(
                painterResource(DesignR.drawable.design_ic_arrow_forward),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon)
            )
        }
    }
}

private const val DONE_ALPHA = 0.6f
