package space.thefive.workplace.feature.office.samples

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.LocalTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.feature.office.OfficeAgent
import space.thefive.workplace.feature.office.OfficePerson
import space.thefive.workplace.feature.office.OfficeRoom
import space.thefive.workplace.feature.office.OfficeValues
import space.thefive.workplace.feature.office.R
import space.thefive.workplace.feature.office.RoomEvent
import space.thefive.workplace.feature.office.RoomMeeting
import space.thefive.workplace.feature.office.RoomPlan
import space.thefive.workplace.feature.office.Spot

@Composable
internal fun officeSample() = OfficeValues(
    floor = stringResource(R.string.office_sample_floor),
    now = LocalTime.of(11, 16),
    me = meSample(),
    rooms = roomsSample(),
    people = listOf(sam(), lee(), rana(), theo(), ines()),
    agents = listOf(dina(), scout())
)

/** Nobody else is in, and nothing is planned. */
@Composable
internal fun emptyOfficeSample() = OfficeValues(
    floor = stringResource(R.string.office_sample_floor),
    now = LocalTime.of(8, 5),
    me = meSample(),
    rooms = roomsSample().map { it.copy(meeting = null, today = emptyList()) },
    people = emptyList()
)

/** One person waves, another one hears a knock. */
@Composable
internal fun lookedForSample() = officeSample().copy(
    people = listOf(sam(), lee(), rana().copy(waving = true), theo().copy(knocking = true), ines())
)

@Composable
private fun roomsSample() = listOf(
    OfficeRoom(
        id = "long-table",
        name = stringResource(R.string.office_sample_long_table),
        icon = DesignR.drawable.design_ic_groups,
        colour = SoftColour.Butter,
        seats = 6,
        plan = RoomPlan(0f, 0f, 5f, 4f),
        meeting = RoomMeeting(stringResource(R.string.office_sample_tasting), LocalTime.of(11, 30)),
        today = listOf(
            RoomEvent(
                "tasting",
                stringResource(R.string.office_sample_tasting),
                LocalTime.of(11, 0),
                LocalTime.of(11, 30)
            ),
            RoomEvent(
                "lights",
                stringResource(R.string.office_sample_lights),
                LocalTime.of(14, 0),
                LocalTime.of(15, 0)
            ),
            RoomEvent(
                "plants",
                stringResource(R.string.office_sample_plants),
                LocalTime.of(16, 0),
                LocalTime.of(16, 45)
            )
        )
    ),
    OfficeRoom(
        id = "quiet",
        name = stringResource(R.string.office_sample_quiet),
        icon = DesignR.drawable.design_ic_headphones,
        colour = SoftColour.Lilac,
        seats = 4,
        plan = RoomPlan(6f, 0f, 4f, 4f)
    ),
    OfficeRoom(
        id = "kitchen",
        name = stringResource(R.string.office_sample_kitchen),
        icon = DesignR.drawable.design_ic_desk,
        colour = SoftColour.Lime,
        seats = 8,
        plan = RoomPlan(0f, 5f, 5f, 4f)
    ),
    OfficeRoom(
        id = "reception",
        name = stringResource(R.string.office_sample_reception),
        icon = DesignR.drawable.design_ic_door_front,
        colour = SoftColour.Sky,
        seats = 5,
        plan = RoomPlan(6f, 5f, 4f, 4f)
    ),
    OfficeRoom(
        id = "workshop",
        name = stringResource(R.string.office_sample_workshop),
        icon = DesignR.drawable.design_ic_computer,
        colour = SoftColour.Mint,
        seats = 6,
        plan = RoomPlan(0f, 10f, 5f, 4f)
    ),
    OfficeRoom(
        id = "sofas",
        name = stringResource(R.string.office_sample_sofas),
        icon = DesignR.drawable.design_ic_weekend,
        colour = SoftColour.Peach,
        seats = 8,
        plan = RoomPlan(6f, 10f, 4f, 4f)
    ),
    OfficeRoom(
        id = "terrace",
        name = stringResource(R.string.office_sample_terrace),
        icon = DesignR.drawable.design_ic_local_florist,
        colour = SoftColour.Mint,
        seats = 12,
        plan = RoomPlan(0f, 15f, 10f, 3f, walled = false)
    )
)

@Composable
private fun meSample() = personSample(
    id = "nour",
    name = R.string.office_sample_nour,
    shortName = R.string.office_sample_nour_short,
    look = FaceLook(FaceShape.Sunny, SoftColour.Butter),
    presence = Presence.Free,
    about = R.string.office_sample_about_me
).copy(room = "reception", spot = Spot(7.4f, 7.4f))

@Composable
private fun sam() = personSample(
    id = "sam",
    name = R.string.office_sample_sam,
    shortName = R.string.office_sample_sam_short,
    look = FaceLook(FaceShape.Clover, SoftColour.Lilac),
    presence = Presence.Busy,
    about = R.string.office_sample_about_sam
).copy(room = "long-table", spot = Spot(1.6f, 2.6f), inMeeting = true)

@Composable
private fun lee() = personSample(
    id = "lee",
    name = R.string.office_sample_lee,
    shortName = R.string.office_sample_lee_short,
    look = FaceLook(FaceShape.Pentagon, SoftColour.Sky),
    presence = Presence.Busy,
    about = R.string.office_sample_about_lee
).copy(room = "long-table", spot = Spot(3.6f, 2.2f), inMeeting = true)

@Composable
private fun rana() = personSample(
    id = "rana",
    name = R.string.office_sample_rana,
    shortName = R.string.office_sample_rana_short,
    look = FaceLook(FaceShape.Cookie4, SoftColour.Peach),
    presence = Presence.Free,
    about = R.string.office_sample_about_rana
).copy(room = "kitchen", spot = Spot(2.4f, 7.6f), openTasks = 3)

@Composable
private fun theo() = personSample(
    id = "theo",
    name = R.string.office_sample_theo,
    shortName = R.string.office_sample_theo_short,
    look = FaceLook(FaceShape.Cookie9, SoftColour.Mint),
    presence = Presence.Focusing,
    about = R.string.office_sample_about_theo
).copy(room = "quiet", spot = Spot(8f, 2.6f), openTasks = 1)

@Composable
private fun ines() = personSample(
    id = "ines",
    name = R.string.office_sample_ines,
    shortName = R.string.office_sample_ines_short,
    look = FaceLook(FaceShape.Cookie6, SoftColour.Cloud),
    presence = Presence.Out,
    about = R.string.office_sample_about_ines
)

@Composable
private fun dina() =
    agentSample("dina", R.string.office_sample_dina, FaceLook(FaceShape.Cookie7, SoftColour.Lilac), Spot(9f, 6.8f))

@Composable
private fun scout() = agentSample(
    "scout",
    R.string.office_sample_scout,
    FaceLook(FaceShape.Cookie6, SoftColour.Lime),
    Spot(2.6f, 12.6f)
).copy(needsMe = true)

@Composable
private fun personSample(
    id: String,
    @StringRes name: Int,
    @StringRes shortName: Int,
    look: FaceLook,
    presence: Presence,
    @StringRes about: Int
) = OfficePerson(
    id = id,
    shortName = stringResource(shortName),
    face = Face(stringResource(name), look),
    presence = presence,
    about = stringResource(about)
)

@Composable
private fun agentSample(id: String, @StringRes name: Int, look: FaceLook, spot: Spot): OfficeAgent {
    val called = stringResource(name)
    return OfficeAgent(id, called, Face(called, look, icon = DesignR.drawable.design_ic_smart_toy), spot)
}
