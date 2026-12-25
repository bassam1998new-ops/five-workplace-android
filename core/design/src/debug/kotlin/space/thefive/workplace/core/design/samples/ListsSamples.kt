package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.LongPress
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.RowPlace
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.SwipeAction
import space.thefive.workplace.core.design.SwipeRowFrame
import space.thefive.workplace.core.design.WorkplaceBadge
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceFaceStack
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceLoading
import space.thefive.workplace.core.design.WorkplaceProgress
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.rowPlace

internal val faceSample = PartSample("face") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        FaceShape.entries.chunked(FACES_IN_A_ROW).forEachIndexed { row, shapes ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                shapes.forEachIndexed { index, shape ->
                    val colour = SoftColour.entries[(row * FACES_IN_A_ROW + index) % SoftColour.Urgent.ordinal]
                    WorkplaceFace(person(FaceLook(shape, colour)))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            Presence.entries.forEach {
                WorkplaceFace(person(FaceLook(FaceShape.Cookie9, SoftColour.Lilac)), presence = it)
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkplaceFace(room(), size = Sizes.faceLarge, presence = Presence.Free)
            WorkplaceFace(room())
            WorkplaceFace(
                person(FaceLook(FaceShape.Sunny, SoftColour.Peach))
                    .copy(
                        picture = BrushPainter(
                            Brush.linearGradient(
                                with(WorkplaceTheme.colours) {
                                    listOf(sky, peach)
                                }
                            )
                        )
                    ),
                size = Sizes.faceSmall,
                presence = Presence.Busy
            )
        }
        WorkplaceFaceStack(crowd().take(2))
        WorkplaceFaceStack(crowd())
    }
}

internal val listSample = PartSample("list") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        Column {
            SampleRow()
            SampleRow(unread = true, count = 3)
            SampleRow(selected = true)
            SampleRow(enabled = false)
            SampleRow(pressed = true)
            WorkplaceListItem(title = stringResource(R.string.design_sample_long_title), onClick = {})
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
            repeat(GROUP) { SampleRow(place = rowPlace(it, GROUP), pressed = it == 1, unread = it == 2) }
        }
        SampleRow(place = RowPlace.Alone)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            listOf(1, 2, 12, 100).forEach { WorkplaceBadge(it) }
        }
    }
}

internal val swipeSample = PartSample("swipe") {
    val read = SwipeAction(
        icon = R.drawable.design_ic_mark_chat_read,
        name = stringResource(R.string.design_sample_read),
        colour = SoftColour.Mint,
        goesAway = false,
        onDone = {}
    )
    val later = SwipeAction(
        icon = R.drawable.design_ic_schedule,
        name = stringResource(R.string.design_sample_later),
        colour = SoftColour.Butter,
        goesAway = false,
        onDone = {}
    )
    val delete = SwipeAction(
        icon = R.drawable.design_ic_delete,
        name = stringResource(R.string.design_sample_delete),
        colour = SoftColour.Urgent,
        goesAway = true,
        onDone = {}
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        SwipedRow(by = 0.dp, start = read, end = delete)
        SwipedRow(by = 72.dp, start = read, end = delete)
        SwipedRow(by = 120.dp, start = read, end = delete)
        SwipedRow(by = (-72).dp, start = read, end = later)
        SwipedRow(by = (-120).dp, start = read, end = delete)
    }
}

internal val progressSample = PartSample("progress") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        val name = stringResource(R.string.design_sample_job)
        WorkplaceTheme(night = WorkplaceTheme.colours.isNight, calmMotion = false) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
                listOf(0f, 0.4f, 0.8f, 1f, null).forEach { WorkplaceProgress(name, it) }
            }
        }
        WorkplaceProgress(name, 0.4f)
        WorkplaceProgress(name, null)
        WorkplaceTheme(night = WorkplaceTheme.colours.isNight, calmMotion = false) {
            WorkplaceLoading(stringResource(R.string.design_sample_loading))
        }
        WorkplaceLoading(stringResource(R.string.design_sample_loading))
        WorkplaceLoading(stringResource(R.string.design_sample_loading), size = Sizes.faceLarge)
    }
}

@Composable
private fun person(look: FaceLook): Face = Face(stringResource(R.string.design_sample_designer), look)

@Composable
private fun room(): Face = Face(
    name = stringResource(R.string.design_sample_room),
    look = FaceLook(FaceShape.Square, SoftColour.Butter),
    icon = R.drawable.design_ic_groups_filled
)

@Composable
private fun crowd(): List<Face> = listOf(
    R.string.design_sample_designer to FaceLook(FaceShape.Cookie9, SoftColour.Lilac),
    R.string.design_sample_engineer to FaceLook(FaceShape.Pentagon, SoftColour.Sky),
    R.string.design_sample_writer to FaceLook(FaceShape.Clover, SoftColour.Peach),
    R.string.design_sample_lead to FaceLook(FaceShape.Arch, SoftColour.Mint),
    R.string.design_sample_room to FaceLook(FaceShape.Square, SoftColour.Butter)
).map { (name, look) -> Face(stringResource(name), look) }

@Composable
private fun SampleRow(
    unread: Boolean = false,
    selected: Boolean? = null,
    enabled: Boolean = true,
    pressed: Boolean = false,
    count: Int = 0,
    place: RowPlace = RowPlace.Plain
) {
    val source = remember { MutableInteractionSource() }
    WorkplaceListItem(
        title = stringResource(R.string.design_sample_designer),
        onClick = {},
        secondLine = stringResource(R.string.design_sample_message),
        leading = { WorkplaceFace(person(FaceLook(FaceShape.Cookie9, SoftColour.Lilac)), presence = Presence.Free) },
        trailing = {
            Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.design_sample_time))
                WorkplaceBadge(count)
            }
        },
        unread = unread,
        selected = selected,
        enabled = enabled,
        longPress = LongPress(stringResource(R.string.design_sample_hold)) {},
        place = place,
        interactionSource = source
    )
    if (pressed) {
        LaunchedEffect(source) { source.emit(PressInteraction.Press(Offset.Zero)) }
    }
}

/** A row held part way through a swipe: [by] towards the end, or towards the start when negative. */
@Composable
private fun SwipedRow(by: Dp, start: SwipeAction, end: SwipeAction) {
    val pixels = with(LocalDensity.current) { by.toPx() }
    val past = by > Sizes.swipeThreshold || by < -Sizes.swipeThreshold
    SwipeRowFrame(offset = { pixels }, hot = past, start = start, end = end, place = RowPlace.Plain) {
        WorkplaceListItem(
            title = stringResource(R.string.design_sample_engineer),
            onClick = {},
            secondLine = stringResource(R.string.design_sample_short),
            leading = { WorkplaceFace(room()) }
        )
    }
}

private const val FACES_IN_A_ROW = 6
private const val GROUP = 3
