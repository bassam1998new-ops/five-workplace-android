package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration

/**
 * What will happen, one line each, before the person says yes to something big.
 *
 * @param wide over the whole width, or only as wide as the longest line.
 */
@Composable
fun WorkplacePoints(points: List<String>, modifier: Modifier = Modifier, wide: Boolean = true) {
    val colours = WorkplaceTheme.colours
    Column(
        modifier = if (wide) modifier.fillMaxWidth() else modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.rowGap)
    ) {
        points.forEach { point ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                Box(Modifier.size(Sizes.icon).background(colours.mint, CircleShape), Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.design_ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.iconTiny),
                        tint = colours.onSoft
                    )
                }
                Text(text = point, color = colours.text, style = PointStyle)
            }
        }
    }
}

/** An underlined line of words that leads somewhere else, next to the main thing a page asks. */
@Composable
fun WorkplaceTextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = Sizes.touch)
            .wrapContentHeight()
            .padding(horizontal = Spacing.tiny),
        color = WorkplaceTheme.colours.text,
        textDecoration = TextDecoration.Underline,
        style = MaterialTheme.typography.labelLarge
    )
}

/** "or" between two ways to do the same thing. */
@Composable
fun WorkplaceOr(modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(Modifier.weight(1f), color = colours.line)
        Text(
            text = stringResource(R.string.design_or),
            color = colours.textQuiet,
            style = MaterialTheme.typography.titleSmall
        )
        HorizontalDivider(Modifier.weight(1f), color = colours.line)
    }
}
