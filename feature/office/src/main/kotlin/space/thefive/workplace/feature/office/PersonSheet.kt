package space.thefive.workplace.feature.office

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.RowPlace
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText

/** @param person whose sheet is open; null closes it. */
@Composable
internal fun PersonSheet(person: OfficePerson?, onClose: () -> Unit, onAction: (OfficeAction) -> Unit) {
    // What it showed stays in sight while it closes.
    var shown by remember { mutableStateOf(person) }
    if (person != null) shown = person
    val seen = shown ?: return
    WorkplaceSheet(open = person != null, onClose = onClose) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.page),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WorkplaceFace(seen.face, Modifier.shaking(seen.knocking), Sizes.faceSheet, seen.presence)
            Text(
                text = seen.face.name,
                modifier = Modifier.padding(top = Spacing.medium).semantics { heading() },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMediumEmphasized
            )
            Text(
                text = if (seen.knocking) stringResource(R.string.office_knocking) else seen.about,
                color = WorkplaceTheme.colours.textQuiet,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        val contact = { how: Contact ->
            // An answer to a knock shows here, so the sheet stays for it.
            if (how != Contact.Knock) onClose()
            onAction(how.action(seen.id))
        }
        if (seen.room == null) {
            WorkplaceButton(
                text = stringResource(R.string.office_message),
                onClick = { contact(Contact.Message) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.page).padding(top = Spacing.page),
                size = WorkplaceButtonSize.Large,
                icon = DesignR.drawable.design_ic_chat_bubble
            )
        } else {
            Contacts(contact)
        }
        val openTasks = seen.openTasks
        if (openTasks != null) {
            WorkplaceListItem(
                title = stringResource(R.string.office_open_tasks),
                onClick = {
                    onClose()
                    onAction(OfficeAction.OpenTasks(seen.id))
                },
                modifier = Modifier.padding(horizontal = Spacing.large).padding(top = Spacing.page),
                leading = { Icon(painterResource(DesignR.drawable.design_ic_checklist), contentDescription = null) },
                trailing = {
                    Text(
                        text = numberText(openTasks),
                        color = WorkplaceTheme.colours.text,
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                },
                place = RowPlace.Alone
            )
        }
    }
}

@Composable
private fun Contacts(onContact: (Contact) -> Unit) {
    val inRow = if (LocalDensity.current.fontScale >= LARGE_TEXT) 2 else Contact.entries.size
    Column(
        modifier = Modifier.padding(horizontal = Spacing.large).padding(top = Spacing.page),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Contact.entries.chunked(inRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
                row.forEach { ContactButton(it, Modifier.weight(1f)) { onContact(it) } }
                repeat(inRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ContactButton(contact: Contact, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colours = WorkplaceTheme.colours
    val main = contact == Contact.WalkOver
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Corners.bubble))
            .clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.buttonLarge)
                .background(
                    if (main) colours.action else colours.field,
                    RoundedCornerShape(if (main) Corners.sheet else Corners.bubble)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(contact.icon),
                contentDescription = null,
                tint = if (main) colours.onAction else colours.text
            )
        }
        Text(
            text = stringResource(contact.title),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMediumEmphasized
        )
    }
}

/** Shakes a little for as long as it is waited for. */
@Composable
private fun Modifier.shaking(on: Boolean): Modifier {
    if (!on || WorkplaceTheme.calmMotion) return this
    val turn by rememberInfiniteTransition(label = "knock").animateFloat(
        initialValue = -SHAKE,
        targetValue = SHAKE,
        animationSpec = infiniteRepeatable(tween(SHAKE_MS), RepeatMode.Reverse),
        label = "shake"
    )
    return graphicsLayer { rotationZ = turn }
}

private const val SHAKE = 6f
private const val SHAKE_MS = 250
