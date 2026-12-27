package space.thefive.workplace.core.shell

import androidx.navigation3.runtime.NavKey
import java.net.URI
import java.util.Locale
import kotlinx.serialization.Serializable

/** The first page of a tab. */
@Serializable
data class HomePage(val tab: Tab) : NavKey

/** The page of one thing, wherever it was opened from. */
@Serializable
data class ItemPage(val kind: ItemKind, val id: String) : NavKey

/** Search opened from a page that has no result to show. */
@Serializable
data object SearchPage : NavKey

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

const val WORKPLACE_LINK_HOST = "workplace.thefive.space"

private const val MAX_URL_LENGTH = 2_048
private const val MAX_PART_LENGTH = 64
private const val HTTPS_PORT = 443
private val Uuid = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")

private val TabSegments = mapOf(
    "now" to Tab.Now,
    "home" to Tab.Now,
    "office" to Tab.Office,
    "chat" to Tab.Chat,
    "chats" to Tab.Chat,
    "work" to Tab.Work,
    "tasks" to Tab.Work,
    "projects" to Tab.Work,
    "reports" to Tab.Work,
    "agents" to Tab.Agents
)

private val ItemSegments = mapOf(
    "chat" to ItemKind.Chat,
    "chats" to ItemKind.Chat,
    "task" to ItemKind.Task,
    "tasks" to ItemKind.Task,
    "project" to ItemKind.Project,
    "projects" to ItemKind.Project,
    "report" to ItemKind.Report,
    "reports" to ItemKind.Report,
    "person" to ItemKind.Person,
    "people" to ItemKind.Person,
    "room" to ItemKind.Room,
    "rooms" to ItemKind.Room,
    "agent" to ItemKind.Agent,
    "agents" to ItemKind.Agent
)

/** The page a link leads to. What it names may be from a newer app, or not a link of ours at all. */
fun pageOfLink(kind: String?, id: String?): NavKey {
    if (kind == null || id == null || kind.length > MAX_PART_LENGTH || id.length > MAX_PART_LENGTH) {
        return UnknownLinkPage
    }
    val item = ItemKind.entries.find { it.word == kind }
    val known = id.lowercase(Locale.ROOT).takeIf(Uuid::matches)
    return if (item == null || known == null) UnknownLinkPage else ItemPage(item, known)
}

/**
 * The page a web link on [WORKPLACE_LINK_HOST] leads to. Any other host, scheme, malformed URI or unknown path
 * returns [UnknownLinkPage] and never throws.
 */
fun pageOfUrl(rawUrl: String?): NavKey {
    val uri = parseSafeWorkplaceUri(rawUrl) ?: return UnknownLinkPage
    val rawPath = uri.rawPath.orEmpty()
    if (!isCleanPath(rawPath)) return UnknownLinkPage
    val rawSegments = rawPath.trim('/').split('/').filter(String::isNotEmpty)
    if (rawSegments.any { it == "." || it == ".." }) return UnknownLinkPage
    val segments = if (rawSegments.firstOrNull() == "wp") rawSegments.drop(1) else rawSegments
    return when (segments.size) {
        0 -> HomePage(Tab.Now)
        1 -> TabSegments[segments[0]]?.let(::HomePage) ?: UnknownLinkPage
        2 -> ItemSegments[segments[0]]?.let { pageOfLink(it.word, segments[1]) } ?: UnknownLinkPage
        else -> UnknownLinkPage
    }
}

private fun parseSafeWorkplaceUri(rawUrl: String?): URI? {
    if (rawUrl.isNullOrEmpty() || rawUrl.length > MAX_URL_LENGTH) return null
    if (rawUrl.any { it < ' ' || it == '\u007f' || it.isWhitespace() || it == '\\' }) return null
    val uri = runCatching { URI(rawUrl) }.getOrNull() ?: return null
    val schemeOk = uri.scheme?.equals("https", ignoreCase = true) == true
    val hostOk = uri.host?.lowercase(Locale.ROOT) == WORKPLACE_LINK_HOST
    val portOk = uri.port == -1 || uri.port == HTTPS_PORT
    val authorityOk = uri.rawUserInfo == null && uri.rawAuthority?.contains('@') == false
    return if (schemeOk && hostOk && portOk && authorityOk) uri else null
}

private fun isCleanPath(rawPath: String): Boolean {
    if ("//" in rawPath) return false
    val lower = rawPath.lowercase(Locale.ROOT)
    return "%2f" !in lower && "%5c" !in lower && "%00" !in lower
}
