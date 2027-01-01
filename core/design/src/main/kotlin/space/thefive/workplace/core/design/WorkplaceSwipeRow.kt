package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * What one side of a swipe does.
 *
 * @param colour fills the place the row leaves free; without one the icon stands on the page.
 * @param goesAway the row leaves the list, as when it is deleted; otherwise it springs back.
 */
data class SwipeAction(
    @param:DrawableRes val icon: Int,
    val name: String,
    val colour: SoftColour?,
    val goesAway: Boolean,
    val onDone: () -> Unit
)

/**
 * A row that can be swiped from its start side (towards the end) and from its end side.
 *
 * @param content the row. Put the given modifier on the element TalkBack focuses: it carries both actions.
 */
@Composable
fun WorkplaceSwipeRow(
    modifier: Modifier = Modifier,
    start: SwipeAction? = null,
    end: SwipeAction? = null,
    place: RowPlace = RowPlace.Plain,
    content: @Composable (Modifier) -> Unit
) {
    val startAction = rememberUpdatedState(start)
    val endAction = rememberUpdatedState(end)
    val density = LocalDensity.current
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val state = remember(density, spec) { SwipeState(startAction, endAction, density, spec) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val drag = rememberDraggableState { delta ->
        val wasPast = state.isPast
        state.pull(delta)
        if (!wasPast && state.isPast) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
    }
    val actions = Modifier.semantics {
        customActions = listOfNotNull(start, end).map { action ->
            CustomAccessibilityAction(action.name) {
                action.onDone()
                true
            }
        }
    }

    SwipeRowFrame(
        offset = { state.shown },
        hot = state.isPast,
        start = start,
        end = end,
        place = place,
        modifier = modifier
            .onSizeChanged { state.width = it.width.toFloat() }
            .draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                enabled = !state.settling,
                reverseDirection = LocalLayoutDirection.current == LayoutDirection.Rtl,
                onDragStopped = { velocity ->
                    state.settling = true
                    scope.launch { state.settle(velocity) }
                }
            )
    ) { content(actions) }
}

/** How far a row is pulled, and what happens once it is let go. */
@Stable
private class SwipeState(
    start: State<SwipeAction?>,
    end: State<SwipeAction?>,
    density: Density,
    private val spec: AnimationSpec<Float>
) {
    private val start by start
    private val end by end
    private val threshold = with(density) { Sizes.swipeThreshold.toPx() }
    private val flingDistance = with(density) { Sizes.flingDistance.toPx() }
    private val flingSpeed = with(density) { FlingPerSecond.toPx() }
    private var pulled by mutableFloatStateOf(0f)

    private val action: SwipeAction?
        get() = when {
            pulled > 0f -> start
            pulled < 0f -> end
            else -> null
        }

    /** Where the row is drawn: it gives way only a little towards a side without an action. */
    var shown by mutableFloatStateOf(0f)
        private set
    var width by mutableFloatStateOf(0f)
    var settling by mutableStateOf(false)
    val isPast by derivedStateOf { abs(pulled) > threshold && action != null }

    fun pull(delta: Float) {
        pulled += delta
        shown = if (action == null) pulled * RESISTANCE else pulled
    }

    suspend fun settle(velocity: Float) {
        try {
            action?.takeIf { isPast || isFlung(velocity) }?.let { finish(it) }
            pulled = 0f
            glide(0f)
        } finally {
            settling = false
        }
    }

    private fun isFlung(velocity: Float): Boolean =
        abs(velocity) > flingSpeed && abs(pulled) > flingDistance && sign(velocity) == sign(pulled)

    private suspend fun finish(action: SwipeAction) {
        if (!action.goesAway) {
            action.onDone()
            return
        }
        try {
            glide(sign(pulled) * width)
        } finally {
            action.onDone()
        }
        // A row that is still here was kept by the list, so it comes back.
        delay(GONE_FOR_MS)
    }

    private suspend fun glide(to: Float) {
        animate(shown, to, animationSpec = spec) { value, _ -> shown = value }
    }
}

/** How the row looks when it is [offset] pixels towards the end. */
@Composable
internal fun SwipeRowFrame(
    offset: () -> Float,
    hot: Boolean,
    start: SwipeAction?,
    end: SwipeAction?,
    place: RowPlace,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val side by remember(offset) { derivedStateOf { sign(offset()) } }
    val corner by animateDpAsState(
        targetValue = if (side == 0f) 0.dp else Corners.group,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "swipe corner"
    )
    val action = when {
        side > 0f -> start
        side < 0f -> end
        else -> null
    }
    val bare = start?.colour == null && end?.colour == null
    Box(if (bare) modifier else modifier.clip(place.shape()), propagateMinConstraints = true) {
        if (action != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(action.colour?.background ?: Color.Transparent)
                    .padding(horizontal = Spacing.page),
                contentAlignment = if (side > 0f) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                SwipeIcon(action, hot)
            }
        }
        Box(
            Modifier
                .offset { IntOffset(offset().roundToInt(), 0) }
                .then(if (bare) Modifier else Modifier.clip(RoundedCornerShape(corner))),
            propagateMinConstraints = true
        ) {
            content()
        }
    }
}

@Composable
private fun SwipeIcon(action: SwipeAction, hot: Boolean) {
    val colours = WorkplaceTheme.colours
    val strong = action.colour?.content ?: colours.text
    val behind = action.colour?.background ?: colours.page
    val scale by animateFloatAsState(
        targetValue = if (hot) HOT_SCALE else COLD_SCALE,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "swipe icon"
    )
    val shape = rememberMorphingShape(if (hot) MaterialShapes.Sunny else MaterialShapes.Circle)
    Box(
        Modifier
            .scale(scale)
            .size(Sizes.swipeIcon)
            .clip(shape)
            .background(if (hot) strong else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(action.icon),
            contentDescription = null,
            modifier = Modifier.size(Sizes.icon),
            tint = if (hot) behind else strong
        )
    }
}

private val FlingPerSecond = 700.dp
private const val RESISTANCE = 0.12f
private const val COLD_SCALE = 0.8f
private const val HOT_SCALE = 1.1f
private const val GONE_FOR_MS = 400L
