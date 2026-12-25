package space.thefive.workplace.feature.chat

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceMenu
import space.thefive.workplace.core.design.WorkplaceMenuItem
import space.thefive.workplace.core.design.WorkplaceTheme

/** The reactions offered first. */
internal enum class QuickReaction(val emoji: String, @param:StringRes val title: Int) {
    Like("\uD83D\uDC4D", R.string.chat_reaction_like),
    Done("\u2705", R.string.chat_reaction_done),
    Looking("\uD83D\uDC40", R.string.chat_reaction_looking),
    Party("\uD83C\uDF89", R.string.chat_reaction_party),
    Heart("\u2764\uFE0F", R.string.chat_reaction_heart),
    Laugh("\uD83D\uDE02", R.string.chat_reaction_laugh)
}

/** Any other emoji is its own name: TalkBack knows how to say it. */
@Composable
internal fun reactionName(emoji: String): String =
    QuickReaction.entries.firstOrNull { it.emoji == emoji }?.let { stringResource(it.title) } ?: emoji

@Composable
internal fun MessageMenu(
    message: Message,
    open: Boolean,
    inThread: Boolean,
    onClose: () -> Unit,
    onReply: () -> Unit,
    onAction: (ConversationAction) -> Unit
) {
    fun item(text: String, @DrawableRes icon: Int, danger: Boolean = false, action: () -> Unit) =
        WorkplaceMenuItem(text = text, icon = icon, dangerous = danger, onClick = action)

    val answers = if (inThread) {
        emptyList()
    } else {
        listOf(
            item(stringResource(R.string.chat_reply), DesignR.drawable.design_ic_reply, action = onReply),
            item(stringResource(R.string.chat_reply_in_thread), DesignR.drawable.design_ic_forum) {
                onAction(MessageAction.OpenReplies(message.id))
            }
        )
    }
    val copy = item(stringResource(R.string.chat_copy), DesignR.drawable.design_ic_content_copy) {
        onAction(MessageAction.Copy(message.id))
    }
    val delete = item(stringResource(R.string.chat_delete), DesignR.drawable.design_ic_delete, danger = true) {
        onAction(MessageAction.Delete(message.id))
    }
    WorkplaceMenu(
        open = open,
        onClose = onClose,
        groups = listOf(
            answers + listOfNotNull(
                item(stringResource(R.string.chat_make_task), DesignR.drawable.design_ic_add_task) {
                    onAction(MessageAction.MakeTask(message.id))
                },
                copy.takeIf { message.text != null },
                item(stringResource(R.string.chat_share), DesignR.drawable.design_ic_share) {
                    onAction(MessageAction.Share(message.id))
                },
                delete.takeIf { message.own }
            )
        ),
        above = {
            ReactionBar(message) {
                onClose()
                onAction(MessageAction.React(message.id, it))
            }
        }
    )
}

@Composable
private fun ReactionBar(message: Message, onReact: (String) -> Unit) {
    val colours = WorkplaceTheme.colours
    Surface(
        shape = RoundedCornerShape(Corners.project),
        color = colours.sheet,
        contentColor = colours.text,
        shadowElevation = MenuDefaults.ShadowElevation
    ) {
        FlowRow(Modifier.padding(Spacing.tiny)) {
            QuickReaction.entries.forEach { reaction ->
                val chosen = message.reactions.any { it.emoji == reaction.emoji && it.mine }
                val name = stringResource(reaction.title)
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = Sizes.touch, minHeight = Sizes.touch)
                        .clip(RoundedCornerShape(Corners.switchedOn))
                        .background(if (chosen) colours.butter else Color.Transparent)
                        .selectable(selected = chosen, role = Role.Button) { onReact(reaction.emoji) }
                        .semantics { contentDescription = name },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reaction.emoji,
                        modifier = Modifier.clearAndSetSemantics {},
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }
    }
}
