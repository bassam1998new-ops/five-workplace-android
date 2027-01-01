package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/** Something could not be loaded or done. While [retrying], the button shows that it is working. */
@Composable
fun WorkplaceProblem(
    title: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    retrying: Boolean = false
) {
    CentredMessage(modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        MessageText(title, text)
        WorkplaceButton(
            text = stringResource(R.string.design_problem_retry),
            onClick = onRetry,
            modifier = Modifier.padding(top = Spacing.medium),
            working = if (retrying) stringResource(R.string.design_problem_retrying) else null
        )
    }
}
