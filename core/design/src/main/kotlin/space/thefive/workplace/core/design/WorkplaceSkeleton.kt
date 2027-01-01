package space.thefive.workplace.core.design

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription

/** Grey rows where a list will be. They breathe, except in calm motion. */
@Composable
fun WorkplaceSkeleton(rows: Int, modifier: Modifier = Modifier) {
    val loading = stringResource(R.string.design_loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = loading }
            .padding(horizontal = Spacing.page, vertical = Spacing.small)
            .alpha(breath()),
        verticalArrangement = Arrangement.spacedBy(Spacing.page)
    ) { repeat(rows) { SkeletonRow() } }
}

/** Grey lines where words will be, each as wide as its share of the page in [shares]. */
@Composable
fun WorkplaceSkeletonLines(modifier: Modifier = Modifier, shares: List<Float> = WordShares) {
    val loading = stringResource(R.string.design_loading)
    val breaths = listOf(breath(), breath(delay = BREATH_DELAY_MS))
    Column(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = loading },
        verticalArrangement = Arrangement.spacedBy(Spacing.pill)
    ) {
        shares.forEachIndexed { index, share ->
            Box(
                Modifier
                    .fillMaxWidth(share)
                    .height(Sizes.skeletonLine)
                    .alpha(breaths[index % breaths.size])
                    .background(WorkplaceTheme.colours.fieldStrong, CircleShape)
            )
        }
    }
}

/** Grey shapes in the places of what will be there. TalkBack hears only that it loads. */
@Composable
fun WorkplaceBones(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val loading = stringResource(R.string.design_loading)
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = loading }, content = content)
}

/** One thing of [WorkplaceBones]. It breathes, except in calm motion. */
@Composable
fun WorkplaceBone(modifier: Modifier = Modifier, shape: Shape = CircleShape) {
    Box(modifier.alpha(breath()).background(WorkplaceTheme.colours.fieldStrong, shape))
}

@Composable
private fun breath(delay: Int = 0): Float = if (WorkplaceTheme.calmMotion) {
    1f
} else {
    rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = 1f,
        targetValue = FAINTEST,
        animationSpec = infiniteRepeatable(tween(BREATH_MS), RepeatMode.Reverse, StartOffset(delay)),
        label = "breath"
    ).value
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

private val WordShares = listOf(1f, 0.86f, 0.94f, 0.7f, 0.9f, 1f)
private const val BREATH_MS = 1_100
private const val BREATH_DELAY_MS = 180
private const val FAINTEST = 0.45f
private const val TITLE_SHARE = 0.46f
private const val LINE_SHARE = 0.8f
