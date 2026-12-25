package space.thefive.workplace.core.design

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The one place that turns numbers into text. SPEC.md asks for Western digits in Arabic too; left to itself, Android
 * would write Arabic-Indic ones there.
 */
fun numberText(number: Int): String = NumberFormat.getIntegerInstance(Locale.ENGLISH).format(number)

/** A [share] from 0 to 1 as "36%", rounded as usual. Only what is really finished says 100%. */
fun percentText(share: Float): String {
    val rounded = (share * WHOLE).roundToInt()
    return numberText(if (share < 1f) rounded.coerceAtMost(WHOLE - 1) else rounded) + "%"
}

/** 12:34, and 1:02:05 from an hour on. */
fun elapsedText(seconds: Long): String {
    val (hours, minutes, rest) = Triple(seconds / HOUR, seconds % HOUR / MINUTE, seconds % MINUTE)
    return if (hours > 0) {
        "%d:%02d:%02d".format(Locale.ENGLISH, hours, minutes, rest)
    } else {
        "%d:%02d".format(Locale.ENGLISH, minutes, rest)
    }
}

private const val WHOLE = 100
private const val MINUTE = 60
private const val HOUR = 3600
