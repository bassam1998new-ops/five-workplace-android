package space.thefive.workplace.core.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

/** Which tab is open, and the pages the person went through in each tab. */
@Stable
class Navigator internal constructor(
    openTab: MutableState<Tab>,
    internal val histories: Map<Tab, NavBackStack<NavKey>>
) {
    var tab: Tab by openTab
        private set

    private val history: NavBackStack<NavKey>
        get() = histories.getValue(tab)

    val page: NavKey
        get() = history.last()

    internal val atHome: Boolean
        get() = history.size == 1

    /** Pressing the open tab goes to its first page; any other tab opens where it was left. */
    fun openTab(pressed: Tab) {
        if (pressed == tab) goHome() else tab = pressed
    }

    /** Opens a page on top of the one that is open. */
    fun open(page: NavKey) {
        if (page != this.page) history.add(page)
    }

    /** Opens what an internal link names, in its own tab and right above that tab's first page. */
    fun openLink(kind: String?, id: String?) = openLinkTarget(pageOfLink(kind, id))

    /** Opens what a web link names, or [UnknownLinkPage] above Now when the link is unknown or broken. */
    fun openUrl(url: String?) = openLinkTarget(pageOfUrl(url))

    /** Goes straight to Now's first page, leaving nothing stacked above it. */
    fun goToHome() {
        tab = Tab.Now
        goHome()
    }

    fun back() {
        if (atHome) tab = Tab.Now else history.removeAt(history.lastIndex)
    }

    private fun openLinkTarget(target: NavKey) {
        when (target) {
            is HomePage -> {
                tab = target.tab
                goHome()
            }

            is ItemPage -> {
                tab = target.kind.tab
                goHome()
                open(target)
            }

            else -> {
                tab = Tab.Now
                goHome()
                open(target)
            }
        }
    }

    private fun goHome() {
        while (!atHome) history.removeAt(history.lastIndex)
    }
}

/** Kept while the phone has put the app away, so it opens again where the person left it. */
@Composable
fun rememberNavigator(): Navigator {
    val openTab = rememberSaveable { mutableStateOf(Tab.Now) }
    val histories = Tab.entries.associateWith { rememberNavBackStack(HomePage(it)) }
    return remember { Navigator(openTab, histories) }
}
