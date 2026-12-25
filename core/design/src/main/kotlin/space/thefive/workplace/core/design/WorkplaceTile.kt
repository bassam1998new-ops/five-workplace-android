package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/** An icon on a soft shape in front of a row. The row says what it is, so TalkBack does not hear the tile. */
@Composable
fun WorkplaceTile(
    @DrawableRes icon: Int,
    colour: SoftColour,
    modifier: Modifier = Modifier,
    shape: FaceShape = FaceShape.Cookie4,
    size: Dp = Sizes.choice
) {
    FaceArt(Face(name = "", look = FaceLook(shape, colour), icon = icon), size, modifier)
}
