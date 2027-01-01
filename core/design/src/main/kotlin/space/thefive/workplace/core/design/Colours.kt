package space.thefive.workplace.core.design

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Every colour of the app by name. Pages read these through [WorkplaceTheme], never as numbers. */
@Immutable
data class WorkplaceColours(
    val isNight: Boolean,
    val page: Color,
    val raised: Color,
    val sheet: Color,

    /** A row that stands out on a [sheet]. */
    val sheetRow: Color,
    val bar: Color,
    val field: Color,
    val fieldStrong: Color,
    val text: Color,
    val textQuiet: Color,
    val line: Color,
    val scrim: Color,
    val action: Color,
    val onAction: Color,
    val urgent: Color,
    val onUrgent: Color,
    val urgentSoft: Color,
    val onUrgentSoft: Color,
    val urgentText: Color,
    val good: Color,
    val goodText: Color,
    val onGood: Color,
    val focus: Color,
    val lilac: Color,
    val butter: Color,
    val mint: Color,
    val peach: Color,
    val sky: Color,

    /** The lighter sky, behind the picture of the office. */
    val skyPale: Color,
    val lime: Color,
    val cloud: Color,
    val onSoft: Color,
    val onSoftQuiet: Color,

    /** The name of someone who is spoken to in a message. */
    val mention: Color,
    val snackAction: Color,
    /** Half transparent light on a soft coloured card, for the buttons and labels that sit on it. */
    val veil: Color,
    /** Laid thinly over what lies behind, to push it back. */
    val shade: Color,
    /** The dark icon tile that marks Workplace itself, unchanged at night. */
    val appTile: Color,
    val onAppTile: Color,

    /** Under the logo of another company, by day and by night, with a thin ring around it. */
    val logoTile: Color,
    val logoRing: Color
)

val DayColours = WorkplaceColours(
    isNight = false,
    page = Color(0xFFFBFAF7),
    raised = Color(0xFFFFFFFF),
    sheet = Color(0xFFF5F4F0),
    sheetRow = Color(0xFFFFFFFF),
    bar = Color(0xFFEFEDE7),
    field = Color(0xFFE9E7E0),
    fieldStrong = Color(0xFFE1DED5),
    text = Color(0xFF1A1A17),
    textQuiet = Color(0xFF5F5E57),
    line = Color(0xFFDAD7CD),
    scrim = Color(0x77000000),
    action = Color(0xFF121211),
    onAction = Color(0xFFFFFFFF),
    urgent = Color(0xFFD03F34),
    onUrgent = Color(0xFFFFFFFF),
    urgentSoft = Color(0xFFFBDDD8),
    onUrgentSoft = Color(0xFF7A1A12),
    urgentText = Color(0xFFC4352B),
    good = Color(0xFF2FA365),
    goodText = Color(0xFF1F7A49),
    onGood = Color(0xFFFFFFFF),
    focus = Color(0xFF8B6FE0),
    lilac = Color(0xFFD3CDF6),
    butter = Color(0xFFF6D06A),
    mint = Color(0xFFCBE9D3),
    peach = Color(0xFFF5CBB6),
    sky = Color(0xFFC3D9F1),
    skyPale = Color(0xFFCFE1F2),
    lime = Color(0xFFD5E39C),
    cloud = Color(0xFFE6E5DF),
    onSoft = Color(0xFF1A1A17),
    onSoftQuiet = Color(0xFF4B4A45),
    mention = Color(0xFF5146C7),
    snackAction = Color(0xFFF6D06A),
    veil = Color(0x80FFFFFF),
    shade = Color(0xFF000000),
    appTile = Color(0xFF121211),
    onAppTile = Color(0xFFF6D06A),
    logoTile = Color(0xFFFFFFFF),
    logoRing = Color(0xFFE4E2DA)
)

val NightColours = WorkplaceColours(
    isNight = true,
    page = Color(0xFF121211),
    raised = Color(0xFF1B1B19),
    sheet = Color(0xFF1C1C1A),
    sheetRow = Color(0xFF2C2C29),
    bar = Color(0xFF232321),
    field = Color(0xFF2C2C29),
    fieldStrong = Color(0xFF383834),
    text = Color(0xFFF1F0EA),
    textQuiet = Color(0xFFB1AFA5),
    line = Color(0xFF3C3B36),
    scrim = Color(0x77000000),
    action = Color(0xFFF4F3EE),
    onAction = Color(0xFF121211),
    urgent = Color(0xFFF0766B),
    onUrgent = Color(0xFF121211),
    urgentSoft = Color(0xFF5A2620),
    onUrgentSoft = Color(0xFFFFDAD4),
    urgentText = Color(0xFFFF8A80),
    good = Color(0xFF5CCB8E),
    goodText = Color(0xFF5CCB8E),
    onGood = Color(0xFF121211),
    focus = Color(0xFF8B6FE0),
    lilac = Color(0xFF4B4577),
    butter = Color(0xFF6A5216),
    mint = Color(0xFF2B5238),
    peach = Color(0xFF6B3E2A),
    sky = Color(0xFF2B4B6B),
    skyPale = Color(0xFF1B2A3A),
    lime = Color(0xFF4C561F),
    cloud = Color(0xFF3B3A35),
    onSoft = Color(0xFFF6F4EC),
    onSoftQuiet = Color(0xFFD9D6CA),
    mention = Color(0xFFC9C2FF),
    snackAction = Color(0xFF7A5200),
    veil = Color(0x44000000),
    shade = Color(0xFF000000),
    appTile = Color(0xFF121211),
    onAppTile = Color(0xFFF6D06A),
    logoTile = Color(0xFFFFFFFF),
    logoRing = Color(0xFFE4E2DA)
)

internal val LocalWorkplaceColours = staticCompositionLocalOf { DayColours }
