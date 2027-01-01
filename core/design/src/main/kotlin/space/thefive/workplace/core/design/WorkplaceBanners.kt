package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/**
 * A floating notice at the top of the screen, such as confirmation that links now open in the app.
 *
 * @param colour null for the plain colour of raised things; its icon then stands on yellow.
 * @param action a button under the words.
 */
@Composable
fun WorkplaceTopBanner(
    text: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    colour: SoftColour? = SoftColour.Mint,
    action: WindowAction? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = action == null) { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(Corners.group),
        color = colour?.background ?: WorkplaceTheme.colours.raised,
        contentColor = colour?.content ?: WorkplaceTheme.colours.text,
        shadowElevation = Sizes.bannerElevation
    ) {
        Column(Modifier.padding(Spacing.medium), verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (colour == null) {
                    WorkplaceRoundedTile(icon, SoftColour.Butter, small = true)
                } else {
                    WorkplaceVeilTile(icon)
                }
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            if (action != null) {
                WorkplaceButton(
                    text = action.text,
                    onClick = action.onClick,
                    modifier = Modifier.fillMaxWidth(),
                    kind = WorkplaceButtonKind.Quiet,
                    size = WorkplaceButtonSize.InRow,
                    enabled = action.enabled
                )
            }
        }
    }
}

/** A notice on a page. Its action lies under the words, over the whole card or, when not [wide], only as wide as its word. */
@Composable
fun WorkplaceNoticeCard(
    text: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    colour: SoftColour = SoftColour.Butter,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    wide: Boolean = true
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.menu),
        color = colour.background,
        contentColor = colour.content
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSmall)
                )
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            if (actionText != null && onAction != null) {
                WorkplaceButton(
                    text = actionText,
                    onClick = onAction,
                    modifier = if (wide) Modifier.fillMaxWidth() else Modifier,
                    kind = WorkplaceButtonKind.OnSoft,
                    size = if (wide) WorkplaceButtonSize.OnPage else WorkplaceButtonSize.Small
                )
            }
        }
    }
}
