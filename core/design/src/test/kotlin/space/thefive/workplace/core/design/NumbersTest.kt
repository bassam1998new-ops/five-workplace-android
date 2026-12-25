package space.thefive.workplace.core.design

import com.google.common.truth.Truth.assertThat
import java.util.Locale
import org.junit.After
import org.junit.Test

class NumbersTest {
    private val before = Locale.getDefault()

    @After
    fun useTheOldLocaleAgain() = Locale.setDefault(before)

    @Test
    fun `digits are the same on an Arabic phone`() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))

        assertThat(numberText(1203)).isEqualTo("1,203")
        assertThat(listOf(5L, 754L, 3725L).map(::elapsedText)).containsExactly("0:05", "12:34", "1:02:05").inOrder()
    }
}
