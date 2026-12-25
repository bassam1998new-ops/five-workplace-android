package space.thefive.workplace.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.max
import kotlin.math.min
import org.junit.Test

class ColourContrastTest {
    @Test
    fun `text is readable by day`() = assertReadable(DayColours)

    @Test
    fun `text is readable by night`() = assertReadable(NightColours)

    @Test
    fun `signs on green stand out by day and by night`() {
        listOf(DayColours, NightColours).forEach { colours ->
            assertWithMessage("onGood, night ${colours.isNight}")
                .that(contrast(colours.onGood, colours.good))
                .isAtLeast(SIGN_CONTRAST)
        }
    }

    private fun assertReadable(colours: WorkplaceColours) {
        textPairs(colours).forEach { (name, text, background) ->
            assertWithMessage(name).that(contrast(text, background)).isAtLeast(TEXT_CONTRAST)
        }
    }

    private fun textPairs(colours: WorkplaceColours): List<Triple<String, Color, Color>> = with(colours) {
        val plain = listOf(page, raised, sheet, bar, field, fieldStrong).flatMapIndexed { index, background ->
            listOf(
                Triple("text on plain $index", text, background),
                Triple("quiet text on plain $index", textQuiet, background)
            )
        }
        val soft = listOf(lilac, butter, mint, peach, sky, lime, cloud).flatMapIndexed { index, background ->
            listOf(
                Triple("text on soft $index", onSoft, background),
                Triple("quiet text on soft $index", onSoftQuiet, background)
            )
        }
        val signals = listOf(page, raised, sheet).flatMapIndexed { index, background ->
            listOf(
                Triple("urgent text on plain $index", urgentText, background),
                Triple("good text on plain $index", goodText, background)
            )
        }
        plain + soft + signals + listOf(
            Triple("name in a message", mention, bar),
            Triple("name in an own message", mention, lilac),
            Triple("action", onAction, action),
            Triple("urgent", onUrgent, urgent),
            Triple("urgent soft", onUrgentSoft, urgentSoft),
            Triple("snackbar action", snackAction, action)
        )
    }

    private fun contrast(one: Color, other: Color): Float {
        val first = one.luminance() + 0.05f
        val second = other.luminance() + 0.05f
        return max(first, second) / min(first, second)
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5f
        const val SIGN_CONTRAST = 3f
    }
}
