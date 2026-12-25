package space.thefive.workplace.feature.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.flow.drop
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceComposer
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSecondLine
import space.thefive.workplace.core.design.WorkplaceTheme

@Composable
internal fun MessageComposer(
    writing: Writing,
    name: String,
    place: ConversationPlace,
    onAction: (ConversationAction) -> Unit
) {
    val message = rememberTextFieldState(writing.draft)
    val focus = remember { FocusRequester() }
    val latest by rememberUpdatedState(onAction)
    LaunchedEffect(message) {
        snapshotFlow { message.text.toString() }.drop(1).collect { latest(ConversationAction.KeepDraft(it)) }
    }
    LaunchedEffect(place.answering) { if (place.answering != null) focus.requestFocus() }
    // Dina is asked from the sheet that is over the page, which cannot reach the field itself.
    LaunchedEffect(place.askDina) {
        if (!place.askDina) return@LaunchedEffect
        place.askDina = false
        writing.dina?.let { message.edit { append(mentionOf(it)) } }
        focus.requestFocus()
    }
    WorkplaceComposer(
        message = message,
        name = name,
        onSend = {
            onAction(ConversationAction.Send(message.text.trim().toString(), place.answering?.id))
            place.answering = null
            message.clearText()
        },
        recording = writing.recording,
        onVoice = { onAction(ConversationAction.Voice(it)) },
        fieldModifier = Modifier.focusRequester(focus),
        above = {
            Mentions(writing.mentionable, message)
            place.answering?.let { AnsweringBar(it, onClose = { place.answering = null }) }
        },
        leading = {
            WorkplaceIconButton(
                icon = DesignR.drawable.design_ic_add,
                name = stringResource(R.string.chat_add),
                onClick = { place.overlay = ConversationOverlay.Attach }
            )
        },
        camera = {
            WorkplaceIconButton(
                icon = DesignR.drawable.design_ic_photo_camera,
                name = stringResource(R.string.chat_camera),
                onClick = { onAction(ConversationAction.TakePhoto) }
            )
        }
    )
}

private fun mentionOf(person: ChatPerson): String = "@${person.shortName} "

/** What was written of a name after an @, up to the cursor; null when no name is being written. */
internal fun mentionBeing(written: CharSequence, cursor: Int): String? =
    Regex("(?:^|\\s)@(\\S*)$").find(written.subSequence(0, cursor))?.groupValues?.get(1)

@Composable
private fun Mentions(people: List<ChatPerson>, message: TextFieldState) {
    val begun = mentionBeing(message.text, message.selection.end) ?: return
    val fitting = people.filter { it.shortName.startsWith(begun, ignoreCase = true) }
    if (fitting.isEmpty()) return
    WorkplaceScrollRow(Modifier.padding(bottom = Spacing.tiny)) {
        fitting.forEach { person ->
            WorkplaceChip(
                text = person.shortName,
                onClick = {
                    message.edit { replace(selection.end - begun.length - 1, selection.end, mentionOf(person)) }
                },
                mark = ChipMark(face = person.face)
            )
        }
    }
}

@Composable
private fun AnsweringBar(message: Message, onClose: () -> Unit) {
    Surface(
        modifier = Modifier.padding(horizontal = Spacing.medium).padding(bottom = Spacing.small),
        shape = RoundedCornerShape(Corners.menu),
        color = WorkplaceTheme.colours.bar,
        contentColor = WorkplaceTheme.colours.text
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.medium, top = Spacing.tiny, bottom = Spacing.tiny),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(DesignR.drawable.design_ic_reply), contentDescription = null)
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (message.own) stringResource(R.string.chat_you) else message.from.shortName,
                    style = MaterialTheme.typography.titleSmall
                )
                WorkplaceSecondLine(AnnotatedString(shortWords(message)))
            }
            WorkplaceIconButton(
                icon = DesignR.drawable.design_ic_close,
                name = stringResource(DesignR.string.design_close),
                onClick = onClose
            )
        }
    }
}

/** A message in one line: its words, or what it is. */
@Composable
internal fun shortWords(message: Message): String = message.text
    ?: message.file?.name
    ?: stringResource(if (message.voice != null) R.string.chat_voice_note else R.string.chat_photo)

@Composable
internal fun AttachMenu(writing: Writing, place: ConversationPlace, onAction: (ConversationAction) -> Unit) {
    AttachSheet(
        open = place.overlay == ConversationOverlay.Attach,
        choices = Attachment.entries.filter { it != Attachment.Dina || writing.dina != null },
        onClose = { place.overlay = null },
        onChoose = {
            when (it) {
                Attachment.Camera -> onAction(ConversationAction.TakePhoto)
                Attachment.Photos -> onAction(ConversationAction.AddPhotos)
                Attachment.File -> onAction(ConversationAction.AddFile)
                Attachment.Task -> onAction(ConversationAction.AddTask)
                Attachment.Place -> onAction(ConversationAction.SayWhereIAm)
                Attachment.Dina -> place.askDina = true
            }
        }
    )
}
