package space.thefive.workplace.feature.office

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import space.thefive.workplace.core.design.WorkplaceColours
import space.thefive.workplace.core.design.of

/** Turns places on the floor into places on the screen: the floor is seen from above, a little from the front. */
internal object FloorView {
    /** @param height above the floor, in steps. */
    fun at(x: Float, y: Float, height: Float = 0f): Offset =
        Offset(x * ACROSS_X - y * ACROSS_Y, x * DOWN_X + y * DOWN_Y - height * UP)

    fun at(spot: Spot): Offset = at(spot.x, spot.y)

    /** Things further down stand in front of those further up. */
    fun depth(x: Float, y: Float): Float = at(x, y).y

    /** The part of the screen all [rooms] need together, in the same measure as [at]. */
    fun bounds(rooms: List<OfficeRoom>): Rect {
        val corners = rooms.flatMap { room ->
            with(room.plan) {
                listOf(at(x, y, WALL), at(x + width, y, WALL), at(x, y + depth), at(x + width, y + depth))
            }
        }
        if (corners.isEmpty()) return Rect.Zero
        return Rect(corners.minOf { it.x }, corners.minOf { it.y }, corners.maxOf { it.x }, corners.maxOf { it.y })
    }

    const val WALL = 0.9f
    const val EDGE = 0.4f
    const val SLAB = 0.4f

    private const val ACROSS_X = 46f
    private const val ACROSS_Y = 16f
    private const val DOWN_X = 13f
    private const val DOWN_Y = 33f
    private const val UP = 30f
}

/** The floor with its rooms. The walls at the front are left out, so that one can look in. */
internal fun DrawScope.drawFloor(rooms: List<OfficeRoom>, colours: WorkplaceColours) {
    if (rooms.isEmpty()) return
    val edge = FloorView.EDGE
    val left = rooms.minOf { it.plan.x } - edge
    val top = rooms.minOf { it.plan.y } - edge
    val right = rooms.maxOf { it.plan.x + it.plan.width } + edge
    val bottom = rooms.maxOf { it.plan.y + it.plan.depth } + edge
    block(Block(left, top, right - left, bottom - top, from = -FloorView.SLAB, to = 0f), colours.fieldStrong, colours)
    rooms.forEach { room ->
        val plan = room.plan
        face(room.colour.of(colours), plan.corners(0f))
    }
    rooms.filter { it.plan.walled }.sortedBy { FloorView.depth(it.plan.x, it.plan.y) }.forEach { room ->
        val plan = room.plan
        block(Block(plan.x, plan.y, plan.width, THIN, 0f, FloorView.WALL), colours.raised, colours)
        block(Block(plan.x, plan.y, THIN, plan.depth, 0f, FloorView.WALL), colours.raised, colours)
    }
}

private fun RoomPlan.corners(height: Float) = listOf(
    FloorView.at(x, y, height),
    FloorView.at(x + width, y, height),
    FloorView.at(x + width, y + depth, height),
    FloorView.at(x, y + depth, height)
)

private data class Block(val x: Float, val y: Float, val width: Float, val depth: Float, val from: Float, val to: Float)

/** A block with the light from above: its front is a little darker than its top, its side darker still. */
private fun DrawScope.block(block: Block, colour: Color, colours: WorkplaceColours) = with(block) {
    val dark = colours.scrim.copy(alpha = 1f)
    val front = y + depth
    val side = x + width
    face(
        lerp(colour, dark, FRONT),
        listOf(
            FloorView.at(x, front, from),
            FloorView.at(side, front, from),
            FloorView.at(side, front, to),
            FloorView.at(x, front, to)
        )
    )
    face(
        lerp(colour, dark, SIDE),
        listOf(
            FloorView.at(side, y, from),
            FloorView.at(side, front, from),
            FloorView.at(side, front, to),
            FloorView.at(side, y, to)
        )
    )
    face(colour, RoomPlan(x, y, width, depth).corners(to))
}

private fun DrawScope.face(colour: Color, corners: List<Offset>) = drawPath(
    path = Path().apply {
        corners.forEachIndexed { index, corner ->
            val (x, y) = corner * density
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    },
    color = colour
)

private const val THIN = 0.09f
private const val FRONT = 0.12f
private const val SIDE = 0.24f
