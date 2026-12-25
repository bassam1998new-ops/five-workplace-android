package space.thefive.workplace.core.shell

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PageOfLinkTest {
    @Test
    fun `each kind leads to its page`() {
        val kinds = listOf("chat", "task", "project", "report", "person", "room", "agent")

        assertThat(kinds.map { pageOfLink(it, ID) }).isEqualTo(ItemKind.entries.map { ItemPage(it, ID) })
    }

    @Test
    fun `an id in capitals is the same id`() {
        assertThat(pageOfLink("task", ID.uppercase())).isEqualTo(ItemPage(ItemKind.Task, ID))
    }

    @Test
    fun `anything else is an unknown link`() {
        val broken = listOf("poll" to ID, "Task" to ID, null to ID, "task" to null, "task" to "", "task" to "$ID/x")

        broken.forEach { (kind, id) ->
            assertThat(pageOfLink(kind, id)).isEqualTo(UnknownLinkPage)
        }
    }

    private companion object {
        const val ID = "3f0c9a52-7d1e-4b6a-9c58-0a1b2c3d4e5f"
    }
}
