package space.thefive.workplace.core.design

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription

/** How far a form of a few pages is: done pages are green, page [now] is long. Pages count from 1. */
@Composable
fun WorkplaceSteps(now: Int, count: Int, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val name = stringResource(R.string.design_step, numberText(now), numberText(count))
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = name },
        horizontalArrangement = Arrangement.spacedBy(Spacing.narrow)
    ) {
        for (step in 1..count) {
            val width by animateDpAsState(
                targetValue = if (step == now) Sizes.stepNow else Sizes.step,
                animationSpec = if (WorkplaceTheme.calmMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "step width"
            )
            val colour = when {
                step < now -> colours.good
                step == now -> colours.text
                else -> colours.fieldStrong
            }
            Box(Modifier.width(width).height(Sizes.step).background(colour, CircleShape))
        }
    }
}
