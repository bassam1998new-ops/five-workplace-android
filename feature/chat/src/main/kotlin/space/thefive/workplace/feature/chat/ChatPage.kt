package space.thefive.workplace.feature.chat

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.shell.AccountButton
import space.thefive.workplace.core.shell.MainAction
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageRefresh
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.PageTitle
import space.thefive.workplace.core.shell.SelectionBar
import space.thefive.workplace.core.shell.TabPage

internal enum class ChatFilter(@param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    All(R.string.chat_all, DesignR.drawable.design_ic_forum),
    Unread(R.string.chat_unread, DesignR.drawable.design_ic_mark_chat_unread),
    Rooms(R.string.chat_rooms, DesignR.drawable.design_ic_door_front),
    Channels(R.string.chat_channels, DesignR.drawable.design_ic_tag),
    Direct(R.string.chat_direct, DesignR.drawable.design_ic_person),
    Agents(R.string.chat_agents, DesignR.drawable.design_ic_smart_toy);

    fun shows(chat: Chat): Boolean = when (this) {
        All -> true
        Unread -> chat.unread > 0
        Rooms -> chat.kind == ChatKind.Room
        Channels -> chat.kind == ChatKind.Channel
        Direct -> chat.kind == ChatKind.Direct
        Agents -> chat.kind == ChatKind.Agent
    }
}

internal enum class ChatOverlay { NewChat, NewChannel }

/** Where the person is on the page; none of it leaves the phone. */
@Stable
internal class ChatPlace(
    filter: ChatFilter = ChatFilter.All,
    selected: Set<String> = emptySet(),
    overlay: ChatOverlay? = null
) {
    var filter by mutableStateOf(filter)
    var selected by mutableStateOf(selected)
    var overlay by mutableStateOf(overlay)

    fun toggle(id: String) {
        selected = if (id in selected) selected - id else selected + id
    }

    companion object {
        val Saver: Saver<ChatPlace, String> = Saver({ it.filter.name }, { ChatPlace(ChatFilter.valueOf(it)) })
    }
}

/** Every chat of the person. */
@Composable
fun ChatPage(state: PageState<ChatsValues>, onAction: (ChatsAction) -> Unit, modifier: Modifier = Modifier) {
    ChatPage(state, onAction, rememberSaveable(saver = ChatPlace.Saver) { ChatPlace() }, modifier)
}

@Composable
internal fun ChatPage(
    state: PageState<ChatsValues>,
    onAction: (ChatsAction) -> Unit,
    place: ChatPlace,
    modifier: Modifier = Modifier
) {
    val ready = state as? PageState.Ready
    val values = ready?.value
    // One that was archived elsewhere in the meantime is no longer selected.
    val selected = values?.chats.orEmpty().filter { it.id in place.selected }
    TabPage(
        title = stringResource(R.string.chat_title),
        modifier = modifier,
        largeTitle = true,
        action = if (values == null || selected.isNotEmpty()) {
            null
        } else {
            MainAction(
                text = stringResource(R.string.chat_new),
                icon = DesignR.drawable.design_ic_edit_square,
                onClick = { place.overlay = ChatOverlay.NewChat }
            )
        },
        tools = {
            if (values != null) {
                WorkplaceIconButton(
                    icon = DesignR.drawable.design_ic_search,
                    name = stringResource(R.string.chat_search),
                    onClick = { onAction(ChatsAction.Search) }
                )
                AccountButton(values.me, values.presence, { onAction(ChatsAction.OpenAccount) })
            }
        },
        selection = if (selected.isEmpty()) {
            null
        } else {
            { SelectionTools(selected, place, onAction) }
        }
    ) { padding ->
        PageContent(state, padding) { chats, inner ->
            val refresh = PageRefresh(ready?.refreshing == true) { onAction(ChatsAction.Refresh) }
            ChatList(chats, selected.map { it.id }.toSet(), place, onAction, inner, refresh)
        }
    }
    if (values != null) {
        NewChatSheet(
            open = place.overlay == ChatOverlay.NewChat,
            values = values,
            onClose = { place.overlay = null },
            onChatWith = { onAction(ChatsAction.ChatWith(it)) },
            onNewChannel = { place.overlay = ChatOverlay.NewChannel }
        )
        NewChannelSheet(
            open = place.overlay == ChatOverlay.NewChannel,
            people = values.people,
            onClose = { place.overlay = null },
            onMake = { name, people -> onAction(ChatsAction.MakeChannel(name, people)) }
        )
    }
}

/** What all the selected chats already are is taken back; otherwise all of them become it. */
@Composable
private fun SelectionTools(selected: List<Chat>, place: ChatPlace, onAction: (ChatsAction) -> Unit) {
    val ids = selected.map { it.id }.toSet()
    val pin = !selected.all { it.pinned }
    val mute = !selected.all { it.muted }

    fun act(action: ChatsAction) {
        place.selected = emptySet()
        onAction(action)
    }
    SelectionBar(selected.size, onClose = { place.selected = emptySet() }) {
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_push_pin,
            name = stringResource(if (pin) R.string.chat_pin else R.string.chat_unpin),
            onClick = { act(ChatsAction.Pin(ids, pin)) }
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_notifications_off,
            name = stringResource(if (mute) R.string.chat_mute else R.string.chat_unmute),
            onClick = { act(ChatsAction.Mute(ids, mute)) }
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_mark_chat_unread,
            name = stringResource(R.string.chat_mark_unread),
            onClick = { act(ChatsAction.MarkRead(ids, read = false)) }
        )
        WorkplaceIconButton(
            icon = DesignR.drawable.design_ic_archive,
            name = stringResource(R.string.chat_archive),
            onClick = { act(ChatsAction.Archive(ids)) }
        )
    }
}

@Composable
private fun ChatList(
    values: ChatsValues,
    selected: Set<String>,
    place: ChatPlace,
    onAction: (ChatsAction) -> Unit,
    padding: PaddingValues,
    refresh: PageRefresh
) {
    val shown = values.chats.filter(place.filter::shows).sortedByDescending { it.pinned }
    PageList(padding = padding, refresh = refresh) {
        if (selected.isEmpty()) {
            item(key = "title") { PageTitle(stringResource(R.string.chat_title), Modifier.animateItem()) }
        }
        item(key = "filters") {
            WorkplaceScrollRow(Modifier.padding(vertical = Spacing.tiny).selectableGroup()) {
                ChatFilter.entries.forEach {
                    WorkplaceChip(
                        text = stringResource(it.title),
                        onClick = { place.filter = it },
                        selected = place.filter == it,
                        mark = ChipMark(it.icon)
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item(key = "none") {
                NoChats(values.chats.isEmpty(), place.filter, {
                    place.overlay = ChatOverlay.NewChat
                }, Modifier.animateItem())
            }
        }
        items(shown, key = { "chat ${it.id}" }) { chat ->
            ChatRow(
                chat = chat,
                today = values.today,
                selected = if (selected.isEmpty()) null else chat.id in selected,
                onToggle = { place.toggle(chat.id) },
                onAction = onAction,
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun NoChats(never: Boolean, filter: ChatFilter, onNew: () -> Unit, modifier: Modifier = Modifier) {
    WorkplaceEmpty(
        title = stringResource(
            when {
                never -> R.string.chat_none_yet
                filter == ChatFilter.Unread -> R.string.chat_all_read
                else -> R.string.chat_nothing_here
            }
        ),
        modifier = modifier.fillMaxWidth(),
        scrolls = false,
        picture = {
            PagePicture(
                icon = if (never) DesignR.drawable.design_ic_forum else filter.icon,
                colour = SoftColour.Lilac
            )
        },
        action = if (never) {
            { WorkplaceButton(stringResource(R.string.chat_new), onNew) }
        } else {
            null
        }
    )
}
