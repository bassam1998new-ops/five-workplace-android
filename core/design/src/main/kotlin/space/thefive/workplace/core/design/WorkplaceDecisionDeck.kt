package space.thefive.workplace.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

private enum class Place { Rest, Main, Later }

private const val CARDS_SHOWN = 3
private const val SHRINK_PER_CARD = 0.06f
private const val SHADE_PER_CARD = 0.06f
private const val FALL_PER_SIDE_STEP = 0.06f
private const val TILT_PER_DP = 0.035f
private const val OFF_SCREEN = 1.3f
private const val STAMP_START_SCALE = 0.7f
private val DRAG_TO_DECIDE = 100.dp
private val FLING_TO_DECIDE = 700.dp
private val DRAG_FOR_FULL_STAMP = 90.dp

/**
 * A pile of decisions, the first one in front. Drag it towards the end for its main action, towards the start to
 * put it off; both are also TalkBack actions. The caller owns the list: it hears what was chosen and takes the
 * decision out or moves it, and a card that stays in front comes back to its place.
 */
@Composable
fun WorkplaceDecisionDeck(
    decisions: List<WorkplaceDecision>,
    onChoose: (key: String, choice: WorkplaceDecisionChoice) -> Unit,
    modifier: Modifier = Modifier,
    picture: (@Composable (WorkplaceDecision) -> Unit)? = null,
    content: @Composable (WorkplaceDecision) -> Unit = {}
) {
    if (decisions.isEmpty()) return
    val shown = decisions.take(CARDS_SHOWN)
    Box(modifier.fillMaxWidth().padding(bottom = Sizes.deckStep * (CARDS_SHOWN - 1))) {
        shown.indices.reversed().forEach { depth ->
            val decision = shown[depth]
            key(decision.key) {
                PiledCard(
                    decision = decision,
                    depth = depth,
                    onChoose = { onChoose(decision.key, it) },
                    picture = picture?.let { draw -> { draw(decision) } },
                    content = { content(decision) }
                )
            }
        }
    }
}

/** A card at its depth in the pile. Only the front one shows what is on it; the others are just their colour. */
@Composable
private fun BoxScope.PiledCard(
    decision: WorkplaceDecision,
    depth: Int,
    onChoose: (WorkplaceDecisionChoice) -> Unit,
    picture: (@Composable () -> Unit)?,
    content: @Composable () -> Unit
) {
    val motion = MaterialTheme.motionScheme
    val place by animateFloatAsState(depth.toFloat(), motion.defaultSpatialSpec(), label = "depth")
    val contentAlpha by animateFloatAsState(
        targetValue = if (depth == 0) 1f else 0f,
        animationSpec = motion.defaultEffectsSpec(),
        label = "content"
    )
    val drag = remember { AnchoredDraggableState(Place.Rest) }
    var pressed by remember { mutableStateOf<WorkplaceDecisionChoice?>(null) }
    val report by rememberUpdatedState(onChoose)
    val scope = rememberCoroutineScope()
    val flight = motion.fastSpatialSpec<Float>()
    val back = motion.defaultSpatialSpec<Float>()

    LaunchedEffect(drag, back) {
        snapshotFlow { drag.settledValue }.collect { landed ->
            if (landed != Place.Rest) {
                val dragged = if (landed == Place.Main) WorkplaceDecisionChoice.Main else WorkplaceDecisionChoice.Later
                report(pressed ?: dragged)
                drag.animateTo(Place.Rest, back)
                pressed = null
            }
        }
    }

    val pushedBack = Modifier.pushedBack { place }
    if (depth > 0) {
        CardBehind(decision.tone, depth, Modifier.matchParentSize().then(pushedBack))
    } else {
        FrontCard(
            drag = drag,
            enabled = pressed == null,
            mainAction = decision.mainAction,
            modifier = pushedBack
        ) {
            DecisionCardFace(
                decision = decision,
                onChoose = { choice ->
                    when {
                        pressed != null -> Unit

                        choice == WorkplaceDecisionChoice.Other || choice == WorkplaceDecisionChoice.Open ->
                            report(choice)

                        else -> {
                            pressed = choice
                            val end = if (choice == WorkplaceDecisionChoice.Later) Place.Later else Place.Main
                            scope.launch { drag.animateTo(end, flight) }
                        }
                    }
                },
                contentAlpha = { contentAlpha },
                picture = picture,
                content = content
            )
        }
    }
}

@Composable
private fun CardBehind(tone: SoftColour, depth: Int, modifier: Modifier = Modifier) {
    val colour = lerp(tone.background, WorkplaceTheme.colours.shade, SHADE_PER_CARD * depth)
    Box(modifier.background(colour, RoundedCornerShape(Corners.card)))
}

/** Each card further back in the pile is a little smaller and lower; [place] may lie between two cards. */
private fun Modifier.pushedBack(place: () -> Float): Modifier = graphicsLayer {
    transformOrigin = TransformOrigin(0.5f, 1f)
    scaleX = 1f - SHRINK_PER_CARD * place()
    scaleY = 1f - SHRINK_PER_CARD * place()
    translationY = Sizes.deckStep.toPx() * place()
}

/** Follows the finger, leans as it goes, names the action it is heading for and ticks once it is far enough. */
@Composable
private fun FrontCard(
    drag: AnchoredDraggableState<Place>,
    enabled: Boolean,
    mainAction: String,
    modifier: Modifier = Modifier,
    card: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val towardsEnd = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val touches = remember { MutableInteractionSource() }
    val dragged by touches.collectIsDraggedAsState()
    val haptic = LocalHapticFeedback.current
    val offset = { drag.offset.takeUnless { it.isNaN() } ?: 0f }
    val farEnough by remember(drag, density) {
        derivedStateOf { dragged && abs(offset()) >= with(density) { DRAG_TO_DECIDE.toPx() } }
    }
    LaunchedEffect(farEnough) {
        if (farEnough) haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
    }

    Box(
        modifier
            .onSizeChanged { size ->
                val away = size.width * OFF_SCREEN
                drag.updateAnchors(
                    DraggableAnchors {
                        Place.Later at -away
                        Place.Rest at 0f
                        Place.Main at away
                    }
                )
            }
            .anchoredDraggable(
                state = drag,
                orientation = Orientation.Horizontal,
                enabled = enabled,
                interactionSource = touches,
                flingBehavior = rememberDecisionFling(drag)
            )
            .graphicsLayer {
                val moved = offset()
                transformOrigin = TransformOrigin(0.5f, 1f)
                translationX = moved * towardsEnd
                translationY = abs(moved) * FALL_PER_SIDE_STEP
                rotationZ = moved.toDp().value * TILT_PER_DP * towardsEnd
            }
    ) {
        card()
        val full = with(density) { DRAG_FOR_FULL_STAMP.toPx() }
        Stamp(mainAction, Alignment.TopStart) { (offset() / full).coerceIn(0f, 1f) }
        Stamp(stringResource(R.string.design_controls_later), Alignment.TopEnd) {
            (-offset() / full).coerceIn(0f, 1f)
        }
    }
}

/**
 * A fast fling decides by itself; otherwise only how far the card has come counts. The drag only uses that
 * distance for a card that is still moving, so a slow one is handed on as barely moving, away from its place.
 */
@Composable
private fun rememberDecisionFling(drag: AnchoredDraggableState<Place>): FlingBehavior {
    val density = LocalDensity.current
    val settle = AnchoredDraggableDefaults.flingBehavior(
        state = drag,
        positionalThreshold = { with(density) { DRAG_TO_DECIDE.toPx() } },
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )
    return remember(settle, density) {
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                val fast = abs(initialVelocity) >= with(density) { FLING_TO_DECIDE.toPx() }
                return with(settle) { performFling(if (fast) initialVelocity else sign(drag.offset)) }
            }
        }
    }
}

/** Only seen while dragging, so TalkBack does not hear it: the same action is on the card itself. */
@Composable
private fun BoxScope.Stamp(text: String, corner: Alignment, shown: () -> Float) {
    val visible by remember(shown) { derivedStateOf { shown() > 0f } }
    if (!visible) return
    Surface(
        modifier = Modifier
            .align(corner)
            .padding(Spacing.large)
            .graphicsLayer {
                alpha = shown()
                scaleX = STAMP_START_SCALE + (1f - STAMP_START_SCALE) * shown()
                scaleY = scaleX
            }
            .clearAndSetSemantics {},
        shape = RoundedCornerShape(Corners.group),
        color = WorkplaceTheme.colours.action,
        contentColor = WorkplaceTheme.colours.onAction
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.small),
            style = MaterialTheme.typography.titleMediumEmphasized
        )
    }
}
