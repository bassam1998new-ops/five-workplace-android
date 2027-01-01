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
        val broken = listOf(
            "poll" to ID,
            "Task" to ID,
            null to ID,
            "task" to null,
            "task" to "",
            "task" to "$ID/x",
            "task" to "a".repeat(200)
        )

        broken.forEach { (kind, id) ->
            assertThat(pageOfLink(kind, id)).isEqualTo(UnknownLinkPage)
        }
    }

    @Test
    fun `web links open every item kind`() {
        ItemKind.entries.forEach { kind ->
            assertThat(pageOfUrl("https://workplace.thefive.space/${kind.word}/$ID")).isEqualTo(ItemPage(kind, ID))
        }
    }

    @Test
    fun `the end of a web link, its port and its letter case change nothing`() {
        val same = listOf(
            "https://workplace.thefive.space/task/$ID/",
            "https://workplace.thefive.space/task/$ID?from=email#top",
            "https://workplace.thefive.space/task/${ID.uppercase()}",
            "HTTPS://WORKPLACE.THEFIVE.SPACE:443/task/$ID"
        )

        same.forEach { url -> assertThat(pageOfUrl(url)).isEqualTo(ItemPage(ItemKind.Task, ID)) }
    }

    @Test
    fun `broken, hostile or foreign web links never crash and lead to unknown link`() {
        val hostile = listOf(
            null,
            "",
            "   ",
            "://[broken",
            "https://workplace.thefive.space/" + "a".repeat(3_000),
            "http://workplace.thefive.space/task/$ID",
            "javascript:alert(1)",
            "file:///etc/passwd",
            "intent://workplace.thefive.space/task/$ID",
            "https://evil.example/task/$ID",
            "https://hr.thefive.space/task/$ID",
            "https://workplace.thefive.space.evil.example/task/$ID",
            "https://sub.workplace.thefive.space/task/$ID",
            "https://workplace.thefive.space@evil.example/task/$ID",
            "https://user:pass@workplace.thefive.space/task/$ID",
            "https://workplace.thefive.space\\@evil.example/task/$ID",
            "https://workplace.thefive.space:8443/task/$ID",
            "https://workplace.thefive.space/task/$ID/extra",
            "https://workplace.thefive.space/task/not-a-uuid",
            "https://workplace.thefive.space/Task/$ID",
            "https://workplace.thefive.space/../task/$ID",
            "https://workplace.thefive.space/./task/$ID",
            "https://workplace.thefive.space/chat//task/$ID",
            "https://workplace.thefive.space/task%2f$ID",
            "https://workplace.thefive.space/task%5c$ID",
            "https://workplace.thefive.space/task/$ID%00",
            "https://workplace.thefive.space",
            "https://workplace.thefive.space/chat",
            "https://workplace.thefive.space/api/workplace/v1/health",
            "https://workplace.thefive.space/auth/callback",
            "https://workplace.thefive.space/signin",
            "https://workplace.thefive.space/task/$ID\n"
        )

        hostile.forEach { url ->
            assertThat(pageOfUrl(url)).isEqualTo(UnknownLinkPage)
        }
    }

    private companion object {
        const val ID = "3f0c9a52-7d1e-4b6a-9c58-0a1b2c3d4e5f"
    }
}
