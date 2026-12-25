package space.thefive.workplace.feature.office

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonGroup
import space.thefive.workplace.core.design.WorkplaceChoice
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceFaceStack
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceIconButtonKind
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.timeText
import space.thefive.workplace.core.shell.AccountButton
import space.thefive.workplace.core.shell.OfflineSign
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.TabPage

internal enum class OfficeSection(@param:StringRes val title: Int) {
    People(R.string.office_people),
    Rooms(R.string.office_rooms)
}

/** The person or the room whose sheet is open. */
internal sealed interface OfficeDetail {
    data class Person(val id: String) : OfficeDetail

    data class Room(val id: String) : OfficeDetail
}

/** Where the person is on the page; none of it leaves the phone. */
@Stable
internal class OfficePlace(
    section: OfficeSection = OfficeSection.People,
    stop: SheetStop = SheetStop.Middle,
    detail: OfficeDetail? = null
) {
    var section by mutableStateOf(section)
    var detail by mutableStateOf(detail)
    val sheet = StopSheetState(stop)

    companion object {
        val Saver: Saver<OfficePlace, Any> = listSaver(
            save = { listOf(it.section.name, it.sheet.stop.name) },
            restore = { (section, stop) -> OfficePlace(OfficeSection.valueOf(section), SheetStop.valueOf(stop)) }
        )
    }
}

/** The office from above, with everyone who is in, under a sheet of its people and rooms. */
@Composable
fun OfficePage(state: PageState<OfficeValues>, onAction: (OfficeAction) -> Unit, modifier: Modifier = Modifier) {
    OfficePage(state, onAction, rememberSaveable(saver = OfficePlace.Saver) { OfficePlace() }, modifier)
}

@Composable
internal fun OfficePage(
    state: PageState<OfficeValues>,
    onAction: (OfficeAction) -> Unit,
    place: OfficePlace,
    modifier: Modifier = Modifier
) {
    if (state is PageState.Ready) {
        Office(state.value, place, onAction, modifier)
        Details(state.value, place, onAction)
    } else {
        TabPage(title = stringResource(R.string.office_title), modifier = modifier) { padding ->
            PageContent(state, padding) {}
        }
    }
}

@Composable
private fun Office(values: OfficeValues, place: OfficePlace, onAction: (OfficeAction) -> Unit, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    val map = rememberMapState()
    Box(modifier.fillMaxSize().background(SoftColour.Sky.background)) {
        FloorMap(
            values = values,
            map = map,
            onRoom = { place.detail = OfficeDetail.Room(it) },
            onPerson = { place.detail = OfficeDetail.Person(it) },
            onMe = { onAction(OfficeAction.OpenAccount) },
            onAgent = { onAction(OfficeAction.OpenAgent(it)) },
            modifier = Modifier.fillMaxSize()
        )
        Column(Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloorPill(values) {
                    place.section = OfficeSection.Rooms
                    scope.launch { place.sheet.moveTo(SheetStop.High) }
                }
                OfflineSign()
                Spacer(Modifier.weight(1f))
                AccountButton(values.me.face, values.me.presence, { onAction(OfficeAction.OpenAccount) })
            }
            StopSheet(
                state = place.sheet,
                modifier = Modifier.weight(1f),
                header = {
                    WorkplaceButtonGroup(
                        choices = OfficeSection.entries.map { WorkplaceChoice(stringResource(it.title)) },
                        chosen = place.section.ordinal,
                        onChoose = {
                            place.section = OfficeSection.entries[it]
                            if (place.sheet.stop == SheetStop.Low) scope.launch { place.sheet.moveTo(SheetStop.Middle) }
                        },
                        modifier = Modifier.padding(horizontal = Spacing.page)
                    )
                },
                behind = {
                    FindMeButton(
                        onClick = { scope.launch { map.findMe() } },
                        modifier = Modifier.align(Alignment.TopEnd).padding(horizontal = Spacing.medium)
                    )
                }
            ) { padding ->
                key(place.section) {
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
                        when (place.section) {
                            OfficeSection.People -> people(values, place, onAction)
                            OfficeSection.Rooms -> rooms(values, place)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloorPill(values: OfficeValues, onClick: () -> Unit) {
    val count = values.everyoneIn.size
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Corners.bubble),
        color = WorkplaceTheme.colours.page,
        contentColor = WorkplaceTheme.colours.text,
        shadowElevation = Spacing.hair
    ) {
        Row(
            modifier = Modifier.heightIn(min = Sizes.choice).padding(horizontal = Spacing.large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(DesignR.drawable.design_ic_map),
                contentDescription = null,
                Modifier.size(Sizes.iconSmall)
            )
            Text(values.floor, style = MaterialTheme.typography.titleMedium)
            Text(
                text = pluralStringResource(R.plurals.office_in, count, numberText(count)),
                color = WorkplaceTheme.colours.textQuiet,
                style = MaterialTheme.typography.labelMediumEmphasized
            )
        }
    }
}

@Composable
private fun FindMeButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = WorkplaceTheme.colours.page,
        contentColor = WorkplaceTheme.colours.text,
        shadowElevation = Spacing.hair
    ) {
        WorkplaceIconButton(DesignR.drawable.design_ic_my_location, stringResource(R.string.office_find_me), onClick)
    }
}

private fun LazyListScope.people(values: OfficeValues, place: OfficePlace, onAction: (OfficeAction) -> Unit) {
    if (values.people.isEmpty()) {
        item(key = "nobody") {
            WorkplaceEmpty(
                title = stringResource(R.string.office_nobody),
                modifier = Modifier.fillMaxWidth(),
                scrolls = false,
                picture = { PagePicture(DesignR.drawable.design_ic_groups, colour = SoftColour.Mint) },
                action = {
                    WorkplaceButton(stringResource(R.string.office_say_hello), { onAction(OfficeAction.SayHello) })
                }
            )
        }
    }
    items(values.peopleInOrder, key = { "person ${it.id}" }) { person ->
        WorkplaceListItem(
            title = person.face.name,
            onClick = { place.detail = OfficeDetail.Person(person.id) },
            modifier = Modifier.animateItem(),
            secondLine = person.about,
            leading = { WorkplaceFace(person.face, size = Sizes.face, presence = person.presence) },
            trailing = quickAction(person)?.let { quick ->
                {
                    WorkplaceIconButton(
                        icon = quick.icon,
                        name = stringResource(quick.title),
                        onClick = { onAction(quick.action(person.id)) },
                        kind = WorkplaceIconButtonKind.Filled
                    )
                }
            }
        )
    }
}

private fun LazyListScope.rooms(values: OfficeValues, place: OfficePlace) {
    items(values.rooms, key = { "room ${it.id}" }) { room ->
        val people = values.peopleIn(room.id)
        val meeting = room.meeting
        WorkplaceListItem(
            title = room.name,
            onClick = { place.detail = OfficeDetail.Room(room.id) },
            modifier = Modifier.animateItem(),
            secondLine = when {
                meeting != null -> stringResource(R.string.office_meeting_until, meeting.title, timeText(meeting.until))
                people.isEmpty() -> stringResource(R.string.office_free)
                else -> stringResource(R.string.office_of_seats, numberText(people.size), numberText(room.seats))
            },
            leading = { WorkplaceTile(room.icon, room.colour, size = Sizes.face) },
            trailing = if (people.isEmpty()) {
                null
            } else {
                { WorkplaceFaceStack(people.map { it.face }, size = Sizes.faceTiny) }
            }
        )
    }
}

/** What can be done with a person: all of it in their sheet, the most fitting one in the list. */
internal enum class Contact(
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
    val action: (String) -> OfficeAction
) {
    WalkOver(R.string.office_walk_over, DesignR.drawable.design_ic_directions_walk, OfficeAction::WalkToPerson),
    Knock(R.string.office_knock, DesignR.drawable.design_ic_door_front, OfficeAction::Knock),
    Wave(R.string.office_wave, DesignR.drawable.design_ic_waving_hand, OfficeAction::Wave),
    Message(R.string.office_message, DesignR.drawable.design_ic_chat_bubble, OfficeAction::Message),
    Call(R.string.office_call, DesignR.drawable.design_ic_call, OfficeAction::Call)
}

/** A person who is busy alone is not disturbed; one in a meeting can be joined there. */
internal fun quickAction(person: OfficePerson): Contact? = when {
    person.room == null -> null
    person.inMeeting -> Contact.WalkOver
    person.presence == Presence.Free -> Contact.Wave
    else -> Contact.Message
}

@Composable
private fun Details(values: OfficeValues, place: OfficePlace, onAction: (OfficeAction) -> Unit) {
    val detail = place.detail
    val close = { place.detail = null }
    val person = values.people.find { it.id == (detail as? OfficeDetail.Person)?.id }
    val room = values.rooms.find { it.id == (detail as? OfficeDetail.Room)?.id }
    PersonSheet(person, onClose = close, onAction = onAction)
    RoomSheet(
        room = room,
        values = values,
        onClose = close,
        onPerson = { place.detail = OfficeDetail.Person(it) },
        onAction = onAction
    )
}
