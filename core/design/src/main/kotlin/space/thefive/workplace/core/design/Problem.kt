package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/** Something could not be loaded or done. While [retrying], the button is off and shows that it is working. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = Spacing.medium).heightIn(min = Sizes.button),
            enabled = !retrying,
            // Still readable while off: its text says what is happening.
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = WorkplaceTheme.colours.field,
                disabledContentColor = WorkplaceTheme.colours.textQuiet
            )
        ) {
            if (retrying) {
                if (WorkplaceTheme.calmMotion) {
                    Icon(
                        painterResource(R.drawable.design_ic_refresh),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.iconSmall)
                    )
                } else {
                    LoadingIndicator(Modifier.size(Sizes.icon))
                }
                Spacer(Modifier.width(Spacing.small))
            }
            Text(
                text = stringResource(if (retrying) R.string.design_problem_trying else R.string.design_problem_retry),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
