package space.thefive.workplace.feature.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import java.time.LocalDate
import space.thefive.workplace.core.design.LongPress
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.RowMark
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.SwipeAction
import space.thefive.workplace.core.design.WorkplaceBadge
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceLivePill
import space.thefive.workplace.core.design.WorkplaceSecondLine
import space.thefive.workplace.core.design.WorkplaceSwipeRow
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.timeText

/** One chat. Swiping marks it read or puts it away; holding it selects it. */
@Composable
internal fun ChatRow(
    chat: Chat,
    today: LocalDate,
    selected: Boolean?,
    onToggle: () -> Unit,
    onAction: (ChatsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnread = chat.unread > 0
    val only = setOf(chat.id)
    val read = SwipeAction(
        icon = if (isUnread) DesignR.drawable.design_ic_mark_chat_read else DesignR.drawable.design_ic_mark_chat_unread,
        name = stringResource(if (isUnread) R.string.chat_mark_read else R.string.chat_mark_unread),
        colour = SoftColour.Mint,
        goesAway = false,
        onDone = { onAction(ChatsAction.MarkRead(only, read = isUnread)) }
    )
    val archive = SwipeAction(
        icon = DesignR.drawable.design_ic_archive,
        name = stringResource(R.string.chat_archive),
        colour = SoftColour.Lilac,
        goesAway = true,
        onDone = { onAction(ChatsAction.Archive(only)) }
    )
    WorkplaceSwipeRow(
        modifier = modifier,
        start = read.takeIf { selected == null },
        end = archive.takeIf { selected == null }
    ) { actions ->
        WorkplaceListItem(
            title = chat.name,
            onClick = { if (selected == null) onAction(ChatsAction.Open(chat.id)) else onToggle() },
            modifier = actions,
            leading = { ChatPictureOf(chat.picture, chat.kind, Sizes.face) },
            trailing = { When(chat, today) },
            unread = isUnread,
            selected = selected,
            longPress = LongPress(stringResource(R.string.chat_select), onToggle).takeIf { selected == null },
            secondContent = { PreviewLine(chat.preview, isUnread) },
            marks = listOfNotNull(
                RowMark(DesignR.drawable.design_ic_push_pin, stringResource(R.string.chat_pinned))
                    .takeIf { chat.pinned },
                RowMark(DesignR.drawable.design_ic_notifications_off, stringResource(R.string.chat_muted))
                    .takeIf { chat.muted }
            )
        )
    }
}

@Composable
private fun When(chat: Chat, today: LocalDate) {
    if (chat.live) {
        WorkplaceLivePill(stringResource(R.string.chat_live))
        return
    }
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
        val last = chat.last
        if (last != null) {
            Text(
                text = if (last.toLocalDate() ==
                    today
                ) {
                    timeText(last.toLocalTime())
                } else {
                    dayText(last.toLocalDate(), today)
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
        WorkplaceBadge(chat.unread)
    }
}

@Composable
private fun PreviewLine(preview: ChatPreview, unread: Boolean) {
    val colours = WorkplaceTheme.colours
    when (preview) {
        ChatPreview.Nothing -> WorkplaceSecondLine(AnnotatedString(stringResource(R.string.chat_no_messages)))

        ChatPreview.Typing -> WorkplaceSecondLine(
            buildAnnotatedString {
                withStyle(SpanStyle(color = colours.goodText)) { append(stringResource(R.string.chat_typing)) }
            }
        )

        is ChatPreview.Draft -> WorkplaceSecondLine(
            buildAnnotatedString {
                withStyle(SpanStyle(color = colours.urgentText)) { append(stringResource(R.string.chat_draft)) }
                append(" ")
                append(preview.text)
            }
        )

        is ChatPreview.Last -> WorkplaceSecondLine(
            text = AnnotatedString(lastWords(preview)),
            unread = unread,
            icon = when (preview.kind) {
                ChatPreviewKind.Words -> null
                ChatPreviewKind.Photo -> DesignR.drawable.design_ic_image
                ChatPreviewKind.File -> DesignR.drawable.design_ic_description
                ChatPreviewKind.VoiceNote -> DesignR.drawable.design_ic_mic
            }
        )
    }
}

@Composable
private fun lastWords(preview: ChatPreview.Last): String {
    val words = preview.text ?: stringResource(
        when (preview.kind) {
            ChatPreviewKind.VoiceNote -> R.string.chat_voice_note
            ChatPreviewKind.Photo -> R.string.chat_photo
            else -> R.string.chat_file
        }
    )
    val from = if (preview.own) stringResource(R.string.chat_you) else preview.from
    return if (from == null) words else stringResource(R.string.chat_from, from, words)
}
