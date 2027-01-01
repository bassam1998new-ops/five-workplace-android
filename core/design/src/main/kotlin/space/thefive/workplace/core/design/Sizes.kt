package space.thefive.workplace.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Distances between things. */
object Spacing {
    val none: Dp = 0.dp
    val hair: Dp = 3.dp
    val tiny: Dp = 4.dp
    val narrow: Dp = 6.dp
    val small: Dp = 8.dp
    val tag: Dp = 9.dp
    val pill: Dp = 10.dp
    val medium: Dp = 12.dp
    val rowGap: Dp = 13.dp

    /** Beside the words of a small button, and of one on a page. */
    val button: Dp = 14.dp
    val fieldVertical: Dp = 15.dp
    val wideButton: Dp = 18.dp
    val large: Dp = 16.dp
    val fieldSide: Dp = 17.dp
    val page: Dp = 16.dp

    /** Beside a message that fills the screen. */
    val message: Dp = 22.dp
    val window: Dp = 24.dp
    val section: Dp = 28.dp
}

/** Sizes of things. */
object Sizes {
    val touch: Dp = 48.dp
    val icon: Dp = 24.dp
    val iconSmall: Dp = 20.dp
    val iconTiny: Dp = 16.dp
    val buttonSmall: Dp = 36.dp
    val buttonOnPage: Dp = 44.dp
    val button: Dp = 48.dp
    val buttonLarge: Dp = 52.dp
    val buttonOnSheet: Dp = 54.dp
    val iconButton: Dp = 40.dp
    val row: Dp = 68.dp
    val faceBar: Dp = 32.dp
    val faceSmall: Dp = 34.dp
    val facePicked: Dp = 40.dp
    val face: Dp = 50.dp
    val faceTiny: Dp = 28.dp
    val faceLarge: Dp = 132.dp
    val pill: Dp = 24.dp
    val badge: Dp = 22.dp
    val line: Dp = 1.5.dp
    val stroke: Dp = 2.dp
    val focusRing: Dp = 3.dp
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
    val menuRow: Dp = 44.dp
    val menuWidth: Dp = 210.dp
    val picture: Dp = 180.dp

    /** The picture of a thing, such as a cone, over a page that did not load. */
    val thing: Dp = 150.dp
    val problemButton: Dp = 200.dp
    val dot: Dp = 10.dp
    val chip: Dp = 32.dp
    val chipIcon: Dp = 18.dp
    val check: Dp = 26.dp
    val checkDone: Dp = 30.dp
    val tabLine: Dp = 3.5.dp
    val field: Dp = 56.dp
    val voiceWave: Dp = 28.dp
    val voiceWidth: Dp = 136.dp
    val voiceLine: Dp = 3.dp
    val slideToCancel: Dp = 120.dp
    val photoWidth: Dp = 262.dp
    val photoHeight: Dp = 190.dp
    val attach: Dp = 72.dp
    val fieldTall: Dp = 92.dp
    val timeColumn: Dp = 52.dp
    val event: Dp = 64.dp
    val live: Dp = 62.dp
    val count: Dp = 74.dp
    val document: Dp = 196.dp
    val chart: Dp = 112.dp
    val chartTall: Dp = 216.dp
    val bar: Dp = 26.dp
    val firstStep: Dp = 76.dp
    val weekDayWidth: Dp = 51.dp
    val weekDayHeight: Dp = 78.dp
    val weekDot: Dp = 5.dp
    val nowLine: Dp = 3.dp
    val timerCard: Dp = 84.dp
    val timerButton: Dp = 58.dp
    val milestone: Dp = 28.dp
    val milestoneRow: Dp = 52.dp
    val planStep: Dp = 66.dp
    val faceChip: Dp = 26.dp
    val facePick: Dp = 56.dp
    val pickWidth: Dp = 68.dp
    val dialog: Dp = 372.dp

    val topBar: Dp = 64.dp
    val skeletonLine: Dp = 13.dp
    val dropLine: Dp = 4.dp

    /** Room at the end of a page, so its last row can be scrolled clear of the main action. */
    val pageEnd: Dp = 96.dp
    val iconTile: Dp = 44.dp
    val iconTileSmall: Dp = 36.dp
    val logo: Dp = 24.dp
    val illustration: Dp = 250.dp
    val illustrationSmall: Dp = 158.dp

    /** The moving shape in the middle of a sheet that waits. */
    val loading: Dp = 56.dp
    val illustrationLarge: Dp = 290.dp

    /** Free room under a full-page status, which holds its words a little above the middle. */
    val statusEnd: Dp = 144.dp
    val radio: Dp = 22.dp
    val radioStroke: Dp = 2.5.dp
    val radioSelectedStroke: Dp = 7.dp
    val settingRow: Dp = 58.dp
    val digit: Dp = 66.dp
    val step: Dp = 9.dp
    val stepNow: Dp = 30.dp
    val bannerElevation: Dp = 8.dp
}

/** Corner radii. */
object Corners {
    val none: Dp = 0.dp
    val tiny: Dp = 6.dp
    val optionInner: Dp = 8.dp
    val tick: Dp = 9.dp
    val chip: Dp = 10.dp
    val small: Dp = 12.dp
    val pressed: Dp = 14.dp
    val tile: Dp = 15.dp
    val switchedOn: Dp = 16.dp
    val medium: Dp = 18.dp
    val group: Dp = 24.dp
    val snack: Dp = 16.dp
    val menu: Dp = 20.dp
    val bubble: Dp = 22.dp
    val track: Dp = 26.dp
    val splitOuter: Dp = 30.dp
    val card: Dp = 36.dp
    val project: Dp = 28.dp
    val hero: Dp = 40.dp
    val place: Dp = 26.dp
    val sheet: Dp = 28.dp
    val dialog: Dp = 32.dp
}

internal val WorkplaceShapes = Shapes(
    extraSmall = RoundedCornerShape(Corners.tiny),
    small = RoundedCornerShape(Corners.small),
    medium = RoundedCornerShape(Corners.medium),
    large = RoundedCornerShape(Corners.group),
    extraLarge = RoundedCornerShape(Corners.sheet)
)
