package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration

/**
 * A low line under the bar that tells how the page stands.
 *
 * @param icon null while something is still loading; a moving shape takes its place.
 */
@Composable
fun WorkplaceStrip(
    text: String,
    colour: SoftColour,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    action: WindowAction? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(Corners.snack),
        color = colour.background,
        contentColor = colour.content
    ) {
        Row(
            modifier = Modifier.heightIn(min = Sizes.choice).padding(horizontal = Spacing.button),
            horizontalArrangement = Arrangement.spacedBy(Spacing.pill),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon == null) {
                WorkplaceLoading(stringResource(R.string.design_loading), size = Sizes.icon)
            } else {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
            }
            Text(
                text = text,
                modifier = Modifier.weight(1f).padding(vertical = Spacing.tiny),
                style = MaterialTheme.typography.titleSmall
            )
            if (action != null) {
                TextButton(onClick = action.onClick) {
                    Text(
                        text = action.text,
                        color = colour.content,
                        textDecoration = TextDecoration.Underline,
                        style = MaterialTheme.typography.titleSmallEmphasized
                    )
                }
            }
        }
    }
}
