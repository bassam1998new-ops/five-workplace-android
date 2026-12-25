package space.thefive.workplace.feature.office

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.draggable2D
import androidx.compose.foundation.gestures.rememberDraggable2DState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText

/** Which part of the floor is in sight. */
@Stable
internal class MapState {
    /** Where the corner of the floor lies on the screen; null until the person was found the first time. */
    private val corner = Animatable(Offset.Zero, Offset.VectorConverter)
    private var size = Size.Zero
    private var floor = Rect.Zero
    private var me = Offset.Zero
    private var spec: AnimationSpec<Offset> = spring()
    private var found = false

    val position: Offset get() = corner.value

    suspend fun measured(size: Size, floor: Rect, spec: AnimationSpec<Offset>) {
        this.size = size
        this.floor = floor
        this.spec = spec
        corner.snapTo(if (found) within(corner.value) else within(around(me)))
    }

    /** Keeps the person in sight, wherever they walk. */
    suspend fun follow(me: Offset) {
        this.me = me
        if (size == Size.Zero) return
        if (found) corner.animateTo(within(around(me)), spec) else corner.snapTo(within(around(me)))
        found = true
    }

    suspend fun findMe() {
        corner.animateTo(within(around(me)), spec)
    }

    suspend fun moveBy(by: Offset) = corner.snapTo(within(corner.value + by))

    suspend fun glide(velocity: Velocity) {
        corner.animateTo(within(corner.value + Offset(velocity.x, velocity.y) * GLIDE), spec)
    }

    private fun around(spot: Offset) = Offset(size.width / 2, size.height * EYE_HEIGHT) - spot

    /** Some of the floor always stays in sight. */
    private fun within(corner: Offset): Offset {
        if (size == Size.Zero) return corner
        val free = Offset(size.width * FREE, size.height * FREE)
        return Offset(
            between(corner.x, size.width - free.x - floor.right, free.x - floor.left),
            between(corner.y, size.height * EYE_HEIGHT - floor.bottom, free.y + size.height * TOP - floor.top)
        )
    }

    private fun between(value: Float, one: Float, other: Float) = value.coerceIn(minOf(one, other), maxOf(one, other))

    private companion object {
        const val EYE_HEIGHT = 0.36f
        const val FREE = 0.25f
        const val TOP = 0.05f
        const val GLIDE = 0.13f
    }
}

@Composable
internal fun rememberMapState(): MapState = remember { MapState() }

/** The floor with everyone on it. It is dragged in every direction, and follows the person when they walk. */
@Composable
internal fun FloorMap(
    values: OfficeValues,
    map: MapState,
    onRoom: (String) -> Unit,
    onPerson: (String) -> Unit,
    onMe: () -> Unit,
    onAgent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val rooms = values.rooms
    val colours = WorkplaceTheme.colours
    val spec = MaterialTheme.motionScheme.slowSpatialSpec<Offset>()
    val mine = spotOf(values.me, rooms)
    var size by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(size, rooms, density) {
        if (size == IntSize.Zero) return@LaunchedEffect
        val floor = FloorView.bounds(rooms)
        map.measured(
            size.toSize(),
            Rect(floor.topLeft * density, floor.bottomRight * density),
            spec
        )
        map.follow(FloorView.at(mine) * density)
    }
    LaunchedEffect(mine) { map.follow(FloorView.at(mine) * density) }
    val words = LocalLayoutDirection.current
    // A floor is not mirrored for a language that is read the other way.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier
                .clipToBounds()
                .onSizeChanged { size = it }
                .semantics {
                    // What is out of sight can be dragged into it, which TalkBack and tests have to know.
                    horizontalScrollAxisRange = ScrollAxisRange({ -map.position.x }, { FloorView.bounds(rooms).width })
                }
                .draggable2D(
                    state = rememberDraggable2DState { delta -> scope.launch { map.moveBy(delta) } },
                    onDragStopped = { velocity -> scope.launch { map.glide(velocity) } }
                )
                .drawBehind {
                    translate(map.position.x, map.position.y) { drawFloor(rooms, colours) }
                }
        ) {
            rooms.forEach { room ->
                key(room.id) {
                    OnFloor(roomSign(room.plan), map) {
                        CompositionLocalProvider(LocalLayoutDirection provides words) {
                            RoomSign(room, values, onClick = { onRoom(room.id) })
                        }
                    }
                }
            }
            values.agents.sortedBy { FloorView.at(it.spot).y }.forEach { agent ->
                key(agent.id) {
                    OnFloor(FloorView.at(agent.spot), map) {
                        CompositionLocalProvider(LocalLayoutDirection provides words) {
                            Figure(
                                face = agent.face,
                                name = if (agent.needsMe) stringResource(R.string.office_needs_you) else agent.name,
                                look = if (agent.needsMe) FigureLook.Urgent else FigureLook.Other,
                                onClick = { onAgent(agent.id) }
                            )
                        }
                    }
                }
            }
            values.everyoneIn.sortedBy { FloorView.at(spotOf(it, rooms)).y }.forEach { person ->
                val isMe = person.id == values.me.id
                key(person.id) {
                    OnFloor(FloorView.at(spotOf(person, rooms)), map) {
                        CompositionLocalProvider(LocalLayoutDirection provides words) {
                            Figure(
                                face = person.face,
                                name = if (isMe) stringResource(R.string.office_you) else person.shortName,
                                look = if (isMe) FigureLook.Me else FigureLook.Other,
                                onClick = { if (isMe) onMe() else onPerson(person.id) },
                                presence = person.presence,
                                waving = person.waving
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Someone whose exact place is not known stands in the middle of their room. */
private fun spotOf(person: OfficePerson, rooms: List<OfficeRoom>): Spot =
    person.spot ?: rooms.find { it.id == person.room }?.plan?.middle ?: Spot(0f, 0f)

/** At the back wall, above the heads of those in the room. */
private fun roomSign(plan: RoomPlan): Offset =
    FloorView.at(plan.x + plan.width / 2, plan.y, if (plan.walled) FloorView.WALL else 0f)

/** Stands [content] on a place of the floor. When the place changes, it walks there. */
@Composable
private fun OnFloor(place: Offset, map: MapState, content: @Composable () -> Unit) {
    val walked by animateOffsetAsState(
        targetValue = place,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "walk"
    )
    Box(
        Modifier.layout { measurable, _ ->
            val thing = measurable.measure(Constraints())
            layout(thing.width, thing.height) {
                val foot = map.position + walked * density
                thing.place((foot.x - thing.width / 2f).roundToInt(), (foot.y - thing.height).roundToInt())
            }
        }
    ) { content() }
}

@Composable
private fun RoomSign(room: OfficeRoom, values: OfficeValues, onClick: () -> Unit) {
    val colours = WorkplaceTheme.colours
    val here = values.me.room == room.id
    val count = values.peopleIn(room.id).size
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Corners.small),
        color = if (here) colours.action else colours.page,
        contentColor = if (here) colours.onAction else colours.text,
        shadowElevation = Sizes.dotRim
    ) {
        Row(
            modifier = Modifier.heightIn(min = Sizes.pill).padding(horizontal = Spacing.small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(room.name, style = MaterialTheme.typography.labelMediumEmphasized)
            if (room.meeting != null) {
                Text(
                    text = stringResource(R.string.office_live),
                    modifier = Modifier
                        .background(colours.urgent, RoundedCornerShape(Corners.tiny))
                        .padding(horizontal = Spacing.tiny),
                    color = colours.onUrgent,
                    style = MaterialTheme.typography.labelMediumEmphasized
                )
            } else if (count > 0) {
                Text(numberText(count), style = MaterialTheme.typography.labelMediumEmphasized)
            }
        }
    }
}

private enum class FigureLook { Me, Other, Urgent }

@Composable
private fun Figure(
    face: Face,
    name: String,
    look: FigureLook,
    onClick: () -> Unit,
    presence: Presence? = null,
    waving: Boolean = false
) {
    val colours = WorkplaceTheme.colours
    val (container, content) = when (look) {
        FigureLook.Me -> colours.lilac to colours.onSoft
        FigureLook.Other -> colours.action to colours.onAction
        FigureLook.Urgent -> colours.urgent to colours.onUrgent
    }
    Column(
        modifier = Modifier
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
            .defaultMinSize(minWidth = Sizes.touch),
        verticalArrangement = Arrangement.spacedBy(Spacing.hair),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Text(
                text = name,
                modifier = Modifier
                    .background(container, RoundedCornerShape(Corners.small))
                    .padding(horizontal = Spacing.small, vertical = Spacing.hair),
                color = content,
                style = MaterialTheme.typography.labelMediumEmphasized
            )
        }
        Box(contentAlignment = Alignment.TopEnd) {
            WorkplaceFace(face, size = Sizes.buttonSmall, presence = presence)
            if (waving) WavingHand()
        }
    }
}

@Composable
private fun WavingHand() {
    Surface(
        modifier = Modifier.offset(x = Spacing.medium, y = -Spacing.medium),
        shape = CircleShape,
        color = WorkplaceTheme.colours.butter,
        contentColor = WorkplaceTheme.colours.onSoft
    ) {
        Icon(
            painterResource(DesignR.drawable.design_ic_waving_hand),
            contentDescription = stringResource(R.string.office_waving),
            modifier = Modifier.padding(Spacing.tiny).size(Sizes.iconSmall)
        )
    }
}
