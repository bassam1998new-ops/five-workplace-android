package space.thefive.workplace.core.design

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font as FontFile
import android.graphics.fonts.FontFamily as FileFamily
import android.os.Build
import androidx.annotation.FontRes
import androidx.annotation.RequiresApi
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

/** Every weight the design uses. */
private val Weights = listOf(400, 500, 550, 600, 650, 700)

internal val TextFont = workplaceFont(roundness = 60f)
internal val TitleFont = workplaceFont(roundness = 100f)

@OptIn(ExperimentalTextApi::class)
private fun workplaceFont(roundness: Float) = FontFamily(
    Weights.map { weight ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            BothScriptsFont(FontWeight(weight), roundness)
        } else {
            // Android 9 cannot join two font files, so Arabic is in the phone's own letters there.
            Font(R.font.design_gsf, FontWeight(weight), variationSettings = latinSettings(weight, roundness))
        }
    }
)

private fun latinSettings(weight: Int, roundness: Float) = FontVariation.Settings(
    FontVariation.weight(weight),
    FontVariation.width(96f),
    FontVariation.Setting("ROND", roundness)
)

/** Google Sans Flex, with Alexandria for the Arabic letters that it does not have. */
@RequiresApi(Build.VERSION_CODES.Q)
private class BothScriptsFont(override val weight: FontWeight, val roundness: Float) :
    AndroidFont(FontLoadingStrategy.Blocking, BothScriptsLoader, FontVariation.Settings()) {
    override val style = FontStyle.Normal
}

@RequiresApi(Build.VERSION_CODES.Q)
private object BothScriptsLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface {
        val weight = font.weight.weight
        val roundness = (font as BothScriptsFont).roundness
        val latin = family(context, R.font.design_gsf, weight, "'wght' $weight, 'wdth' 96, 'ROND' $roundness")
        val arabic = family(context, R.font.design_alexandria, weight, "'wght' $weight")
        return Typeface.CustomFallbackBuilder(latin)
            .addCustomFallback(arabic)
            .setSystemFallback("sans-serif")
            .build()
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface = loadBlocking(context, font)

    private fun family(context: Context, @FontRes file: Int, weight: Int, settings: String): FileFamily {
        val font = FontFile.Builder(context.resources, file).setWeight(weight).setFontVariationSettings(settings)
        return FileFamily.Builder(font.build()).build()
    }
}
