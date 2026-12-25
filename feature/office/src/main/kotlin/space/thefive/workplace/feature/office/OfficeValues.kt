package space.thefive.workplace.feature.office

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import java.time.LocalTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.SoftColour

/** A place on the floor, in steps from its far left corner. */
@Immutable
data class Spot(val x: Float, val y: Float)

/**
 * The part of the floor a room takes.
 *
 * @param walled is false for a place without walls, such as a garden.
 */
@Immutable
data class RoomPlan(val x: Float, val y: Float, val width: Float, val depth: Float, val walled: Boolean = true) {
    val middle: Spot get() = Spot(x + width / 2, y + depth / 2)
}

@Immutable
data class RoomEvent(val id: String, val title: String, val start: LocalTime, val end: LocalTime)

/** What people are meeting about in a room right now. */
@Immutable
data class RoomMeeting(val title: String, val until: LocalTime)

/** @param today what is planned in the room today, in order. */
@Immutable
data class OfficeRoom(
    val id: String,
    val name: String,
    @param:DrawableRes val icon: Int,
    val colour: SoftColour,
    val seats: Int,
    val plan: RoomPlan,
    val meeting: RoomMeeting? = null,
    val today: List<RoomEvent> = emptyList()
)

/**
 * @param about what the person does right now, in a few words.
 * @param room is null for someone who is not in the office.
 * @param openTasks is null when the person who looks may not see it.
 */
@Immutable
data class OfficePerson(
    val id: String,
    val shortName: String,
    val face: Face,
    val presence: Presence,
    val about: String,
    val room: String? = null,
    val spot: Spot? = null,
    val inMeeting: Boolean = false,
    /** Waved to this person a moment ago. */
    val waving: Boolean = false,
    /** This person knocked there and waits for an answer. */
    val knocking: Boolean = false,
    val openTasks: Int? = null
)

/** @param needsMe the agent cannot go on without the person who looks. */
@Immutable
data class OfficeAgent(val id: String, val name: String, val face: Face, val spot: Spot, val needsMe: Boolean = false)

/** @param people everyone else, also those who are not in. */
@Immutable
data class OfficeValues(
    val floor: String,
    val now: LocalTime,
    val me: OfficePerson,
    val rooms: List<OfficeRoom>,
    val people: List<OfficePerson>,
    val agents: List<OfficeAgent> = emptyList()
) {
    /** Everyone who is in the office, the person who looks last. */
    val everyoneIn: List<OfficePerson> get() = people.filter { it.room != null } + me

    fun peopleIn(room: String): List<OfficePerson> = everyoneIn.filter { it.room == room }

    /** Those who can be met first: room by room, and at the end those who are not in. */
    val peopleInOrder: List<OfficePerson>
        get() = people.sortedBy { person ->
            rooms.indexOfFirst { it.id == person.room }.takeIf { it >= 0 } ?: Int.MAX_VALUE
        }
}

/** What the person did on the page. The page itself changes nothing. */
sealed interface OfficeAction {
    data object OpenAccount : OfficeAction

    data class WalkToRoom(val id: String) : OfficeAction

    data class JoinMeeting(val room: String) : OfficeAction

    data class WalkToPerson(val id: String) : OfficeAction

    data class Knock(val id: String) : OfficeAction

    data class Wave(val id: String) : OfficeAction

    data class Message(val id: String) : OfficeAction

    data class Call(val id: String) : OfficeAction

    data class OpenTasks(val person: String) : OfficeAction

    data class OpenAgent(val id: String) : OfficeAction

    data class OpenEvent(val id: String) : OfficeAction

    /** Writes to everyone, as long as nobody else is in. */
    data object SayHello : OfficeAction
}
