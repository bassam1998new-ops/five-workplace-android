package space.thefive.workplace.core.design

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp

/** Where a message stands among the messages one person sent in a row. */
enum class WorkplaceBubbleRun { Only, First, Middle, Last }

enum class WorkplaceDelivery { Sending, Sent, NotSent }

@Immutable
data class WorkplaceQuote(val author: String, val text: String)

/**
 * @param name the reaction in words, for TalkBack ("thumbs up").
 * @param chosen this person is one of those who reacted with it.
 */
@Immutable
data class WorkplaceReaction(val emoji: String, val name: String, val count: Int, val chosen: Boolean = false)

/**
 * One message. Own messages sit at the end, others at the start; stack them without any space between.
 *
 * @param text is null when the message is only what [below] shows.
 * @param mentions the names in the text that speak to someone, as they are written there.
 * @param above and [below] stand in the bubble around the text, such as a photo or a button.
 * @param edgeToEdge what is in the bubble fills it, as a photo without words does.
 * @param face the sender's picture beside others' messages, shown at the end of a run.
 */
@Composable
fun WorkplaceChatBubble(
    text: String?,
    own: Boolean,
    modifier: Modifier = Modifier,
    mentions: List<String> = emptyList(),
    run: WorkplaceBubbleRun = WorkplaceBubbleRun.Only,
    sender: String? = null,
    time: String? = null,
    quote: WorkplaceQuote? = null,
    delivery: WorkplaceDelivery = WorkplaceDelivery.Sent,
    onRetry: () -> Unit = {},
    reactions: List<WorkplaceReaction> = emptyList(),
    onReaction: (WorkplaceReaction) -> Unit = {},
    onLongPress: (() -> Unit)? = null,
    onDoublePress: (() -> Unit)? = null,
    above: (@Composable () -> Unit)? = null,
    below: (@Composable () -> Unit)? = null,
    edgeToEdge: Boolean = false,
    face: (@Composable () -> Unit)? = null
) {
    val follows = run == WorkplaceBubbleRun.Middle || run == WorkplaceBubbleRun.Last
    val side = if (own) Alignment.End else Alignment.Start
    val shownFace = face.takeUnless { own }
    val indent = if (shownFace == null) 0.dp else Sizes.faceSmall + Spacing.medium
    val ownDelivery = if (own) delivery else WorkplaceDelivery.Sent
    Column(
        modifier = modifier.fillMaxWidth().padding(top = if (follows) Spacing.hair else Spacing.medium),
        horizontalAlignment = side
    ) {
        Header(sender, time, Modifier.padding(start = indent))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            if (shownFace != null) FaceAtEnd(run, shownFace)
            OwnSide(own, Modifier.weight(1f)) {
                Bubble(own, follows, edgeToEdge, Modifier.presses(onLongPress, onDoublePress)) {
                    above?.invoke()
                    if (quote != null) Quote(quote)
                    if (text != null) Words(text, mentions)
                    below?.invoke()
                }
            }
            if (ownDelivery == WorkplaceDelivery.Sending) Sending()
        }
        if (ownDelivery == WorkplaceDelivery.NotSent) NotSent(onRetry)
        if (reactions.isNotEmpty()) Reactions(reactions, onReaction, side, Modifier.padding(start = indent))
    }
}

/** Keeps the room of the face beside every message of a run, and shows it beside the last. */
@Composable
private fun FaceAtEnd(run: WorkplaceBubbleRun, face: @Composable () -> Unit) {
    Box(Modifier.width(Sizes.faceSmall)) {
        if (run == WorkplaceBubbleRun.Only || run == WorkplaceBubbleRun.Last) face()
    }
}

/** Own messages lie at the end and others at the start; none is as wide as the page. */
@Composable
private fun OwnSide(own: Boolean, modifier: Modifier = Modifier, bubble: @Composable () -> Unit) {
    val side = if (own) Alignment.CenterEnd else Alignment.CenterStart
    Box(modifier, contentAlignment = side) {
        Box(Modifier.fillMaxWidth(WIDEST), contentAlignment = side) { bubble() }
    }
}

@Composable
private fun Sending() {
    Icon(
        painterResource(R.drawable.design_ic_schedule),
        contentDescription = stringResource(R.string.design_bubble_sending),
        modifier = Modifier.size(Sizes.iconTiny),
        tint = WorkplaceTheme.colours.textQuiet
    )
}

@Composable
private fun Header(sender: String?, time: String?, modifier: Modifier) {
    if (sender == null && time == null) return
    Row(
        modifier = modifier.padding(bottom = Spacing.hair),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        val colour = WorkplaceTheme.colours.textQuiet
        if (sender != null) {
            Text(
                text = sender,
                modifier = Modifier.weight(1f, fill = false),
                color = colour,
                style = MaterialTheme.typography.bodySmallEmphasized
            )
        }
        if (time != null) Text(text = time, color = colour, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Bubble(
    own: Boolean,
    follows: Boolean,
    edgeToEdge: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colours = WorkplaceTheme.colours
    val round = Corners.bubble
    val joined = Corners.tiny
    val shape = if (own) {
        RoundedCornerShape(
            topStart = round,
            topEnd = if (follows) joined else round,
            bottomEnd = joined,
            bottomStart = round
        )
    } else {
        RoundedCornerShape(
            topStart = if (follows) joined else round,
            topEnd = round,
            bottomEnd = round,
            bottomStart = joined
        )
    }
    Surface(
        modifier = modifier,
        shape = shape,
        color = if (own) colours.lilac else colours.bar,
        contentColor = if (own) colours.onSoft else colours.text
    ) {
        // As wide as the longest line, so a short line of the other direction still starts at its own side.
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .padding(
                    horizontal = if (edgeToEdge) Spacing.tiny else Spacing.large,
                    vertical = if (edgeToEdge) Spacing.tiny else Spacing.medium
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) { content() }
    }
}

@Composable
private fun Words(text: String, mentions: List<String>) {
    val mark = SpanStyle(color = WorkplaceTheme.colours.mention, fontWeight = FontWeight.Bold)
    val words = remember(text, mentions, mark) {
        buildAnnotatedString {
            append(text)
            mentions.forEach { name ->
                Regex(Regex.escape(name)).findAll(text).forEach { addStyle(mark, it.range.first, it.range.last + 1) }
            }
        }
    }
    Text(text = words, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium.ownDirection())
}

@Composable
private fun Quote(quote: WorkplaceQuote) {
    val spoken = AnnotatedString(stringResource(R.string.design_bubble_reply_to, quote.author))
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Surface(
            modifier = Modifier.width(Spacing.hair).fillMaxHeight(),
            color = LocalContentColor.current,
            content = {}
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = quote.author,
                modifier = Modifier.semantics { this.text = spoken }.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmallEmphasized.ownDirection()
            )
            Text(
                text = quote.text,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall.ownDirection()
            )
        }
    }
}

@Composable
private fun NotSent(onRetry: () -> Unit) {
    TextButton(
        onClick = onRetry,
        colors = ButtonDefaults.textButtonColors(contentColor = WorkplaceTheme.colours.urgentText)
    ) {
        Icon(
            painterResource(R.drawable.design_ic_error),
            contentDescription = null,
            modifier = Modifier.padding(end = Spacing.small).size(Sizes.iconTiny)
        )
        Text(text = stringResource(R.string.design_bubble_not_sent), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun Reactions(
    reactions: List<WorkplaceReaction>,
    onReaction: (WorkplaceReaction) -> Unit,
    side: Alignment.Horizontal,
    modifier: Modifier
) {
    val colours = WorkplaceTheme.colours
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny, side)
    ) {
        reactions.forEach { reaction ->
            val corner by animateDpAsState(
                targetValue = if (reaction.chosen) Corners.pressed else Corners.small,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "reaction corner"
            )
            val spoken = pluralStringResource(
                R.plurals.design_bubble_reaction,
                reaction.count,
                reaction.name,
                numberText(reaction.count)
            )
            Surface(
                selected = reaction.chosen,
                onClick = { onReaction(reaction) },
                modifier = Modifier.semantics { contentDescription = spoken },
                shape = RoundedCornerShape(corner.coerceAtLeast(Corners.tiny)),
                color = if (reaction.chosen) colours.butter else colours.field,
                contentColor = if (reaction.chosen) colours.onSoft else colours.text
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = Sizes.buttonSmall)
                        .heightIn(min = Sizes.pill + Spacing.tiny)
                        .padding(horizontal = Spacing.medium),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            R.string.design_bubble_reaction_chip,
                            reaction.emoji,
                            numberText(reaction.count)
                        ),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmallEmphasized
                    )
                }
            }
        }
    }
}

private const val WIDEST = 0.8f

private fun TextStyle.ownDirection(): TextStyle =
    copy(textDirection = TextDirection.Content, textAlign = TextAlign.Start)

@Composable
private fun Modifier.presses(onLong: (() -> Unit)?, onDouble: (() -> Unit)?): Modifier {
    if (onLong == null) return semantics(mergeDescendants = true) {}
    val latest by rememberUpdatedState(onLong)
    val latestDouble by rememberUpdatedState(onDouble)
    val haptics = LocalHapticFeedback.current
    val label = stringResource(R.string.design_bubble_options)
    return semantics(mergeDescendants = true) {
        onLongClick(label) {
            latest()
            true
        }
    }.pointerInput(Unit) {
        detectTapGestures(
            onDoubleTap = { latestDouble?.invoke() },
            onLongPress = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                latest()
            }
        )
    }
}
