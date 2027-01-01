package space.thefive.workplace

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BadSampleOnPhoneTest {
    @Test
    fun aFailingTestOnThePhoneTurnsUiTestsRed() {
        assertThat(1).isEqualTo(2)
    }
}
