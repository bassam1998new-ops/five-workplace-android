package space.thefive.workplace.feature.chat

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceIconButtonKind
import space.thefive.workplace.core.design.WorkplacePill
import space.thefive.workplace.core.design.WorkplaceProgress
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.WorkplaceVoiceWave
import space.thefive.workplace.core.design.elapsedText
import space.thefive.workplace.core.design.numberText

/** What a message holds under its words. */
@Composable
internal fun MessageParts(message: Message, playing: Playing?, onAction: (ConversationAction) -> Unit) {
    message.photo?.let { Photo(it, message) { onAction(MessageAction.OpenPhoto(message.id)) } }
    message.file?.let { FileButton(it, message) { onAction(MessageAction.OpenFile(message.id)) } }
    message.voice?.let { VoicePart(it, message, playing, onAction) }
    message.mustRead?.let { MustReadPart(it, message) { onAction(MessageAction.Confirm(message.id)) } }
    when (message.decisionSaved) {
        true -> WorkplacePill(
            text = stringResource(R.string.chat_decision_saved),
            icon = DesignR.drawable.design_ic_check,
            colour = SoftColour.Mint
        )

        false -> LinkButton(DesignR.drawable.design_ic_gavel, stringResource(R.string.chat_save_decision)) {
            onAction(MessageAction.SaveDecision(message.id))
        }

        null -> Unit
    }
    message.work?.let { work ->
        WorkplaceButton(
            text = stringResource(if (work.ready) R.string.chat_check_it else R.string.chat_open),
            onClick = { onAction(MessageAction.OpenWork(message.id, work.id)) },
            size = WorkplaceButtonSize.Small
        )
    }
}

@Composable
private fun Photo(photo: Painter, message: Message, onOpen: () -> Unit) {
    Image(
        painter = photo,
        contentDescription = stringResource(R.string.chat_photo_from, message.from.shortName),
        modifier = Modifier
            .clip(RoundedCornerShape(Corners.medium))
            .clickable(role = Role.Button, onClick = onOpen)
            .size(width = Sizes.photoWidth, height = Sizes.photoHeight),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun FileButton(file: MessageFile, message: Message, onOpen: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Corners.medium))
            .clickable(role = Role.Button, onClick = onOpen)
            .heightIn(min = Sizes.touch),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WorkplaceTile(
            icon = if (file.name.endsWith(".pdf", ignoreCase = true)) {
                DesignR.drawable.design_ic_picture_as_pdf
            } else {
                DesignR.drawable.design_ic_description
            },
            colour = SoftColour.Peach,
            shape = FaceShape.Circle
        )
        Column {
            Text(file.name, style = MaterialTheme.typography.titleSmall)
            Text(file.details, color = quiet(message), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun VoicePart(voice: VoiceNote, message: Message, playing: Playing?, onAction: (ConversationAction) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small), verticalAlignment = Alignment.CenterVertically) {
        WorkplaceIconButton(
            icon = if (playing == null) DesignR.drawable.design_ic_play_arrow else DesignR.drawable.design_ic_pause,
            name = stringResource(if (playing == null) R.string.chat_play else R.string.chat_pause),
            onClick = { onAction(MessageAction.Play(message.id, play = playing == null)) },
            kind = WorkplaceIconButtonKind.Main
        )
        WorkplaceVoiceWave(voice.levels, Modifier.weight(1f, fill = false).width(Sizes.voiceWidth), playing?.share)
        Text(
            text = elapsedText(voice.seconds),
            color = quiet(message),
            style = MaterialTheme.typography.bodySmall
        )
    }
    if (voice.words == null) {
        LinkButton(DesignR.drawable.design_ic_notes, stringResource(R.string.chat_read_it)) {
            onAction(MessageAction.WriteOutVoice(message.id))
        }
    } else {
        Text(
            text = voice.words,
            modifier = Modifier.width(Sizes.photoWidth),
            color = quiet(message),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MustReadPart(mustRead: MustRead, message: Message, onConfirm: () -> Unit) {
    val confirmed = stringResource(
        R.string.chat_confirmed,
        numberText(mustRead.confirmed),
        numberText(mustRead.people)
    )
    Column(
        modifier = Modifier.widthIn(max = Sizes.photoWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
    ) {
        WorkplaceProgress(confirmed, mustRead.confirmed.toFloat() / mustRead.people, colour = LocalContentColor.current)
        Text(
            text = confirmed,
            modifier = Modifier.clearAndSetSemantics {},
            color = quiet(message),
            style = MaterialTheme.typography.bodySmallEmphasized
        )
    }
    if (!mustRead.byMe) {
        WorkplaceButton(stringResource(R.string.chat_got_it), onConfirm, size = WorkplaceButtonSize.Small)
    }
}

/** A quiet button inside a message. */
@Composable
private fun LinkButton(@DrawableRes icon: Int, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Corners.small))
            .clickable(role = Role.Button, onClick = onClick)
            .minimumInteractiveComponentSize(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
        Text(text, style = MaterialTheme.typography.titleSmall)
    }
}
