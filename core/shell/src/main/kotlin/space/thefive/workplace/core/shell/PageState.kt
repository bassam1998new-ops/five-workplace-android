package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalTime
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WindowAction
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceProblem
import space.thefive.workplace.core.design.WorkplaceSkeleton
import space.thefive.workplace.core.design.WorkplaceStrip
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.timeText

/** What a page has to show. A page takes this and never fetches or invents anything itself. */
@Immutable
sealed interface PageState<out T> {
    data object Loading : PageState<Nothing>

    /** It still loads, but for longer than people expect. */
    data class Slow(val onRetry: () -> Unit) : PageState<Nothing>

    /** There is no connection, and nothing of the page is kept on the phone. */
    data class Offline(val onRetry: () -> Unit, val retrying: Boolean = false) : PageState<Nothing>

    /** Shown in place of the page until trying again works. [onHelp] is for when that did not work either. */
    data class Problem(
        val title: String,
        val onRetry: () -> Unit,
        val text: String? = null,
        val retrying: Boolean = false,
        val onHelp: (() -> Unit)? = null
    ) : PageState<Nothing>

    /** The person may not see it. */
    data object NotAllowed : PageState<Nothing>

    /** It was deleted, or never was there. */
    data object Gone : PageState<Nothing>

    /** @param savedAt when this copy was kept on the phone, while there is no connection to get a newer one. */
    data class Ready<T>(val value: T, val refreshing: Boolean = false, val savedAt: LocalTime? = null) : PageState<T>
}

/**
 * What is there, or in its place why it is not.
 *
 * @param gone says it when it was deleted.
 * @param loading grey shapes in the places of what will be there.
 * @param content takes the padding that keeps it clear of everything around it.
 */
@Composable
fun <T> PageContent(
    state: PageState<T>,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    gone: String = stringResource(R.string.shell_gone),
    notAllowed: @Composable (Modifier) -> Unit = { NoAccess(it) },
    loading: @Composable (Modifier) -> Unit = { WorkplaceSkeleton(rows = LOADING_ROWS, modifier = it) },
    content: @Composable (T, PaddingValues) -> Unit
) {
    val back = LocalGoBack.current
    val whole = modifier.fillMaxSize().padding(padding)
    when (state) {
        PageState.Loading -> loading(whole)

        is PageState.Slow -> Column(whole) {
            PageStrip(
                text = stringResource(R.string.shell_slow),
                colour = SoftColour.Butter,
                action = WindowAction(stringResource(R.string.shell_try_again), onClick = state.onRetry)
            )
            loading(Modifier)
        }

        is PageState.Offline -> WorkplaceProblem(
            title = stringResource(R.string.shell_you_are_offline),
            onRetry = state.onRetry,
            modifier = whole,
            text = stringResource(R.string.shell_not_saved),
            retrying = state.retrying,
            picture = DesignR.drawable.design_thing_mug,
            onBack = back
        )

        PageState.NotAllowed -> notAllowed(whole)

        PageState.Gone -> WorkplaceEmpty(
            title = gone,
            modifier = whole,
            picture = { PagePicture(DesignR.drawable.design_ic_search) }
        )

        is PageState.Problem -> WorkplaceProblem(
            title = state.title,
            onRetry = state.onRetry,
            modifier = whole,
            text = state.text,
            retrying = state.retrying,
            onHelp = state.onHelp,
            onBack = back
        )

        is PageState.Ready -> if (state.savedAt == null) {
            content(state.value, padding)
        } else {
            SavedCopy(state.savedAt, padding, modifier) { content(state.value, it) }
        }
    }
}

/** The line that says how old the page is stays under the bar while the page scrolls. */
@Composable
private fun SavedCopy(
    savedAt: LocalTime,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    Column(modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
        PageStrip(
            text = stringResource(R.string.shell_saved_at, timeText(savedAt)),
            colour = SoftColour.Cloud,
            icon = DesignR.drawable.design_ic_cloud_off
        )
        content(PaddingValues(bottom = padding.calculateBottomPadding()))
    }
}

@Composable
private fun PageStrip(
    text: String,
    colour: SoftColour,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    action: WindowAction? = null
) {
    WorkplaceStrip(
        text = text,
        colour = colour,
        modifier = modifier.padding(start = Spacing.page, end = Spacing.page, bottom = Spacing.pill),
        icon = icon,
        action = action
    )
}

@Composable
private fun NoAccess(modifier: Modifier = Modifier) {
    WorkplaceEmpty(
        title = stringResource(R.string.shell_no_access),
        modifier = modifier,
        picture = { PagePicture(DesignR.drawable.design_ic_lock) }
    )
}

/** The calm picture of a page that has nothing else to show. */
@Composable
fun PagePicture(@DrawableRes icon: Int, modifier: Modifier = Modifier, colour: SoftColour = SoftColour.Cloud) {
    WorkplaceTile(icon, colour, modifier, FaceShape.Cookie9, Sizes.faceLarge)
}

private const val LOADING_ROWS = 6
