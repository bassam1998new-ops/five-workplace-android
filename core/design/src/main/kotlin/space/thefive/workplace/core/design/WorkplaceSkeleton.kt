package space.thefive.workplace.core.design

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription

/** Grey rows where a list will be. They breathe, except in calm motion. */
@Composable
fun WorkplaceSkeleton(rows: Int, modifier: Modifier = Modifier) {
    val loading = stringResource(R.string.design_loading)
    val breath = if (WorkplaceTheme.calmMotion) {
        1f
    } else {
        rememberInfiniteTransition(label = "loading").animateFloat(
            initialValue = 1f,
            targetValue = FAINTEST,
            animationSpec = infiniteRepeatable(tween(BREATH_MS), RepeatMode.Reverse),
            label = "breath"
        ).value
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = loading }
            .padding(horizontal = Spacing.page, vertical = Spacing.small)
            .alpha(breath),
        verticalArrangement = Arrangement.spacedBy(Spacing.page)
    ) { repeat(rows) { SkeletonRow() } }
}

@Composable
private fun SkeletonRow() {
    val grey = WorkplaceTheme.colours.field
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(Sizes.face).background(grey, rememberMorphingShape(MaterialShapes.Cookie7Sided)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            Box(Modifier.fillMaxWidth(TITLE_SHARE).height(Spacing.medium).background(grey, CircleShape))
            Box(Modifier.fillMaxWidth(LINE_SHARE).height(Spacing.medium).background(grey, CircleShape))
        }
    }
}

private const val BREATH_MS = 1_100
private const val FAINTEST = 0.45f
private const val TITLE_SHARE = 0.46f
private const val LINE_SHARE = 0.8f
