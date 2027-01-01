package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp

/** A rounded square tile for a setting or option row. The row says what it is, so TalkBack skips the tile. */
@Composable
fun WorkplaceRoundedTile(
    @DrawableRes icon: Int,
    colour: SoftColour,
    modifier: Modifier = Modifier,
    small: Boolean = false
) {
    RoundedTile(
        icon = icon,
        container = colour.background,
        content = colour.content,
        size = if (small) Sizes.iconTileSmall else Sizes.iconTile,
        corner = if (small) Corners.small else Corners.tile,
        modifier = modifier
    )
}

/** The dark tile with a yellow mark that stands for Workplace in app choices. */
@Composable
fun WorkplaceAppTile(modifier: Modifier = Modifier, @DrawableRes icon: Int = R.drawable.design_ic_web) {
    val colours = WorkplaceTheme.colours
    RoundedTile(
        icon = icon,
        container = colours.appTile,
        content = colours.onAppTile,
        size = Sizes.iconTile,
        corner = Corners.tile,
        modifier = modifier
    )
}

/** The logo of another company on a white tile. The row says whose it is, so TalkBack skips the tile. */
@Composable
fun WorkplaceLogoTile(@DrawableRes logo: Int, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val shape = RoundedCornerShape(Corners.tile)
    Box(
        modifier
            .size(Sizes.iconTile)
            .background(colours.logoTile, shape)
            .border(Sizes.line, colours.logoRing, shape),
        contentAlignment = Alignment.Center
    ) {
        Image(painterResource(logo), contentDescription = null, modifier = Modifier.size(Sizes.logo))
    }
}

/** A soft translucent tile that sits inside a coloured top banner. */
@Composable
fun WorkplaceVeilTile(@DrawableRes icon: Int, modifier: Modifier = Modifier) {
    RoundedTile(
        icon = icon,
        container = WorkplaceTheme.colours.veil,
        content = LocalContentColor.current,
        size = Sizes.iconTileSmall,
        corner = Corners.small,
        modifier = modifier
    )
}

@Composable
private fun RoundedTile(
    @DrawableRes icon: Int,
    container: Color,
    content: Color,
    size: Dp,
    corner: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(Sizes.iconSmall),
            tint = content
        )
    }
}
