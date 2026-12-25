package space.thefive.workplace.feature.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.SwipeAction
import space.thefive.workplace.core.design.WorkplaceBubbleRun
import space.thefive.workplace.core.design.WorkplaceChatBubble
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceFaceStack
import space.thefive.workplace.core.design.WorkplacePill
import space.thefive.workplace.core.design.WorkplaceReaction
import space.thefive.workplace.core.design.WorkplaceSwipeRow
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.timeText

/** One message with what hangs on it. Swiped, it is answered; held, it opens its menu; tapped twice, it is liked. */
@Composable
internal fun MessageRow(
    message: Message,
    run: WorkplaceBubbleRun,
    showsSender: Boolean,
    playing: Playing?,
    place: ConversationPlace,
    onAction: (ConversationAction) -> Unit,
    modifier: Modifier = Modifier,
    inThread: Boolean = false
) {
    val reply = SwipeAction(
        icon = DesignR.drawable.design_ic_reply,
        name = stringResource(R.string.chat_reply),
        colour = null,
        goesAway = false,
        onDone = { place.answering = message }
    )
    WorkplaceSwipeRow(modifier = modifier, start = reply.takeIf { !inThread }) { actions ->
        Column(Modifier.padding(horizontal = Spacing.medium)) {
            Box {
                Bubble(message, run, showsSender, playing, place, onAction, actions)
                Box(
                    Modifier.matchParentSize(),
                    contentAlignment = if (message.own) Alignment.TopEnd else Alignment.TopStart
                ) {
                    // As tall as the message, so that the menu opens under it or over it.
                    Box(Modifier.fillMaxHeight()) {
                        MessageMenu(
                            message = message,
                            open = place.menu == message.id,
                            inThread = inThread,
                            onClose = { place.menu = null },
                            onReply = { place.answering = message },
                            onAction = onAction
                        )
                    }
                }
            }
            val replies = message.replies
            if (replies != null && !inThread) {
                RepliesButton(replies, message.own) { onAction(MessageAction.OpenReplies(message.id)) }
            }
        }
    }
}

@Composable
private fun Bubble(
    message: Message,
    run: WorkplaceBubbleRun,
    showsSender: Boolean,
    playing: Playing?,
    place: ConversationPlace,
    onAction: (ConversationAction) -> Unit,
    modifier: Modifier
) {
    WorkplaceChatBubble(
        text = message.text,
        own = message.own,
        modifier = modifier,
        mentions = message.mentions,
        run = run,
        sender = message.from.shortName.takeIf { showsSender },
        time = timeText(message.sentAt.toLocalTime()).takeIf { showsSender },
        quote = message.answers,
        delivery = message.delivery,
        onRetry = { onAction(MessageAction.SendAgain(message.id)) },
        reactions = message.reactions.map {
            WorkplaceReaction(it.emoji, reactionName(it.emoji), it.count, chosen = it.mine)
        },
        onReaction = { onAction(MessageAction.React(message.id, it.emoji)) },
        onLongPress = { place.menu = message.id },
        onDoublePress = { onAction(MessageAction.React(message.id, QuickReaction.Like.emoji)) },
        above = if (message.onlyForMe || message.mustRead != null) {
            { Marks(message) }
        } else {
            null
        },
        below = if (message.hasMore) {
            { MessageParts(message, playing?.takeIf { it.messageId == message.id }, onAction) }
        } else {
            null
        },
        edgeToEdge = message.photo != null && message.text == null && message.answers == null,
        face = if (message.own) {
            null
        } else {
            { WorkplaceFace(message.from.face, size = Sizes.faceSmall) }
        }
    )
}

private val Message.hasMore: Boolean
    get() = photo != null || file != null || voice != null || mustRead != null || decisionSaved != null || work != null

@Composable
private fun Marks(message: Message) {
    if (message.onlyForMe) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(DesignR.drawable.design_ic_visibility_off),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconTiny),
                tint = quiet(message)
            )
            Text(
                text = stringResource(R.string.chat_only_you),
                color = quiet(message),
                style = MaterialTheme.typography.labelMediumEmphasized
            )
        }
    }
    if (message.mustRead != null) {
        WorkplacePill(
            text = stringResource(R.string.chat_must_read),
            icon = DesignR.drawable.design_ic_priority_high,
            colour = SoftColour.Peach
        )
    }
}

@Composable
internal fun quiet(message: Message) =
    if (message.own) WorkplaceTheme.colours.onSoftQuiet else WorkplaceTheme.colours.textQuiet

@Composable
private fun RepliesButton(replies: Replies, own: Boolean, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (own) Alignment.CenterEnd else Alignment.CenterStart) {
        Row(
            modifier = Modifier
                .padding(start = if (own) Spacing.none else Sizes.faceSmall + Spacing.small)
                .clip(RoundedCornerShape(Corners.medium))
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = Sizes.touch)
                .padding(horizontal = Spacing.tiny),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkplaceFaceStack(replies.faces.take(FACES_ON_REPLIES), size = Sizes.faceChip)
            Text(
                text = pluralStringResource(R.plurals.chat_replies, replies.count, numberText(replies.count)),
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

private const val FACES_ON_REPLIES = 3
