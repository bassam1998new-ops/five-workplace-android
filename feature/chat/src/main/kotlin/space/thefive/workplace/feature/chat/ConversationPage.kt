package space.thefive.workplace.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import java.time.LocalDate
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceBubbleRun
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTypingBubble
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.shortenedText
import space.thefive.workplace.core.shell.BarHeader
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageState

internal enum class ConversationOverlay { Attach, Channel }

/** What the person is doing on the page; only the draft leaves the phone. */
@Stable
internal class ConversationPlace(
    answering: Message? = null,
    overlay: ConversationOverlay? = null,
    menu: String? = null
) {
    var answering by mutableStateOf(answering)
    var overlay by mutableStateOf(overlay)

    /** The message whose menu is open. */
    var menu by mutableStateOf(menu)

    /** Dina was chosen, and is to be spoken to in the message. */
    var askDina by mutableStateOf(false)
}

/** One chat: with a person, with an agent, in a channel or in a room. */
@Composable
fun ConversationPage(
    state: PageState<ConversationValues>,
    onAction: (ConversationAction) -> Unit,
    modifier: Modifier = Modifier
) {
    ConversationPage(state, onAction, remember { ConversationPlace() }, modifier)
}

@Composable
internal fun ConversationPage(
    state: PageState<ConversationValues>,
    onAction: (ConversationAction) -> Unit,
    place: ConversationPlace,
    modifier: Modifier = Modifier
) {
    val values = (state as? PageState.Ready)?.value
    InnerPage(
        title = "",
        onBack = { onAction(ConversationAction.Back) },
        modifier = modifier,
        header = {
            if (values != null) {
                ConversationHeader(values) {
                    if (values.kind == ChatKind.Channel) {
                        place.overlay = ConversationOverlay.Channel
                    } else {
                        onAction(ConversationAction.OpenDetails)
                    }
                }
            }
        },
        tools = { if (values != null && values.kind != ChatKind.Agent) CallTools(onAction) },
        bottom = {
            if (values != null) MessageComposer(values.writing, writeTo(values), place, onAction)
        }
    ) { padding ->
        PageContent(state, padding) { chat, inner ->
            if (chat.messages.isEmpty() && chat.typing == null) {
                WorkplaceEmpty(
                    title = stringResource(R.string.chat_say_hello),
                    modifier = Modifier.padding(inner).fillMaxSize(),
                    picture = { PagePicture(DesignR.drawable.design_ic_waving_hand, colour = SoftColour.Lilac) }
                )
            } else {
                Messages(chat, place, onAction, inner)
            }
        }
    }
    if (values != null) {
        AttachMenu(values.writing, place, onAction)
        ChannelSheet(
            open = place.overlay == ConversationOverlay.Channel,
            values = values,
            onClose = { place.overlay = null },
            onAction = onAction
        )
    }
}

@Composable
private fun writeTo(values: ConversationValues): String = when (values.kind) {
    ChatKind.Channel -> stringResource(R.string.chat_message_channel, values.name)
    else -> stringResource(R.string.chat_message_to, values.name)
}

@Composable
private fun ConversationHeader(values: ConversationValues, onOpen: () -> Unit) {
    BarHeader(
        title = values.name,
        line = when (values.kind) {
            ChatKind.Channel -> peopleText(values.peopleCount)
            ChatKind.Room -> stringResource(R.string.chat_room)
            ChatKind.Direct, ChatKind.Agent -> values.about
        },
        picture = { ChatPictureOf(values.picture, values.kind, Sizes.iconButton) },
        onOpen = onOpen
    )
}

@Composable
internal fun peopleText(count: Int): String = pluralStringResource(R.plurals.chat_people, count, numberText(count))

@Composable
private fun CallTools(onAction: (ConversationAction) -> Unit) {
    WorkplaceIconButton(
        icon = DesignR.drawable.design_ic_call,
        name = stringResource(R.string.chat_call),
        onClick = { onAction(ConversationAction.Call(video = false)) }
    )
    WorkplaceIconButton(
        icon = DesignR.drawable.design_ic_videocam,
        name = stringResource(R.string.chat_video_call),
        onClick = { onAction(ConversationAction.Call(video = true)) }
    )
}

/** What stands over a message, to say where a part of the chat begins. */
private sealed interface Divider {
    data object New : Divider

    data class Day(val day: LocalDate) : Divider
}

private fun dividerBefore(message: Message, before: Message?, firstNew: String?): Divider? = when {
    message.id == firstNew -> Divider.New
    before?.sentAt?.toLocalDate() == message.sentAt.toLocalDate() -> null
    else -> Divider.Day(message.sentAt.toLocalDate())
}

@Composable
private fun Messages(
    values: ConversationValues,
    place: ConversationPlace,
    onAction: (ConversationAction) -> Unit,
    padding: PaddingValues
) {
    val list = rememberLazyListState()
    val newest = values.messages.lastOrNull()
    FollowNewest(list, newest, values.typing != null)
    val grouped = values.kind == ChatKind.Channel || values.kind == ChatKind.Room
    val messages = values.messages
    PageList(padding = padding, list = list, spacing = Spacing.none, fromEnd = true) {
        item(key = "end") { Spacer(Modifier.height(Spacing.small)) }
        if (values.mayCatchUp) {
            item(key = "catch up") {
                CatchUpChip(values.writing.dina, { onAction(ConversationAction.CatchMeUp) }, Modifier.animateItem())
            }
        }
        val typing = values.typing
        if (typing != null) {
            item(key = "typing") {
                WorkplaceTypingBubble(
                    name = typing.shortName,
                    modifier = Modifier.padding(horizontal = Spacing.medium).animateItem()
                ) { WorkplaceFace(typing.face, size = Sizes.faceSmall) }
            }
        }
        for (index in messages.indices.reversed()) {
            val message = messages[index]
            val before = messages.getOrNull(index - 1)
            val after = messages.getOrNull(index + 1)
            val divider = dividerBefore(message, before, values.firstNew)
            val follows = before != null && message.follows(before)
            val goesOn = after != null && after.follows(message)
            item(key = "message ${message.id}") {
                MessageRow(
                    message = message,
                    run = runOf(follows, goesOn),
                    showsSender = grouped && !follows && !message.own,
                    playing = values.playing,
                    place = place,
                    onAction = onAction,
                    modifier = Modifier.animateItem()
                )
            }
            if (divider != null) {
                item(key = "divider ${message.id}") {
                    DividerText(
                        text = when (divider) {
                            Divider.New -> stringResource(R.string.chat_new_messages)
                            is Divider.Day -> dayText(divider.day, values.today)
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

/** Sent by the same person on the same day, so it hangs together with the one before it. */
private fun Message.follows(before: Message): Boolean =
    from.id == before.from.id && sentAt.toLocalDate() == before.sentAt.toLocalDate()

/** Shows a new message when the person wrote it or is reading the end; otherwise leaves them where they are. */
@Composable
internal fun FollowNewest(list: LazyListState, newest: Message?, typing: Boolean) {
    LaunchedEffect(newest?.id, typing) {
        if (newest?.own == true || list.firstVisibleItemIndex <= NEAR_END) list.animateScrollToItem(0)
    }
}

internal fun runOf(follows: Boolean, goesOn: Boolean): WorkplaceBubbleRun = when {
    follows && goesOn -> WorkplaceBubbleRun.Middle
    follows -> WorkplaceBubbleRun.Last
    goesOn -> WorkplaceBubbleRun.First
    else -> WorkplaceBubbleRun.Only
}

@Composable
internal fun DividerText(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().padding(top = Spacing.large, bottom = Spacing.tiny),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            modifier = Modifier
                .background(WorkplaceTheme.colours.bar, RoundedCornerShape(Corners.small))
                .padding(horizontal = Spacing.medium, vertical = Spacing.tiny)
                .semantics { heading() },
            color = WorkplaceTheme.colours.textQuiet,
            style = MaterialTheme.typography.labelSmallEmphasized
        )
    }
}

@Composable
private fun CatchUpChip(dina: ChatPerson?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(top = Spacing.medium), contentAlignment = Alignment.Center) {
        WorkplaceChip(
            text = stringResource(R.string.chat_catch_me_up),
            onClick = onClick,
            mark = dina?.let { ChipMark(face = it.face) }
        )
    }
}

/** The end, the typing dots and the newest message. */
private const val NEAR_END = 3
