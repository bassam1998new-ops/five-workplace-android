package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceWordmark
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content

internal val LocalOffline = compositionLocalOf { false }

/** The way back of an inner page, for what stands in its place when it did not load. */
internal val LocalGoBack = staticCompositionLocalOf<(() -> Unit)?> { null }

/**
 * The one thing a page is mostly opened for.
 *
 * @param colour makes it a soft square with only its icon, instead of the black button with words.
 */
@Immutable
data class MainAction(
    val text: String,
    @param:DrawableRes val icon: Int,
    val colour: SoftColour? = null,
    val onClick: () -> Unit
)

/**
 * The first page of a tab.
 *
 * @param tools the buttons at the end of the bar.
 * @param below stays under the bar while the page scrolls, such as tabs.
 * @param largeTitle the page starts with its own [PageTitle]; the bar shows the title once that has scrolled away.
 * @param wordmark the sign of the app stands in place of the title.
 * @param selection takes the place of the bar while things on the page are selected.
 * @param menu sits at the main action, for one that offers a choice. [dimmed] pushes the page back behind it.
 * @param content takes the padding that keeps it clear of the bar and the main action.
 */
@Composable
fun TabPage(
    title: String,
    modifier: Modifier = Modifier,
    action: MainAction? = null,
    dimmed: Boolean = false,
    tools: @Composable () -> Unit = {},
    below: (@Composable () -> Unit)? = null,
    largeTitle: Boolean = false,
    wordmark: Boolean = false,
    selection: (@Composable () -> Unit)? = null,
    menu: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val scroll = remember { PageScroll() }
    PageFrame(
        scroll = scroll,
        modifier = modifier,
        bar = {
            Column {
                if (selection == null) {
                    Bar(
                        title = {
                            if (wordmark) {
                                WorkplaceWordmark(Modifier.padding(start = Spacing.small).semantics { heading() })
                            } else if (largeTitle) {
                                BarTitle(
                                    text = title,
                                    shown = scroll.titleInBar,
                                    large = scroll.list != null,
                                    modifier = Modifier.padding(start = Spacing.small)
                                )
                            } else {
                                Text(
                                    text = title,
                                    modifier = Modifier.padding(start = Spacing.small).semantics { heading() },
                                    style = MaterialTheme.typography.headlineLarge
                                )
                            }
                        },
                        tools = tools,
                        offline = below == null
                    )
                } else {
                    selection()
                }
                if (below != null) {
                    below()
                    if (LocalOffline.current) OfflineLine()
                }
            }
        },
        action = action,
        menu = menu,
        dimmed = dimmed,
        content = content
    )
}

/**
 * A page inside a tab, with a way back.
 *
 * @param largeTitle the page starts with its own [PageTitle]; the bar shows the title once that has scrolled away.
 * @param header takes the place of the title in the bar, such as who a chat is with.
 * @param tone colours the bar like the top of the page below it.
 * @param bottom stays at the lower edge, such as the main buttons of a task.
 */
@Composable
fun InnerPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    largeTitle: Boolean = true,
    header: (@Composable () -> Unit)? = null,
    tone: SoftColour? = null,
    action: MainAction? = null,
    tools: @Composable () -> Unit = {},
    bottom: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val scroll = remember { PageScroll() }
    // Beside large words of a header the sign would leave them no room.
    val signBelow = header != null && LocalDensity.current.fontScale >= LARGE_TEXT
    PageFrame(
        scroll = scroll,
        modifier = modifier,
        tone = tone,
        bar = {
            Column {
                Bar(
                    title = header ?: {
                        BarTitle(
                            text = title,
                            shown = !largeTitle || scroll.titleInBar,
                            large = largeTitle && scroll.list != null,
                            modifier = Modifier.padding(start = Spacing.pill)
                        )
                    },
                    onBack = onBack,
                    tools = tools,
                    offline = !signBelow
                )
                if (signBelow && LocalOffline.current) OfflineLine()
            }
        },
        action = action,
        bottom = bottom
    ) { padding -> CompositionLocalProvider(LocalGoBack provides onBack) { content(padding) } }
}

@Composable
private fun PageFrame(
    scroll: PageScroll,
    modifier: Modifier = Modifier,
    tone: SoftColour? = null,
    action: MainAction? = null,
    dimmed: Boolean = false,
    bar: @Composable () -> Unit = {},
    bottom: @Composable () -> Unit = {},
    menu: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val colours = WorkplaceTheme.colours
    val barColour by animateColorAsState(
        targetValue = if (scroll.moved) colours.bar else tone?.background ?: colours.page,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "bar"
    )
    CompositionLocalProvider(LocalPageScroll provides scroll) {
        Box(modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    Surface(
                        color = barColour,
                        contentColor = if (scroll.moved) colours.text else tone?.content ?: colours.text
                    ) { bar() }
                },
                bottomBar = bottom,
                floatingActionButton = {
                    if (action != null) {
                        Box {
                            // Out of sight behind its choices, but still in its place, which they open from.
                            Box(if (dimmed) Modifier.alpha(0f).clearAndSetSemantics {} else Modifier) {
                                ActionButton(action, shrunk = scroll.moved)
                            }
                            menu()
                        }
                    }
                },
                containerColor = colours.page,
                contentColor = colours.text
            ) { padding ->
                content(if (action == null) padding else padding.withRoomForAction())
            }
            if (dimmed) Box(Modifier.fillMaxSize().background(colours.scrim))
        }
    }
}

/** The last row can be scrolled clear of the main action. */
@Composable
private fun PaddingValues.withRoomForAction(): PaddingValues {
    val side = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(side),
        top = calculateTopPadding(),
        end = calculateEndPadding(side),
        bottom = calculateBottomPadding() + Sizes.pageEnd
    )
}

@Composable
private fun ActionButton(action: MainAction, shrunk: Boolean) {
    val icon = @Composable {
        // Material keeps the text beside it from TalkBack, so the icon says it.
        Icon(painterResource(action.icon), contentDescription = action.text, modifier = Modifier.size(Sizes.icon))
    }
    if (action.colour != null) {
        FloatingActionButton(
            onClick = action.onClick,
            modifier = Modifier.size(Sizes.buttonLarge),
            shape = RoundedCornerShape(Corners.menu),
            containerColor = action.colour.background,
            contentColor = action.colour.content
        ) { icon() }
    } else {
        ExtendedFloatingActionButton(
            text = { Text(action.text, style = MaterialTheme.typography.titleSmall) },
            icon = icon,
            onClick = action.onClick,
            expanded = !shrunk,
            shape = RoundedCornerShape(Corners.menu),
            containerColor = WorkplaceTheme.colours.action,
            contentColor = WorkplaceTheme.colours.onAction
        )
    }
}
