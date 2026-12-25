package space.thefive.workplace.feature.chat

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import java.time.LocalDate
import java.time.LocalDateTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceTile

enum class ChatKind { Room, Channel, Direct, Agent }

/** What stands for a chat: the face of who it is with, or the mark of a channel or a room. */
@Immutable
sealed interface ChatPicture {
    data class Someone(val face: Face, val presence: Presence? = null) : ChatPicture

    data class Mark(@param:DrawableRes val icon: Int, val colour: SoftColour) : ChatPicture
}

/** What a message is when it has no words. */
enum class ChatPreviewKind { Words, Photo, File, VoiceNote }

/** The line under a chat. */
@Immutable
sealed interface ChatPreview {
    data object Nothing : ChatPreview

    data object Typing : ChatPreview

    data class Draft(val text: String) : ChatPreview

    /**
     * @param from who wrote it, where that is not clear from the chat itself.
     * @param text the words, or the name of the file.
     */
    data class Last(
        val text: String?,
        val from: String? = null,
        val own: Boolean = false,
        val kind: ChatPreviewKind = ChatPreviewKind.Words
    ) : ChatPreview
}

@Immutable
data class Chat(
    val id: String,
    val name: String,
    val kind: ChatKind,
    val picture: ChatPicture,
    val preview: ChatPreview,
    val last: LocalDateTime? = null,
    val unread: Int = 0,
    val pinned: Boolean = false,
    val muted: Boolean = false,
    /** People are meeting in it right now. */
    val live: Boolean = false
)

@Immutable
data class ChatPerson(
    val id: String,
    val shortName: String,
    val face: Face,
    val presence: Presence? = null,
    val job: String? = null
)

/** @param chats in the order they show in; the pinned ones come before the others. */
@Immutable
data class ChatsValues(
    val me: Face,
    val presence: Presence,
    val today: LocalDate,
    val chats: List<Chat>,
    val people: List<ChatPerson>,
    val agents: List<ChatPerson>
)

/** What the person did in the list of chats. The page itself changes nothing. */
sealed interface ChatsAction {
    data object Refresh : ChatsAction

    data object Search : ChatsAction

    data object OpenAccount : ChatsAction

    data class Open(val id: String) : ChatsAction

    data class MarkRead(val ids: Set<String>, val read: Boolean) : ChatsAction

    data class Pin(val ids: Set<String>, val pinned: Boolean) : ChatsAction

    data class Mute(val ids: Set<String>, val muted: Boolean) : ChatsAction

    data class Archive(val ids: Set<String>) : ChatsAction

    /** Opens the chat with a person or an agent, new or not. */
    data class ChatWith(val id: String) : ChatsAction

    data class MakeChannel(val name: String, val people: Set<String>) : ChatsAction
}

/** The mark or face of a chat, as large as the row or bar it stands in. */
@Composable
internal fun ChatPictureOf(picture: ChatPicture, kind: ChatKind, size: Dp, modifier: Modifier = Modifier) {
    when (picture) {
        is ChatPicture.Someone -> WorkplaceFace(picture.face, modifier, size, picture.presence)

        is ChatPicture.Mark -> WorkplaceTile(
            icon = picture.icon,
            colour = picture.colour,
            modifier = modifier,
            shape = if (kind == ChatKind.Room) FaceShape.Cookie4 else FaceShape.Circle,
            size = size
        )
    }
}
