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
private const val HTTPS_PORT = 443
private val Uuid = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")

/** The page a link leads to. What it names may be from a newer app, or not a link of ours at all. */
fun pageOfLink(kind: String?, id: String?): NavKey {
    val item = ItemKind.entries.find { it.word == kind }
    val known = id?.lowercase(Locale.ROOT)?.takeIf(Uuid::matches)
    return if (item == null || known == null) UnknownLinkPage else ItemPage(item, known)
}

/**
 * The item a web link such as `/task/<id>` on [WORKPLACE_LINK_HOST] leads to. Any other host, scheme, malformed URI
 * or path returns [UnknownLinkPage] and never throws.
 */
fun pageOfUrl(rawUrl: String?): NavKey {
    val path = parseSafeWorkplaceUri(rawUrl)?.rawPath.orEmpty()
    val parts = path.removePrefix("/").removeSuffix("/").split('/')
    return if (parts.size == 2) pageOfLink(parts[0], parts[1]) else UnknownLinkPage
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
