package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription

/** Someone who can be picked in [WorkplaceFacePicks]. */
@Immutable
data class PickPerson(val id: String, val face: Face, val name: String)

/** A row of people of whom several can be picked; [chosen] holds the ids of those who are. */
@Composable
fun WorkplaceFacePicks(
    people: List<PickPerson>,
    chosen: List<String>,
    onChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    WorkplaceScrollRow(modifier) {
        people.forEach { person ->
            val selected = person.id in chosen
            WorkplaceFacePick(
                face = person.face,
                name = person.name,
                onClick = { onChange(if (selected) chosen - person.id else chosen + person.id) },
                selected = selected
            )
        }
    }
}

/**
 * A face with its name under it. [selected] is null when pressing opens the person instead of
 * picking them, and [onClick] when there is nothing to open.
 */
@Composable
fun WorkplaceFacePick(
    face: Face,
    name: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    presence: Presence? = null
) {
    val press = when {
        onClick == null -> Modifier
        selected == null -> Modifier.clickable(role = Role.Button, onClick = onClick)
        else -> Modifier.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
    }
    Column(
        modifier = modifier
            .sizeIn(minWidth = Sizes.pickWidth, minHeight = Sizes.touch)
            .clip(RoundedCornerShape(Corners.medium))
            .then(press)
            .padding(vertical = Spacing.tiny),
        verticalArrangement = Arrangement.spacedBy(Spacing.tiny),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            WorkplaceFace(face, size = Sizes.facePick, presence = presence)
            if (selected == true) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(Sizes.check)
                        .background(WorkplaceTheme.colours.action, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.design_ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.iconTiny),
                        tint = WorkplaceTheme.colours.onAction
                    )
                }
            }
        }
        Text(
            text = name,
            modifier = Modifier.clearAndSetSemantics {},
            style = if (selected == true) {
                MaterialTheme.typography.labelMediumEmphasized
            } else {
                MaterialTheme.typography.labelMedium
            }
        )
    }
}
