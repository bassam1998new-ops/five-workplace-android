package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp

/**
 * Something could not be loaded or done. While [retrying], the button shows that it is working.
 *
 * @param onHelp offers help, for when trying again did not work either.
 * @param onBack offers the way back, on a page that has one.
 */
@Composable
fun WorkplaceProblem(
    title: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    retrying: Boolean = false,
    @DrawableRes picture: Int? = null,
    onHelp: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null
) {
    val usual = if (onHelp == null) R.drawable.design_thing_cone else R.drawable.design_thing_headset
    WorkplacePictureMessage(picture ?: usual, title, modifier, text) {
        Column(
            modifier = Modifier.padding(
                top = Spacing.large
            ).widthIn(min = Sizes.problemButton).width(IntrinsicSize.Max),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            WorkplaceButton(
                text = stringResource(R.string.design_problem_retry),
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                working = if (retrying) stringResource(R.string.design_problem_retrying) else null
            )
            if (onHelp != null) {
                WorkplaceButton(
                    text = stringResource(R.string.design_problem_help),
                    onClick = onHelp,
                    modifier = Modifier.fillMaxWidth(),
                    kind = WorkplaceButtonKind.Quiet
                )
            }
            if (onBack != null) {
                WorkplaceButton(
                    text = stringResource(R.string.design_problem_back),
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    kind = WorkplaceButtonKind.Text
                )
            }
        }
    }
}

/**
 * A picture with a few words, near the top of a page that has nothing else to show.
 *
 * @param scrolls when the words need more room than that. False inside something that already scrolls.
 */
@Composable
fun WorkplacePictureMessage(
    @DrawableRes picture: Int,
    title: String,
    modifier: Modifier = Modifier,
    text: String? = null,
    pictureSize: Dp = Sizes.thing,
    top: Dp = Spacing.section * 2,
    scrolls: Boolean = true,
    action: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .semantics { liveRegion = LiveRegionMode.Polite }
            .fillMaxWidth()
            .then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(start = Spacing.section, end = Spacing.section, top = top, bottom = Spacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Image(
            painter = painterResource(picture),
            contentDescription = null,
            modifier = Modifier.padding(bottom = Spacing.small).size(pictureSize)
        )
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall.copy(lineBreak = LineBreak.Heading)
        )
        if (text != null) {
            Text(
                text = text,
                color = WorkplaceTheme.colours.textQuiet,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        action()
    }
}
