package space.thefive.workplace.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Distances between things. */
object Spacing {
    val hair: Dp = 3.dp
    val tiny: Dp = 4.dp
    val small: Dp = 8.dp
    val medium: Dp = 12.dp
    val large: Dp = 16.dp
    val page: Dp = 20.dp
    val section: Dp = 28.dp
}

/** Sizes of things. */
object Sizes {
    val touch: Dp = 48.dp
    val icon: Dp = 24.dp
    val iconSmall: Dp = 20.dp
    val iconTiny: Dp = 16.dp
    val buttonSmall: Dp = 40.dp
    val button: Dp = 52.dp
    val buttonLarge: Dp = 60.dp
    val row: Dp = 68.dp
    val faceSmall: Dp = 34.dp
    val face: Dp = 50.dp
    val faceLarge: Dp = 132.dp
    val pill: Dp = 26.dp
    val badge: Dp = 22.dp
    val line: Dp = 1.5.dp
    val dockLine: Dp = 62.dp
    val choice: Dp = 44.dp
    val decisionCard: Dp = 376.dp

    /** How much of each card shows under the one before it. */
    val deckStep: Dp = 12.dp
    val dotSmallest: Dp = 11.dp
    val dotLargest: Dp = 18.dp
    val dotRim: Dp = 2.5.dp
    val swipeIcon: Dp = 44.dp
    val swipeThreshold: Dp = 92.dp
    val flingDistance: Dp = 40.dp
    val wave: Dp = 20.dp
    val handleWidth: Dp = 36.dp
    val handleHeight: Dp = 4.5.dp
    val menuRow: Dp = 50.dp
    val menuWidth: Dp = 210.dp
    val picture: Dp = 180.dp
}

/** Corner radii. */
object Corners {
    val tiny: Dp = 6.dp
    val small: Dp = 12.dp
    val pressed: Dp = 14.dp
    val switchedOn: Dp = 16.dp
    val medium: Dp = 18.dp
    val group: Dp = 24.dp
    val snack: Dp = 16.dp
    val menu: Dp = 20.dp
    val bubble: Dp = 22.dp
    val card: Dp = 36.dp
    val sheet: Dp = 32.dp
}

internal val WorkplaceShapes = Shapes(
    extraSmall = RoundedCornerShape(Corners.tiny),
    small = RoundedCornerShape(Corners.small),
    medium = RoundedCornerShape(Corners.medium),
    large = RoundedCornerShape(Corners.group),
    extraLarge = RoundedCornerShape(Corners.sheet)
)
