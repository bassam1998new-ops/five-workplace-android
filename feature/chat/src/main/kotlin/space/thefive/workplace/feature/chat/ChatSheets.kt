package space.thefive.workplace.feature.chat

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import java.util.Locale
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceFacePick
import space.thefive.workplace.core.design.WorkplaceFirstField
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetButton
import space.thefive.workplace.core.design.WorkplaceSwitch
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile

@Composable
internal fun NewChatSheet(
    open: Boolean,
    values: ChatsValues,
    onClose: () -> Unit,
    onChatWith: (String) -> Unit,
    onNewChannel: () -> Unit
) {
    WorkplaceSheet(open = open, onClose = onClose, title = stringResource(R.string.chat_new)) {
        val choose = { id: String ->
            onClose()
            onChatWith(id)
        }
        if (values.people.isNotEmpty()) Faces(values.people, choose)
        if (values.agents.isNotEmpty()) {
            WorkplaceSectionTitle(stringResource(R.string.chat_agents))
            Faces(values.agents, choose)
        }
        WorkplaceListItem(
            title = stringResource(R.string.chat_new_channel),
            onClick = onNewChannel,
            modifier = Modifier.padding(top = Spacing.small),
            leading = {
                WorkplaceTile(DesignR.drawable.design_ic_tag, SoftColour.Lime, shape = FaceShape.Circle)
            }
        )
    }
}

@Composable
private fun Faces(people: List<ChatPerson>, onChoose: (String) -> Unit) {
    WorkplaceScrollRow(Modifier.padding(bottom = Spacing.small)) {
        people.forEach { person ->
            WorkplaceFacePick(person.face, person.shortName, { onChoose(person.id) }, presence = person.presence)
        }
    }
}

@Composable
internal fun NewChannelSheet(
    open: Boolean,
    people: List<ChatPerson>,
    onClose: () -> Unit,
    onMake: (name: String, people: Set<String>) -> Unit
) {
    WorkplaceSheet(open = open, onClose = onClose, title = stringResource(R.string.chat_new_channel)) {
        var name by rememberSaveable { mutableStateOf("") }
        var chosen by rememberSaveable { mutableStateOf(emptyList<String>()) }
        WorkplaceFirstField(name, { name = it }, stringResource(R.string.chat_name))
        if (people.isNotEmpty()) {
            WorkplaceSectionTitle(stringResource(R.string.chat_who_joins))
            WorkplaceScrollRow {
                people.forEach { person ->
                    WorkplaceFacePick(
                        face = person.face,
                        name = person.shortName,
                        onClick = { chosen = if (person.id in chosen) chosen - person.id else chosen + person.id },
                        selected = person.id in chosen
                    )
                }
            }
        }
        WorkplaceSheetButton(
            text = stringResource(R.string.chat_create),
            onClick = {
                onMake(channelName(name), chosen.toSet())
                onClose()
            },
            enabled = channelName(name).isNotEmpty()
        )
    }
}

/** Channels are written as one word in small letters: "Client visits" becomes client-visits. */
internal fun channelName(written: String): String =
    written.trim().lowercase(Locale.ROOT).split(Regex("[\\s-]+")).filter { it.isNotEmpty() }.joinToString("-")

/** What a channel does for this person, and who is in it. */
@Composable
internal fun ChannelSheet(
    open: Boolean,
    values: ConversationValues,
    onClose: () -> Unit,
    onAction: (ConversationAction) -> Unit
) {
    WorkplaceSheet(
        open = open,
        onClose = onClose,
        title = values.name,
        subtitle = peopleText(values.peopleCount),
        leading = { ChatPictureOf(values.picture, values.kind, Sizes.facePick) }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.large).padding(bottom = Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.hair)
        ) {
            SwitchRow(
                icon = DesignR.drawable.design_ic_notifications,
                title = stringResource(R.string.chat_notifications),
                on = !values.muted,
                shape = RoundedCornerShape(Corners.group, Corners.group, Corners.tiny, Corners.tiny),
                onSwitch = { onAction(ConversationAction.Mute(!it)) }
            )
            SwitchRow(
                icon = DesignR.drawable.design_ic_push_pin,
                title = stringResource(R.string.chat_keep_on_top),
                on = values.pinned,
                shape = RoundedCornerShape(Corners.tiny, Corners.tiny, Corners.group, Corners.group),
                onSwitch = { onAction(ConversationAction.Pin(it)) }
            )
        }
        values.members.forEach { person ->
            WorkplaceListItem(
                title = person.face.name,
                onClick = {
                    onClose()
                    onAction(ConversationAction.OpenPerson(person.id))
                },
                secondLine = person.job,
                leading = { WorkplaceFace(person.face, size = Sizes.choice, presence = person.presence) }
            )
        }
    }
}

@Composable
private fun SwitchRow(@DrawableRes icon: Int, title: String, on: Boolean, shape: Shape, onSwitch: (Boolean) -> Unit) {
    Surface(shape = shape, color = WorkplaceTheme.colours.sheetRow, contentColor = WorkplaceTheme.colours.text) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.row)
                .padding(horizontal = Spacing.large, vertical = Spacing.small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
            Text(title, Modifier.weight(1f).clearAndSetSemantics {}, style = MaterialTheme.typography.titleMedium)
            WorkplaceSwitch(checked = on, onCheckedChange = onSwitch, name = title)
        }
    }
}

/** What can go into a message besides words. */
internal enum class Attachment(
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
    val colour: SoftColour,
    val shape: FaceShape
) {
    Camera(R.string.chat_camera, DesignR.drawable.design_ic_photo_camera_filled, SoftColour.Peach, FaceShape.Cookie4),
    Photos(R.string.chat_photos, DesignR.drawable.design_ic_photo_library_filled, SoftColour.Lilac, FaceShape.Clover),
    File(R.string.chat_file, DesignR.drawable.design_ic_description_filled, SoftColour.Butter, FaceShape.Circle),
    Task(R.string.chat_task, DesignR.drawable.design_ic_checklist, SoftColour.Mint, FaceShape.Sunny),
    Place(R.string.chat_where_i_am, DesignR.drawable.design_ic_location_on_filled, SoftColour.Sky, FaceShape.Gem),
    Dina(R.string.chat_dina, DesignR.drawable.design_ic_auto_awesome, SoftColour.Lime, FaceShape.Cookie9)
}

@Composable
internal fun AttachSheet(
    open: Boolean,
    choices: List<Attachment>,
    onClose: () -> Unit,
    onChoose: (Attachment) -> Unit
) {
    WorkplaceSheet(open = open, onClose = onClose) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.page, vertical = Spacing.small),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            choices.chunked(ATTACHMENTS_IN_ROW).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach {
                        AttachButton(it, Modifier.weight(1f)) {
                            onClose()
                            onChoose(it)
                        }
                    }
                    repeat(ATTACHMENTS_IN_ROW - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun AttachButton(what: Attachment, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Corners.medium))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = Spacing.tiny),
        verticalArrangement = Arrangement.spacedBy(Spacing.tiny),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WorkplaceTile(what.icon, what.colour, shape = what.shape, size = Sizes.attach)
        Text(
            text = stringResource(what.title),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMediumEmphasized
        )
    }
}

private const val ATTACHMENTS_IN_ROW = 3
