package space.thefive.workplace.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.dp

/**
 * How far a job is, as a wavy line.
 *
 * @param name what is being done, for TalkBack.
 * @param share from 0 to 1, or null when it is not known.
 */
@Composable
fun WorkplaceProgress(
    name: String,
    share: Float?,
    modifier: Modifier = Modifier,
    colour: Color = WorkplaceTheme.colours.text
) {
    val calm = WorkplaceTheme.calmMotion
    val known = share?.coerceIn(0f, 1f)
    val line = modifier
        .fillMaxWidth()
        .clearAndSetSemantics {
            contentDescription = name
            progressBarRangeInfo = known?.let { ProgressBarRangeInfo(it, 0f..1f) }
                ?: ProgressBarRangeInfo.Indeterminate
        }
    val track = colour.copy(alpha = TRACK_ALPHA)
    if (known == null && !calm) {
        LinearWavyProgressIndicator(modifier = line, color = colour, trackColor = track)
    } else {
        val moving by animateFloatAsState(
            targetValue = known ?: 0f,
            animationSpec = if (calm) snap() else MaterialTheme.motionScheme.slowEffectsSpec(),
            label = "progress"
        )
        LinearWavyProgressIndicator(
            progress = { moving },
            modifier = line,
            color = colour,
            trackColor = track,
            amplitude = { if (calm || it >= 1f) 0f else 1f },
            waveSpeed = if (calm) 0.dp else Sizes.wave
        )
    }
}

private const val TRACK_ALPHA = 0.22f
