package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceProblem
import space.thefive.workplace.core.design.WorkplaceSkeleton
import space.thefive.workplace.core.design.WorkplaceTile

/** What a page has to show. A page takes this and never fetches or invents anything itself. */
@Immutable
sealed interface PageState<out T> {
    data object Loading : PageState<Nothing>

    /** Shown in place of the page until trying again works. */
    data class Problem(
        val title: String,
        val onRetry: () -> Unit,
        val text: String? = null,
        val retrying: Boolean = false
    ) : PageState<Nothing>

    /** The person may not see it. */
    data object NotAllowed : PageState<Nothing>

    /** It was deleted, or never was there. */
    data object Gone : PageState<Nothing>

    data class Ready<T>(val value: T, val refreshing: Boolean = false) : PageState<T>
}

/** What is there, or in its place why it is not. [gone] says it when it was deleted. */
@Composable
fun <T> PageContent(
    state: PageState<T>,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    gone: String = stringResource(R.string.shell_gone),
    notAllowed: @Composable (Modifier) -> Unit = { NoAccess(it) },
    content: @Composable (T) -> Unit
) {
    val whole = modifier.fillMaxSize().padding(padding)
    when (state) {
        PageState.Loading -> WorkplaceSkeleton(rows = LOADING_ROWS, modifier = whole)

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
            retrying = state.retrying
        )

        is PageState.Ready -> content(state.value)
    }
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
