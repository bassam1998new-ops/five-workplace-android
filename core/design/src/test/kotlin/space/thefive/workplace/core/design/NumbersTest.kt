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

    @Test
    fun `a share is rounded as usual, and only what is finished is 100 percent`() {
        val shares = listOf(0f, 0.004f, 0.005f, 5f / 14, 0.996f, 1f)

        assertThat(shares.map(::percentText)).containsExactly("0%", "0%", "1%", "36%", "99%", "100%").inOrder()
    }
}
