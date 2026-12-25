package space.thefive.workplace.feature.office

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme

/** How far a sheet is pulled up: only its header, a few rows, or all of it. */
internal enum class SheetStop { Low, Middle, High }

@Stable
internal class StopSheetState(stop: SheetStop) {
    val drag = AnchoredDraggableState(stop)
    val stop: SheetStop get() = drag.targetValue

    suspend fun moveTo(stop: SheetStop) = drag.animateTo(stop)

    /** Where the sheet starts, from the top of its room; not known before it was measured. */
    val top: Float get() = if (drag.offset.isNaN()) 0f else drag.offset
}

/**
 * A sheet that is always there and rests at three heights. Its list scrolls once the sheet is all the way up.
 *
 * @param header stays in sight at every height.
 * @param behind is covered by the sheet when that is pulled up.
 */
@Composable
internal fun StopSheet(
    state: StopSheetState,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
    behind: @Composable BoxScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val density = LocalDensity.current
    var room by remember { mutableIntStateOf(0) }
    var headerHeight by remember { mutableIntStateOf(0) }
    val handle = with(density) { (Spacing.page + Spacing.small).roundToPx() }
    val middle = with(density) { Sizes.sheetMiddle.roundToPx() }
    LaunchedEffect(room, headerHeight) {
        if (room == 0 || headerHeight == 0) return@LaunchedEffect
        val low = headerHeight + handle
        state.drag.updateAnchors(
            DraggableAnchors {
                SheetStop.High at 0f
                SheetStop.Middle at (room - maxOf(middle, low * 2)).coerceAtLeast(0).toFloat()
                SheetStop.Low at (room - low).coerceAtLeast(0).toFloat()
            }
        )
    }
    val fling = AnchoredDraggableDefaults.flingBehavior(
        state.drag,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )
    val sheetFirst = remember(state, fling) { SheetFirst(state.drag, fling) }
    val colours = WorkplaceTheme.colours
    Box(modifier.fillMaxSize().onSizeChanged { room = it.height }) {
        behind()
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (state.drag.offset.isNaN()) 0f else 1f)
                .offset { IntOffset(0, state.top.roundToInt()) }
                .nestedScroll(sheetFirst)
                .anchoredDraggable(state.drag, Orientation.Vertical, flingBehavior = fling),
            shape = RoundedCornerShape(topStart = Corners.sheet, topEnd = Corners.sheet),
            color = colours.page,
            contentColor = colours.text,
            shadowElevation = Spacing.small
        ) {
            Column {
                Handle(state)
                Box(Modifier.onSizeChanged { headerHeight = it.height }.padding(bottom = Spacing.small)) { header() }
                content(PaddingValues(bottom = Spacing.section))
            }
        }
    }
}

@Composable
private fun Handle(state: StopSheetState) {
    val scope = rememberCoroutineScope()
    val up = state.stop != SheetStop.High
    val name = stringResource(if (up) R.string.office_show_more else R.string.office_show_less)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(Spacing.page)
            .clickable(interactionSource = null, indication = null, role = Role.Button) {
                scope.launch { state.moveTo(if (state.stop == SheetStop.Middle) SheetStop.High else SheetStop.Middle) }
            }
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(Sizes.handleWidth, Sizes.handleHeight)
                .background(WorkplaceTheme.colours.line, CircleShape)
        )
    }
}

/** Moving a finger up pulls the sheet before it scrolls the list; moving down scrolls the list back first. */
private class SheetFirst(private val drag: AnchoredDraggableState<SheetStop>, private val fling: FlingBehavior) :
    NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0 && source == NestedScrollSource.UserInput) {
            Offset(0f, drag.dispatchRawDelta(available.y))
        } else {
            Offset.Zero
        }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.UserInput) Offset(0f, drag.dispatchRawDelta(available.y)) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        val top = drag.anchors.minPosition()
        return if (available.y < 0 && drag.requireOffset() > top) settle(available) else Velocity.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = settle(available)

    private suspend fun settle(available: Velocity): Velocity {
        drag.anchoredDrag {
            val scroll = object : ScrollScope {
                override fun scrollBy(pixels: Float): Float {
                    val before = drag.requireOffset()
                    dragTo(before + pixels)
                    return drag.requireOffset() - before
                }
            }
            with(fling) { scroll.performFling(available.y) }
        }
        return available
    }
}
