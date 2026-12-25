package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.Dp

private val StillShapes = listOf(MaterialShapes.SoftBurst, MaterialShapes.Cookie9Sided)

/**
 * A shape that keeps changing while something loads. It holds still in calm motion.
 *
 * @param name what is loading, for TalkBack.
 */
@Composable
fun WorkplaceLoading(name: String, modifier: Modifier = Modifier, size: Dp = Sizes.touch) {
    val shape = modifier
        .size(size)
        .clearAndSetSemantics {
            contentDescription = name
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }
    val container = WorkplaceTheme.colours.lilac
    val indicator = WorkplaceTheme.colours.onSoft
    if (WorkplaceTheme.calmMotion) {
        ContainedLoadingIndicator(
            progress = { 0f },
            polygons = StillShapes,
            modifier = shape,
            containerColor = container,
            indicatorColor = indicator
        )
    } else {
        ContainedLoadingIndicator(modifier = shape, containerColor = container, indicatorColor = indicator)
    }
}
