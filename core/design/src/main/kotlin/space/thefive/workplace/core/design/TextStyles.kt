package space.thefive.workplace.core.design

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private fun style(
    size: TextUnit,
    line: TextUnit,
    weight: Int,
    spacing: TextUnit = 0.sp,
    family: FontFamily = TextFont
): TextStyle = TextStyle(
    fontFamily = family,
    fontSize = size,
    lineHeight = line,
    fontWeight = FontWeight(weight),
    letterSpacing = spacing,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
)

/** The largest text there is, for [WorkplaceBigNumber]. */
internal val BigNumberStyle = style(72.sp, 72.sp, 700, (-3).sp)

/** The number on a [WorkplaceBadge]. */
internal val BadgeStyle = style(11.sp, 16.sp, 650)

/** The word on a [WorkplaceTag]. */
internal val TagStyle = style(12.sp, 15.sp, 550)

/** The words on a button at the foot of a page or a sheet. */
internal val LargeButtonStyle = style(16.sp, 20.sp, 550)

/** The words typed in a [WorkplaceTextField]. */
internal val FieldStyle = style(16.sp, 22.sp, 500)

/** The words typed in a low field: alone on a page, or above a list. */
internal val LowFieldStyle = style(16.sp, 22.sp, 400)

/** A digit in a [WorkplaceCodeField]. */
internal val DigitStyle = style(22.sp, 28.sp, 650)

/** The hour and the minutes in a [WorkplaceTimeWindow]. */
internal val TimeStyle = style(36.sp, 40.sp, 650)

/** A line of [WorkplacePoints]. */
internal val PointStyle = style(16.sp, 22.sp, 400)

/** The words of an item in a [WorkplaceMenu]. */
internal val MenuStyle = style(14.sp, 20.sp, 450)

/** The text under the title of a page that holds only a message. */
internal val LeadStyle = style(18.sp, 25.sp, 400)

/** The title of a page that holds only a message. */
private val MessageTitle = style(42.sp, 46.sp, 650)
private val LargeNumber = style(34.sp, 34.sp, 650, (-1.5).sp)

/** The large title of a page with one question. */
private val QuestionTitle = style(24.sp, 25.sp, 650, (-0.5).sp, TitleFont)
private val PageTitle = style(24.sp, 30.sp, 550)
private val CardTitle = style(22.sp, 24.sp, 600, (-0.3).sp, TitleFont)
private val SheetTitle = style(20.sp, 23.sp, 600, (-0.3).sp, TitleFont)
private val BarTitle = style(20.sp, 24.sp, 500)
private val EmptyTitle = style(18.sp, 22.sp, 600)
private val SectionTitle = style(16.sp, 20.sp, 650)
private val RowTitle = style(14.sp, 20.sp, 500)
private val RowTitleStrong = style(14.sp, 20.sp, 600)
private val RunningText = style(14.sp, 20.sp, 400)
private val QuietText = style(12.sp, 16.sp, 400)
private val QuietTextStrong = style(12.sp, 16.sp, 550)
private val ButtonText = style(14.sp, 20.sp, 550)
private val SmallButtonText = style(13.sp, 20.sp, 550)
private val SmallLabel = style(12.sp, 20.sp, 500)
private val SmallLabelStrong = style(12.sp, 20.sp, 600)

internal val WorkplaceTypography = Typography(
    displayLarge = MessageTitle,
    displayMedium = LargeNumber,
    displaySmall = QuestionTitle,
    headlineLarge = PageTitle,
    headlineMedium = CardTitle,
    headlineSmall = SheetTitle,
    titleLarge = BarTitle,
    titleMedium = SectionTitle,
    titleSmall = RowTitle,
    bodyLarge = RunningText,
    bodyMedium = RunningText,
    bodySmall = QuietText,
    labelLarge = ButtonText,
    labelMedium = SmallButtonText,
    labelSmall = SmallLabel,
    displayLargeEmphasized = MessageTitle,
    displayMediumEmphasized = LargeNumber,
    displaySmallEmphasized = QuestionTitle,
    headlineLargeEmphasized = PageTitle,
    headlineMediumEmphasized = CardTitle,
    headlineSmallEmphasized = SheetTitle,
    titleLargeEmphasized = EmptyTitle,
    titleMediumEmphasized = SectionTitle,
    titleSmallEmphasized = RowTitleStrong,
    bodyLargeEmphasized = RunningText,
    bodyMediumEmphasized = RunningText,
    bodySmallEmphasized = QuietTextStrong,
    labelLargeEmphasized = ButtonText,
    labelMediumEmphasized = SmallButtonText,
    labelSmallEmphasized = SmallLabelStrong
)

/** Arabic letters join, so they are never pushed closer together. */
internal val JoinedTypography = with(WorkplaceTypography) {
    val number = LargeNumber.joined()
    val question = QuestionTitle.joined()
    val card = CardTitle.joined()
    val sheet = SheetTitle.joined()
    copy(
        displayMedium = number,
        displayMediumEmphasized = number,
        displaySmall = question,
        displaySmallEmphasized = question,
        headlineMedium = card,
        headlineMediumEmphasized = card,
        headlineSmall = sheet,
        headlineSmallEmphasized = sheet
    )
}

private fun TextStyle.joined() = copy(letterSpacing = TextUnit.Unspecified)

/** From this text scale on, words get the whole width and are never shortened. */
const val LARGE_TEXT = 1.3f
