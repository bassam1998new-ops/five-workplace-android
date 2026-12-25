package space.thefive.workplace.feature.chat.samples

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.feature.chat.Chat
import space.thefive.workplace.feature.chat.ChatKind
import space.thefive.workplace.feature.chat.ChatPerson
import space.thefive.workplace.feature.chat.ChatPicture
import space.thefive.workplace.feature.chat.ChatPreview
import space.thefive.workplace.feature.chat.ChatPreviewKind
import space.thefive.workplace.feature.chat.ChatsValues
import space.thefive.workplace.feature.chat.R

internal val sampleToday: LocalDate = LocalDate.of(2026, 11, 18)

/** The usual amount of chats, of every kind. */
@Composable
internal fun chatsSample(): ChatsValues = ChatsValues(
    me = nour().face,
    presence = Presence.Free,
    today = sampleToday,
    chats = listOf(
        channelSample("kitchen", R.string.chat_sample_channel_one, SoftColour.Lime, 10, 24).copy(
            pinned = true,
            preview = ChatPreview.Last(stringResource(R.string.chat_sample_decided), from = sam().shortName)
        ),
        Chat(
            id = "garden",
            name = stringResource(R.string.chat_sample_room),
            kind = ChatKind.Room,
            picture = ChatPicture.Mark(DesignR.drawable.design_ic_groups, SoftColour.Butter),
            preview = ChatPreview.Last(stringResource(R.string.chat_sample_started), from = lee().shortName),
            live = true
        ),
        directSample(sam(), 10, 58).copy(
            unread = 1,
            preview = ChatPreview.Last(stringResource(R.string.chat_sample_look))
        ),
        channelSample("opening", R.string.chat_sample_channel_two, SoftColour.Peach, 10, 2).copy(
            unread = 3,
            muted = true,
            preview = ChatPreview.Last(stringResource(R.string.chat_sample_lanterns), from = theo().shortName)
        ),
        Chat(
            id = "scout",
            name = scout().shortName,
            kind = ChatKind.Agent,
            picture = ChatPicture.Someone(scout().face),
            preview = ChatPreview.Last(stringResource(R.string.chat_sample_suppliers)),
            last = sampleToday.atTime(9, 40)
        ),
        directSample(lee(), 9, 48).copy(
            preview = ChatPreview.Last(stringResource(R.string.chat_sample_thanks), own = true)
        ),
        directSample(
            rana(),
            16,
            5,
            daysAgo = 1
        ).copy(preview = ChatPreview.Last(null, kind = ChatPreviewKind.VoiceNote))
    ),
    people = listOf(sam(), lee(), rana(), theo()),
    agents = listOf(dina(), scout())
)

/** Every line that can stand under a chat, and more chats than fit. */
@Composable
internal fun busyChatsSample(): ChatsValues {
    val usual = chatsSample()
    val previews = listOf(
        ChatPreview.Typing,
        ChatPreview.Draft(stringResource(R.string.chat_sample_thanks)),
        ChatPreview.Last(null, own = true, kind = ChatPreviewKind.Photo),
        ChatPreview.Last(stringResource(R.string.chat_sample_file), kind = ChatPreviewKind.File),
        ChatPreview.Last(null, kind = ChatPreviewKind.VoiceNote),
        ChatPreview.Nothing
    )
    val more = previews.mapIndexed { index, preview ->
        directSample(theo(), 8, 58 - index, daysAgo = index * 3L).copy(id = "more $index", preview = preview)
    }
    return usual.copy(
        chats =
            usual.chats + more.mapIndexed { index, chat -> chat.copy(unread = if (index == 0) 120 else 0) }
    )
}

/** Someone new: nobody else is there yet. */
@Composable
internal fun emptyChatsSample(): ChatsValues = chatsSample().copy(chats = emptyList(), people = emptyList())

@Composable
private fun channelSample(id: String, @StringRes name: Int, colour: SoftColour, hour: Int, minute: Int) = Chat(
    id = id,
    name = stringResource(name),
    kind = ChatKind.Channel,
    picture = ChatPicture.Mark(DesignR.drawable.design_ic_tag, colour),
    preview = ChatPreview.Nothing,
    last = sampleToday.atTime(hour, minute)
)

private fun directSample(person: ChatPerson, hour: Int, minute: Int, daysAgo: Long = 0) = Chat(
    id = person.id,
    name = person.face.name,
    kind = ChatKind.Direct,
    picture = ChatPicture.Someone(person.face, person.presence),
    preview = ChatPreview.Nothing,
    last = sampleToday.minusDays(daysAgo).atTime(hour, minute)
)
