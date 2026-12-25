package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceProblem
import space.thefive.workplace.core.design.WorkplaceTheme

internal val LocalOffline = compositionLocalOf { false }

/** The one thing a tab is mostly opened for. */
@Immutable
data class MainAction(val text: String, @param:DrawableRes val icon: Int, val onClick: () -> Unit)

/** Shown in place of the page until trying again works. */
@Immutable
data class PageProblem(
    val title: String,
    val onRetry: () -> Unit,
    val text: String? = null,
    val retrying: Boolean = false
)

/**
 * The first page of a tab. Its title and its main action shrink as the page scrolls.
 *
 * @param menu sits at the main action, for one that offers a choice.
 * @param content takes the padding that keeps it clear of the title and the main action.
 */
@Composable
fun TabPage(
    tab: Tab,
    action: MainAction,
    modifier: Modifier = Modifier,
    problem: PageProblem? = null,
    menu: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit = {}
) {
    PageFrame(
        title = stringResource(tab.label),
        problem = problem,
        modifier = modifier,
        action = { shrunk ->
            Box {
                ActionButton(action, shrunk)
                menu()
            }
        },
        content = content
    )
}

/** A page inside a tab, with a way back. */
@Composable
fun InnerPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    problem: PageProblem? = null,
    content: @Composable (PaddingValues) -> Unit = {}
) {
    PageFrame(title = title, problem = problem, modifier = modifier, onBack = onBack, content = content)
}

@Composable
private fun PageFrame(
    title: String,
    problem: PageProblem?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    action: @Composable (shrunk: Boolean) -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val colours = WorkplaceTheme.colours
    val scrolling = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val shrunk by remember(scrolling) { derivedStateOf { scrolling.state.collapsedFraction > HALF } }
    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrolling.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(title, Modifier.semantics { heading() }) },
                navigationIcon = {
                    if (onBack != null) {
                        WorkplaceIconButton(
                            icon = DesignR.drawable.design_ic_arrow_back,
                            name = stringResource(R.string.shell_back),
                            onClick = onBack
                        )
                    }
                },
                actions = { if (LocalOffline.current) OfflineSign(Modifier.padding(end = Spacing.medium)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colours.page,
                    scrolledContainerColor = colours.bar
                ),
                scrollBehavior = scrolling
            )
        },
        floatingActionButton = { action(shrunk) },
        containerColor = colours.page,
        contentColor = colours.text
    ) { padding ->
        if (problem == null) {
            content(padding)
        } else {
            WorkplaceProblem(
                title = problem.title,
                onRetry = problem.onRetry,
                modifier = Modifier.fillMaxSize().padding(padding),
                text = problem.text,
                retrying = problem.retrying
            )
        }
    }
}

@Composable
private fun ActionButton(action: MainAction, shrunk: Boolean) {
    ExtendedFloatingActionButton(
        text = { Text(action.text, style = MaterialTheme.typography.titleMedium) },
        icon = {
            // Material keeps the text beside it from TalkBack, so the icon says it.
            Icon(
                painterResource(action.icon),
                contentDescription = action.text,
                modifier = Modifier.size(Sizes.icon)
            )
        },
        onClick = action.onClick,
        expanded = !shrunk,
        shape = RoundedCornerShape(Corners.menu),
        containerColor = WorkplaceTheme.colours.action,
        contentColor = WorkplaceTheme.colours.onAction
    )
}

@Composable
private fun OfflineSign(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(Corners.small),
        color = WorkplaceTheme.colours.cloud,
        contentColor = WorkplaceTheme.colours.onSoft
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.small, vertical = Spacing.tiny),
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(DesignR.drawable.design_ic_cloud_off),
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconTiny)
            )
            Text(stringResource(R.string.shell_offline), style = MaterialTheme.typography.labelMedium)
        }
    }
}

private const val HALF = 0.5f
