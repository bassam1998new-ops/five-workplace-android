package space.thefive.workplace.core.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme

/** Tells the frame how far the list of its page is scrolled. */
@Stable
internal class PageScroll {
    var list by mutableStateOf<LazyListState?>(null)
    var fromEnd by mutableStateOf(false)

    /** Its own large title has gone under the bar, so the bar shows it. A page without a list has no large title. */
    val titleInBar by derivedStateOf { list?.let { it.firstVisibleItemIndex > 0 } ?: true }
    val moved by derivedStateOf { list?.let { if (fromEnd) it.canScrollForward else it.canScrollBackward } == true }
}

internal val LocalPageScroll = staticCompositionLocalOf<PageScroll?> { null }

/** What pulling the list down does. */
@Immutable
data class PageRefresh(val refreshing: Boolean, val onRefresh: () -> Unit)

/**
 * The scrolled content of a page. The bar and the main action of the page follow it.
 *
 * @param padding as the page gave it, so that nothing ends up under the bar or the main action.
 * @param fromEnd the first item stands at the lower edge and the next ones above it, as in a chat.
 */
@Composable
fun PageList(
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    list: LazyListState = rememberLazyListState(),
    spacing: Dp = Spacing.none,
    refresh: PageRefresh? = null,
    fromEnd: Boolean = false,
    content: LazyListScope.() -> Unit
) {
    val scroll = LocalPageScroll.current
    DisposableEffect(scroll, list) {
        scroll?.list = list
        scroll?.fromEnd = fromEnd
        onDispose { if (scroll?.list === list) scroll.list = null }
    }
    val items = @Composable {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            state = list,
            contentPadding = padding,
            reverseLayout = fromEnd,
            verticalArrangement = Arrangement.spacedBy(spacing, if (fromEnd) Alignment.Bottom else Alignment.Top),
            content = content
        )
    }
    if (refresh == null) {
        items()
    } else {
        val pull = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = refresh.refreshing,
            onRefresh = refresh.onRefresh,
            state = pull,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pull,
                    isRefreshing = refresh.refreshing,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = padding.calculateTopPadding()),
                    containerColor = WorkplaceTheme.colours.raised,
                    color = WorkplaceTheme.colours.text
                )
            }
        ) { items() }
    }
}

/** The large title of an inner page. It is the first thing in the page's list. */
@Composable
fun PageTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .padding(horizontal = Spacing.page, vertical = Spacing.small)
            .semantics { heading() },
        style = MaterialTheme.typography.displayMediumEmphasized
    )
}
