package space.thefive.workplace.core.shell

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The first page of a tab. */
@Serializable
data class HomePage(val tab: Tab) : NavKey

/** The page of one thing, wherever it was opened from. */
@Serializable
data class ItemPage(val kind: ItemKind, val id: String) : NavKey

/** A link that leads nowhere. */
@Serializable
data object UnknownLinkPage : NavKey

/**
 * The things that have a page of their own.
 *
 * @param word its name in links. Alerts and widgets that are already on a phone use it, so it never changes.
 * @param tab where the page opens from a link, and so where back leads.
 */
enum class ItemKind(val word: String, val tab: Tab) {
    Chat("chat", Tab.Chat),
    Task("task", Tab.Work),
    Project("project", Tab.Work),
    Report("report", Tab.Work),
    Person("person", Tab.Office),
    Room("room", Tab.Office),
    Agent("agent", Tab.Agents)
}

private val Uuid = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")

/** The page a link leads to. What it names may be from a newer app, or not a link of ours at all. */
fun pageOfLink(kind: String?, id: String?): NavKey {
    val item = ItemKind.entries.find { it.word == kind }
    val known = id?.lowercase()?.takeIf(Uuid::matches)
    return if (item == null || known == null) UnknownLinkPage else ItemPage(item, known)
}
