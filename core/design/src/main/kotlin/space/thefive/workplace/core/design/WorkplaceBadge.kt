package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription

/** A count of new things. Nothing is shown for zero. */
@Composable
fun WorkplaceBadge(count: Int, modifier: Modifier = Modifier) {
    if (count <= 0) return
    val over = count > MOST_SHOWN
    val shown = if (over) {
        stringResource(R.string.design_count_over, numberText(MOST_SHOWN))
    } else {
        numberText(count)
    }
    val spoken = if (over) {
        pluralStringResource(R.plurals.design_count_over_spoken, MOST_SHOWN, numberText(MOST_SHOWN))
    } else {
        pluralStringResource(R.plurals.design_count_spoken, count, numberText(count))
    }
    Badge(
        modifier = modifier
            .noNarrowerThanTall()
            .defaultMinSize(minWidth = Sizes.badge, minHeight = Sizes.badge)
            .clearAndSetSemantics { contentDescription = spoken },
        containerColor = WorkplaceTheme.colours.urgent,
        contentColor = WorkplaceTheme.colours.onUrgent
    ) {
        Text(shown, style = MaterialTheme.typography.labelMediumEmphasized)
    }
}

/** Keeps one digit in a circle at every text size. */
private fun Modifier.noNarrowerThanTall(): Modifier = layout { measurable, constraints ->
    val tall = measurable.minIntrinsicHeight(constraints.maxWidth).coerceAtMost(constraints.maxWidth)
    val badge = measurable.measure(constraints.copy(minWidth = maxOf(constraints.minWidth, tall)))
    layout(badge.width, badge.height) { badge.placeRelative(0, 0) }
}

private const val MOST_SHOWN = 99
