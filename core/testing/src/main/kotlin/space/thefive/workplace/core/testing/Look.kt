package space.thefive.workplace.core.testing

import org.junit.rules.ExternalResource
import org.robolectric.RuntimeEnvironment

/** The ways every part and page is drawn and checked. */
enum class Look(val language: String, val night: Boolean = false, val textScale: Float = 1f) {
    DAY("en"),
    NIGHT("en", night = true),
    ARABIC("ar"),
    LARGEST_TEXT("en", textScale = 2f),
    LARGEST_TEXT_ARABIC("ar", textScale = 2f)
}

const val PHONE_HEIGHT = 915

/** The screen takes its language and direction when it starts, so put this rule around the Compose rule. */
class PhoneRule(private val look: Look, private val height: Int = PHONE_HEIGHT) : ExternalResource() {
    override fun before() {
        val night = if (look.night) "night" else "notnight"
        RuntimeEnvironment.setQualifiers("${look.language}-w412dp-h${height}dp-$night-xhdpi")
        RuntimeEnvironment.setFontScale(look.textScale)
    }
}
