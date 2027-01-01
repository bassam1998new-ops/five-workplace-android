package space.thefive.workplace.core.shell

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceBadge
import space.thefive.workplace.core.design.WorkplaceSnackbarHost
import space.thefive.workplace.core.design.WorkplaceSnackbarState
import space.thefive.workplace.core.design.WorkplaceTheme

/**
 * The frame around every page: the tabs, the line of a running call or timer, and moving between pages.
 *
 * @param waiting how many things wait for the person in a tab, shown on it.
 * @param unsent what the person changed and the app could not send yet.
 * @param messages the short messages at the bottom of any page.
 * @param page draws a page. It is asked again whenever one opens.
 */
@Composable
fun WorkplaceShell(
    navigator: Navigator,
    offline: Boolean,
    modifier: Modifier = Modifier,
    call: RunningCall? = null,
    timer: RunningTimer? = null,
    waiting: Map<Tab, Int> = emptyMap(),
    unsent: Unsent? = null,
    messages: WorkplaceSnackbarState = remember { WorkplaceSnackbarState() },
    page: @Composable (NavKey) -> Unit
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { WorkplaceSnackbarHost(messages) },
        bottomBar = {
            AnimatedVisibility(
                visible = navigator.atHome,
                enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(),
                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut()
            ) {
                Column {
                    RunningLine(
                        call = call,
                        timer = timer,
                        modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small)
                    )
                    Tabs(open = navigator.tab, waiting = waiting, onOpen = navigator::openTab)
                }
            }
        },
        containerColor = WorkplaceTheme.colours.page,
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        CompositionLocalProvider(LocalOffline provides offline) {
            Pages(navigator, Modifier.padding(padding).consumeWindowInsets(padding), page)
            ConnectionNotice(offline, unsent)
        }
    }
}

@Composable
private fun Tabs(open: Tab, waiting: Map<Tab, Int>, onOpen: (Tab) -> Unit, modifier: Modifier = Modifier) {
    ShortNavigationBar(modifier = modifier, containerColor = WorkplaceTheme.colours.bar) {
        Tab.entries.forEach { tab ->
            val selected = tab == open
            ShortNavigationBarItem(
                selected = selected,
                onClick = { onOpen(tab) },
                icon = { TabIcon(tab, selected, waiting[tab] ?: 0) },
                label = { TabLabel(stringResource(tab.label), selected) }
            )
        }
    }
}

/** Large text shrinks here until the word fits its fifth of the bar, but never below its normal size. */
@Composable
private fun TabLabel(text: String, selected: Boolean) {
    val typography = MaterialTheme.typography
    val style = if (selected) typography.labelSmallEmphasized else typography.labelSmall
    val largest = style.fontSize
    val smallest = largest / LocalDensity.current.fontScale.coerceAtLeast(1f)
    Text(
        text = text,
        maxLines = 1,
        autoSize = if (smallest < largest) TextAutoSize.StepBased(smallest, largest) else null,
        style = style
    )
}

@Composable
private fun TabIcon(tab: Tab, selected: Boolean, waiting: Int) {
    // A large count moves aside, so that the icon stays in sight.
    val aside = if (LocalDensity.current.fontScale >= LARGE_TEXT) Spacing.medium else Spacing.none
    BadgedBox(badge = { if (waiting > 0) WorkplaceBadge(waiting, Modifier.offset(x = aside)) }) {
        Icon(painterResource(if (selected) tab.openIcon else tab.icon), contentDescription = null)
    }
}

/** Below the open tab lies Now, so that back always leads there before it leaves the app. */
@Composable
private fun Pages(navigator: Navigator, modifier: Modifier, page: @Composable (NavKey) -> Unit) {
    val entries = navigator.histories.mapValues { (_, history) ->
        rememberDecoratedNavEntries(
            backStack = history,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key -> NavEntry(key, contentKey = key.toString()) { page(it) } }
        )
    }
    val below = if (navigator.tab == Tab.Now) emptyList() else entries.getValue(Tab.Now)
    NavDisplay(
        entries = below + entries.getValue(navigator.tab),
        modifier = modifier,
        transitionSpec = { if (targetState.isHome()) crossFade() else slideTo(SlideDirection.Start) },
        popTransitionSpec = { if (initialState.isHome()) crossFade() else slideTo(SlideDirection.End) },
        predictivePopTransitionSpec = {
            fadeIn() togetherWith scaleOut(targetScale = PULLED_BACK) + fadeOut()
        },
        onBack = navigator::back
    )
}

private val HomeKeys = Tab.entries.map { HomePage(it).toString() }

private fun Scene<NavKey>.isHome(): Boolean = entries.last().contentKey in HomeKeys

private fun crossFade(): ContentTransform = fadeIn() togetherWith fadeOut()

private fun AnimatedContentTransitionScope<Scene<NavKey>>.slideTo(side: SlideDirection): ContentTransform =
    slideIntoContainer(side, initialOffset = { it / SLIDE_PART }) + fadeIn() togetherWith
        slideOutOfContainer(side, targetOffset = { it / SLIDE_PART }) + fadeOut()

private const val PULLED_BACK = 0.9f
private const val SLIDE_PART = 4
