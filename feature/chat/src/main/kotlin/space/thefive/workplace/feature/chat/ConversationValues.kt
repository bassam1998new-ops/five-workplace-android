package space.thefive.workplace.feature.chat

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.painter.Painter
import java.time.LocalDate
import java.time.LocalDateTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.VoiceAction
import space.thefive.workplace.core.design.VoiceRecording
import space.thefive.workplace.core.design.WorkplaceDelivery
import space.thefive.workplace.core.design.WorkplaceQuote

@Immutable
data class MessageFile(val name: String, val details: String)

/**
 * @param levels how loud it is, from 0 to 1.
 * @param words what is said in it, once it was asked for.
 */
@Immutable
data class VoiceNote(val seconds: Long, val levels: List<Float>, val words: String? = null)

/** A message everyone has to confirm. */
@Immutable
data class MustRead(val confirmed: Int, val people: Int, val byMe: Boolean = false)

/** What an agent did or is doing, to be opened from its message. */
@Immutable
data class AgentWork(val id: String, val ready: Boolean)

@Immutable
data class MessageReaction(val emoji: String, val count: Int, val mine: Boolean = false)

@Immutable
data class Replies(val count: Int, val faces: List<Face>)

@Immutable
data class Message(
    val id: String,
    val from: ChatPerson,
    val sentAt: LocalDateTime,
    val own: Boolean = false,
    val text: String? = null,
    val mentions: List<String> = emptyList(),
    val answers: WorkplaceQuote? = null,
    val photo: Painter? = null,
    val file: MessageFile? = null,
    val voice: VoiceNote? = null,
    val mustRead: MustRead? = null,
    /** It says something that was decided: false until it is kept as a decision, null for any other message. */
    val decisionSaved: Boolean? = null,
    val work: AgentWork? = null,
    val onlyForMe: Boolean = false,
    val reactions: List<MessageReaction> = emptyList(),
    val replies: Replies? = null,
    val delivery: WorkplaceDelivery = WorkplaceDelivery.Sent
)

/** The voice note that plays right now, and the share of it that was heard. */
@Immutable
data class Playing(val messageId: String, val share: Float)

/**
 * What is written and said at the lower edge.
 *
 * @param mentionable who can be spoken to with an @.
 */
@Immutable
data class Writing(
    val draft: String = "",
    val recording: VoiceRecording? = null,
    val mentionable: List<ChatPerson> = emptyList(),
    /** The name that brings Dina in, where she can be asked. */
    val dina: ChatPerson? = null
)

/**
 * @param about the line under the name: what the person does right now, or what the agent is for.
 * @param messages oldest first.
 * @param firstNew the first message the person had not seen when the chat was opened.
 * @param members the people shown for a channel; there can be more of them, see [peopleCount].
 */
@Immutable
data class ConversationValues(
    val name: String,
    val kind: ChatKind,
    val picture: ChatPicture,
    val today: LocalDate,
    val messages: List<Message>,
    val about: String? = null,
    val peopleCount: Int = 0,
    val members: List<ChatPerson> = emptyList(),
    val muted: Boolean = false,
    val pinned: Boolean = false,
    val firstNew: String? = null,
    val typing: ChatPerson? = null,
    val mayCatchUp: Boolean = false,
    val playing: Playing? = null,
    val writing: Writing = Writing()
)

/** One message and what was answered to it, oldest first. */
@Immutable
data class RepliesValues(
    val chat: String,
    val today: LocalDate,
    val message: Message,
    val replies: List<Message>,
    val playing: Playing? = null,
    val writing: Writing = Writing()
)

/** What the person did in a chat or a thread. The page itself changes nothing. */
sealed interface ConversationAction {
    data object Back : ConversationAction

    /** The person, agent or room the chat is with. */
    data object OpenDetails : ConversationAction

    data class OpenPerson(val id: String) : ConversationAction

    data class Call(val video: Boolean) : ConversationAction

    data class Mute(val muted: Boolean) : ConversationAction

    data class Pin(val pinned: Boolean) : ConversationAction

    /** @param answers the id of the message this one answers. */
    data class Send(val text: String, val answers: String? = null) : ConversationAction

    data class KeepDraft(val text: String) : ConversationAction

    data class Voice(val action: VoiceAction) : ConversationAction

    data object CatchMeUp : ConversationAction

    data object TakePhoto : ConversationAction

    data object AddPhotos : ConversationAction

    data object AddFile : ConversationAction

    data object AddTask : ConversationAction

    data object SayWhereIAm : ConversationAction
}

/** What the person did with one message. */
sealed interface MessageAction : ConversationAction {
    val id: String

    data class React(override val id: String, val emoji: String) : MessageAction

    data class OpenReplies(override val id: String) : MessageAction

    data class MakeTask(override val id: String) : MessageAction

    data class Copy(override val id: String) : MessageAction

    data class Share(override val id: String) : MessageAction

    data class Delete(override val id: String) : MessageAction

    data class SendAgain(override val id: String) : MessageAction

    data class OpenPhoto(override val id: String) : MessageAction

    data class OpenFile(override val id: String) : MessageAction

    data class Play(override val id: String, val play: Boolean) : MessageAction

    data class WriteOutVoice(override val id: String) : MessageAction

    data class Confirm(override val id: String) : MessageAction

    data class SaveDecision(override val id: String) : MessageAction

    data class OpenWork(override val id: String, val work: String) : MessageAction
}
