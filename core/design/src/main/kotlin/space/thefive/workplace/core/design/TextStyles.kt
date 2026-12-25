package space.thefive.workplace.core.design

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** The one place that names the font. It is the phone's own until the brand font is approved. */
private val WorkplaceFont: FontFamily = FontFamily.Default

private fun style(
    size: TextUnit,
    line: TextUnit,
    weight: FontWeight,
    spacing: TextUnit = 0.sp,
    emphasized: Boolean = false
): TextStyle = TextStyle(
    fontFamily = WorkplaceFont,
    fontSize = size,
    lineHeight = line,
    fontWeight = if (emphasized) FontWeight.Bold else weight,
    letterSpacing = spacing,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
)

private fun displayLarge(emphasized: Boolean) = style(44.sp, 48.sp, FontWeight.SemiBold, (-1).sp, emphasized)
private fun displayMedium(emphasized: Boolean) = style(36.sp, 40.sp, FontWeight.SemiBold, (-0.4).sp, emphasized)
private fun displaySmall(emphasized: Boolean) = style(29.sp, 32.sp, FontWeight.SemiBold, (-0.3).sp, emphasized)
private fun headlineLarge(emphasized: Boolean) = style(28.sp, 32.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun headlineMedium(emphasized: Boolean) = style(24.sp, 28.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun headlineSmall(emphasized: Boolean) = style(22.sp, 27.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun titleLarge(emphasized: Boolean) = style(20.sp, 24.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun titleMedium(emphasized: Boolean) = style(16.sp, 21.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun titleSmall(emphasized: Boolean) = style(15.sp, 20.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun bodyLarge(emphasized: Boolean) = style(16.sp, 22.sp, FontWeight.Normal, emphasized = emphasized)
private fun bodyMedium(emphasized: Boolean) = style(15.sp, 21.sp, FontWeight.Normal, emphasized = emphasized)
private fun bodySmall(emphasized: Boolean) = style(13.5.sp, 18.sp, FontWeight.Normal, emphasized = emphasized)
private fun labelLarge(emphasized: Boolean) = style(15.5.sp, 20.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun labelMedium(emphasized: Boolean) = style(12.5.sp, 16.sp, FontWeight.SemiBold, emphasized = emphasized)
private fun labelSmall(emphasized: Boolean) = style(12.sp, 16.sp, FontWeight.SemiBold, emphasized = emphasized)

/** The largest text there is, for [WorkplaceBigNumber]. */
internal val BigNumberStyle = style(72.sp, 72.sp, FontWeight.Bold, (-3).sp, emphasized = true)

internal val WorkplaceTypography = Typography(
    displayLarge = displayLarge(emphasized = false),
    displayMedium = displayMedium(emphasized = false),
    displaySmall = displaySmall(emphasized = false),
    headlineLarge = headlineLarge(emphasized = false),
    headlineMedium = headlineMedium(emphasized = false),
    headlineSmall = headlineSmall(emphasized = false),
    titleLarge = titleLarge(emphasized = false),
    titleMedium = titleMedium(emphasized = false),
    titleSmall = titleSmall(emphasized = false),
    bodyLarge = bodyLarge(emphasized = false),
    bodyMedium = bodyMedium(emphasized = false),
    bodySmall = bodySmall(emphasized = false),
    labelLarge = labelLarge(emphasized = false),
    labelMedium = labelMedium(emphasized = false),
    labelSmall = labelSmall(emphasized = false),
    displayLargeEmphasized = displayLarge(emphasized = true),
    displayMediumEmphasized = displayMedium(emphasized = true),
    displaySmallEmphasized = displaySmall(emphasized = true),
    headlineLargeEmphasized = headlineLarge(emphasized = true),
    headlineMediumEmphasized = headlineMedium(emphasized = true),
    headlineSmallEmphasized = headlineSmall(emphasized = true),
    titleLargeEmphasized = titleLarge(emphasized = true),
    titleMediumEmphasized = titleMedium(emphasized = true),
    titleSmallEmphasized = titleSmall(emphasized = true),
    bodyLargeEmphasized = bodyLarge(emphasized = true),
    bodyMediumEmphasized = bodyMedium(emphasized = true),
    bodySmallEmphasized = bodySmall(emphasized = true),
    labelLargeEmphasized = labelLarge(emphasized = true),
    labelMediumEmphasized = labelMedium(emphasized = true),
    labelSmallEmphasized = labelSmall(emphasized = true)
)

/** Arabic letters join, so they are never pushed closer together. */
internal val JoinedTypography = with(WorkplaceTypography) {
    copy(
        displayLarge = displayLarge.copy(letterSpacing = TextUnit.Unspecified),
        displayMedium = displayMedium.copy(letterSpacing = TextUnit.Unspecified),
        displaySmall = displaySmall.copy(letterSpacing = TextUnit.Unspecified),
        displayLargeEmphasized = displayLargeEmphasized.copy(letterSpacing = TextUnit.Unspecified),
        displayMediumEmphasized = displayMediumEmphasized.copy(letterSpacing = TextUnit.Unspecified),
        displaySmallEmphasized = displaySmallEmphasized.copy(letterSpacing = TextUnit.Unspecified)
    )
}

/** From this text scale on, words get the whole width and are never shortened. */
const val LARGE_TEXT = 1.3f
