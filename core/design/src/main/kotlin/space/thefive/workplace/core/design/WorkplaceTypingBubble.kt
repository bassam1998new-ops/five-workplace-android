package space.thefive.workplace.core.design

import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/** Someone is writing right now. */
@Composable
fun WorkplaceTypingBubble(name: String, modifier: Modifier = Modifier, face: (@Composable () -> Unit)? = null) {
    val spoken = stringResource(R.string.design_bubble_typing, name)
    Row(
        modifier = modifier.fillMaxWidth().padding(top = Spacing.medium).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.Bottom
    ) {
        if (face != null) Box(Modifier.width(Sizes.faceSmall).clearAndSetSemantics {}) { face() }
        Row(
            modifier = Modifier
                .background(
                    WorkplaceTheme.colours.bar,
                    RoundedCornerShape(Corners.bubble, Corners.bubble, Corners.bubble, Corners.tiny)
                )
                .heightIn(min = Sizes.choice)
                .padding(horizontal = Spacing.large)
                .clearAndSetSemantics {
                    contentDescription = spoken
                    liveRegion = LiveRegionMode.Polite
                },
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) { Dots() }
    }
}

@Composable
private fun Dots() {
    val colour = WorkplaceTheme.colours.textQuiet
    val lift = if (WorkplaceTheme.calmMotion) {
        List(DOTS) { null }
    } else {
        val moving = rememberInfiniteTransition(label = "typing")
        List(DOTS) { index ->
            moving.animateFloat(
                initialValue = 0f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = ROUND_MS
                        0f at 0
                        1f at ROUND_MS / DOTS
                        0f at ROUND_MS * 2 / DOTS
                    },
                    initialStartOffset = StartOffset(index * APART_MS)
                ),
                label = "dot $index"
            )
        }
    }
    lift.forEach { up ->
        Box(
            Modifier
                .graphicsLayer { translationY = -(up?.value ?: 0f) * Spacing.tiny.toPx() }
                .size(Spacing.small)
                .background(colour, CircleShape)
        )
    }
}

private const val DOTS = 3
private const val ROUND_MS = 1000
private const val APART_MS = 150
