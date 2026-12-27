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
    fun `web links open every item kind in singular, plural, or wp-prefixed paths`() {
        val expected = listOf(
            "https://workplace.thefive.space/chat/$ID" to ItemPage(ItemKind.Chat, ID),
            "https://workplace.thefive.space/chats/$ID/" to ItemPage(ItemKind.Chat, ID),
            "https://workplace.thefive.space/task/$ID?from=email#top" to ItemPage(ItemKind.Task, ID),
            "https://workplace.thefive.space/tasks/${ID.uppercase()}" to ItemPage(ItemKind.Task, ID),
            "https://workplace.thefive.space/project/$ID" to ItemPage(ItemKind.Project, ID),
            "https://workplace.thefive.space/projects/$ID" to ItemPage(ItemKind.Project, ID),
            "https://workplace.thefive.space/report/$ID" to ItemPage(ItemKind.Report, ID),
            "https://workplace.thefive.space/reports/$ID" to ItemPage(ItemKind.Report, ID),
            "https://workplace.thefive.space/person/$ID" to ItemPage(ItemKind.Person, ID),
            "https://workplace.thefive.space/people/$ID" to ItemPage(ItemKind.Person, ID),
            "https://workplace.thefive.space/room/$ID" to ItemPage(ItemKind.Room, ID),
            "https://workplace.thefive.space/rooms/$ID" to ItemPage(ItemKind.Room, ID),
            "https://workplace.thefive.space/agent/$ID" to ItemPage(ItemKind.Agent, ID),
            "https://workplace.thefive.space/agents/$ID" to ItemPage(ItemKind.Agent, ID),
            "https://workplace.thefive.space/wp/task/$ID" to ItemPage(ItemKind.Task, ID),
            "HTTPS://WORKPLACE.THEFIVE.SPACE:443/chat/$ID" to ItemPage(ItemKind.Chat, ID)
        )

        expected.forEach { (url, page) ->
            assertThat(pageOfUrl(url)).isEqualTo(page)
        }
    }

    @Test
    fun `web links to root and top-level tabs open their home pages`() {
        val expected = listOf(
            "https://workplace.thefive.space" to HomePage(Tab.Now),
            "https://workplace.thefive.space/" to HomePage(Tab.Now),
            "https://workplace.thefive.space/wp" to HomePage(Tab.Now),
            "https://workplace.thefive.space/now" to HomePage(Tab.Now),
            "https://workplace.thefive.space/home" to HomePage(Tab.Now),
            "https://workplace.thefive.space/office" to HomePage(Tab.Office),
            "https://workplace.thefive.space/chat" to HomePage(Tab.Chat),
            "https://workplace.thefive.space/work" to HomePage(Tab.Work),
            "https://workplace.thefive.space/tasks" to HomePage(Tab.Work),
            "https://workplace.thefive.space/wp/agents/" to HomePage(Tab.Agents)
        )

        expected.forEach { (url, page) ->
            assertThat(pageOfUrl(url)).isEqualTo(page)
        }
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
            "https://workplace.thefive.space/wp/wp/task/$ID",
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
