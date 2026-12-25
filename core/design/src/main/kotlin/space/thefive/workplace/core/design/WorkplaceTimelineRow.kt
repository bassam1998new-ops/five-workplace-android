package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity

/**
 * Something at its time of the day. Large text puts the time above it.
 *
 * @param colour of the card; null for something without a colour of its own, such as a task.
 * @param past it is over, so it steps back.
 * @param below sits under the card, such as the answers to an invitation.
 */
@Composable
fun WorkplaceTimelineRow(
    time: String,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    colour: SoftColour? = null,
    past: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    below: (@Composable () -> Unit)? = null
) {
    val body = @Composable { bodyModifier: Modifier ->
        Column(bodyModifier, verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            TimelineCard(title, onClick, detail, colour, leading, trailing)
            below?.invoke()
        }
    }
    val row = modifier.fillMaxWidth().padding(horizontal = Spacing.large).alpha(if (past) PAST_ALPHA else 1f)
    if (LocalDensity.current.fontScale >= LARGE_TEXT) {
        Column(row, verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
            Time(time)
            body(Modifier)
        }
    } else {
        Row(row, horizontalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
            Box(Modifier.width(Sizes.timeColumn).heightIn(min = Sizes.event), Alignment.CenterStart) { Time(time) }
            body(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Time(time: String) {
    Text(
        text = time,
        modifier = Modifier.padding(horizontal = Spacing.tiny),
        color = WorkplaceTheme.colours.textQuiet,
        style = MaterialTheme.typography.labelMediumEmphasized
    )
}

@Composable
private fun TimelineCard(
    title: String,
    onClick: () -> Unit,
    detail: String?,
    colour: SoftColour?,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?
) {
    val colours = WorkplaceTheme.colours
    val container = colour?.background ?: colours.bar
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.bubble),
        color = container,
        contentColor = colour?.content ?: colours.text
    ) {
        CompositionLocalProvider(LocalBehindFace provides container) {
            Row(
                modifier = Modifier
                    .heightIn(min = Sizes.event)
                    .padding(
                        start = if (leading == null) Spacing.large else Spacing.tiny,
                        end = Spacing.medium,
                        top = Spacing.small,
                        bottom = Spacing.small
                    ),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leading?.invoke()
                Column(Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    if (detail != null) {
                        Text(
                            text = detail,
                            color = if (colour == null) colours.textQuiet else colours.onSoftQuiet,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                trailing?.invoke()
            }
        }
    }
}

private const val PAST_ALPHA = 0.55f
