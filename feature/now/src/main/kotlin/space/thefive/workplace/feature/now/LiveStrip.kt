package space.thefive.workplace.feature.now

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceFaceStack
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.durationText

/** A meeting of the person that is going on right now. */
@Composable
internal fun LiveStrip(meeting: LiveMeeting, onWalkOver: () -> Unit, modifier: Modifier = Modifier) {
    val large = LocalDensity.current.fontScale >= LARGE_TEXT
    val button = @Composable { buttonModifier: Modifier ->
        WorkplaceButton(
            text = stringResource(R.string.now_walk_over),
            onClick = onWalkOver,
            modifier = buttonModifier,
            size = WorkplaceButtonSize.Small
        )
    }
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.large),
        shape = RoundedCornerShape(Corners.group),
        color = SoftColour.Butter.background,
        contentColor = SoftColour.Butter.content
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WorkplaceFaceStack(meeting.people, size = Sizes.faceSmall)
                Column(Modifier.weight(1f)) {
                    Text(text = meeting.title, style = MaterialTheme.typography.titleMedium)
                    LiveFor(meeting.minutes)
                }
                if (!large) button(Modifier)
            }
            if (large) button(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun LiveFor(minutes: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.tiny), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(Spacing.small).background(WorkplaceTheme.colours.urgent, CircleShape))
        Text(
            text = stringResource(R.string.now_live, durationText(minutes)),
            color = WorkplaceTheme.colours.onSoftQuiet,
            style = MaterialTheme.typography.labelMediumEmphasized
        )
    }
}
