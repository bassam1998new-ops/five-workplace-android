package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonShapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign

/** The main thing to do, and beside it a menu of other ways. Put the menu in [menu]: it opens at the arrow. */
@Composable
fun WorkplaceSplitButton(
    text: String,
    onClick: () -> Unit,
    moreName: String,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    menu: @Composable () -> Unit = {}
) {
    val colours = WorkplaceTheme.colours
    val buttonColours = ButtonDefaults.buttonColors(
        containerColor = colours.action,
        contentColor = colours.onAction
    )
    val round = Sizes.buttonLarge / 2
    val inner = Corners.small
    val pressed = RoundedCornerShape(Corners.menu)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.hair),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SplitButtonDefaults.LeadingButton(
            onClick = onClick,
            modifier = Modifier.weight(1f).heightIn(min = Sizes.buttonLarge),
            shapes = SplitButtonShapes(RoundedCornerShape(round, inner, inner, round), pressed, null),
            colors = buttonColours,
            elevation = null
        ) {
            Row(
                modifier = Modifier.weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
                }
                Text(text = text, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
            }
        }
        Box {
            SplitButtonDefaults.TrailingButton(
                onClick = onMore,
                modifier = Modifier.width(Sizes.event).height(Sizes.buttonLarge),
                shapes = SplitButtonShapes(RoundedCornerShape(inner, round, round, inner), pressed, null),
                colors = buttonColours,
                elevation = null
            ) { Icon(painterResource(R.drawable.design_ic_expand_less), contentDescription = moreName) }
            menu()
        }
    }
}
