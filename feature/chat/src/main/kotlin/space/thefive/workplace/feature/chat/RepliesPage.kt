package space.thefive.workplace.feature.chat

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceBubbleRun
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.shortenedText
import space.thefive.workplace.core.shell.BarHeader
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PageState

/** One message with the answers to it. */
@Composable
fun RepliesPage(
    state: PageState<RepliesValues>,
    onAction: (ConversationAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val values = (state as? PageState.Ready)?.value
    val place = remember { ConversationPlace() }
    InnerPage(
        title = stringResource(R.string.chat_thread),
        onBack = { onAction(ConversationAction.Back) },
        modifier = modifier,
        header = { BarHeader(stringResource(R.string.chat_thread), values?.chat) },
        bottom = {
            if (values != null) MessageComposer(values.writing, stringResource(R.string.chat_reply), place, onAction)
        }
    ) { padding ->
        PageContent(state, padding) { thread, inner ->
            val list = rememberLazyListState()
            FollowNewest(list, thread.replies.lastOrNull(), typing = false)
            PageList(padding = inner, list = list, spacing = Spacing.none, fromEnd = true) {
                item(key = "end") { Spacer(Modifier.height(Spacing.small)) }
                items(thread.replies.asReversed(), key = { "message ${it.id}" }) {
                    ThreadMessage(it, thread.playing, place, onAction, Modifier.animateItem())
                }
                item(key = "count") {
                    val count = thread.replies.size
                    DividerText(pluralStringResource(R.plurals.chat_replies, count, numberText(count)))
                }
                item(key = "first") { ThreadMessage(thread.message, thread.playing, place, onAction) }
            }
        }
    }
    if (values != null) AttachMenu(values.writing, place, onAction)
}

@Composable
private fun ThreadMessage(
    message: Message,
    playing: Playing?,
    place: ConversationPlace,
    onAction: (ConversationAction) -> Unit,
    modifier: Modifier = Modifier
) {
    MessageRow(
        message = message,
        run = WorkplaceBubbleRun.Only,
        showsSender = !message.own,
        playing = playing,
        place = place,
        onAction = onAction,
        modifier = modifier,
        inThread = true
    )
}
