package space.thefive.workplace

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BadSampleTest {
    @Test
    fun `a failing test turns unit-tests red`() {
        assertThat(1).isEqualTo(2)
    }
}
