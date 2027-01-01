package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign

/**
 * A message that fills the screen: Dina, a title, a line of text and what the person can do.
 *
 * @param inPage for a message inside the signed-in app: it starts under the top bar, larger and without the wordmark.
 */
@Composable
fun WorkplaceStatusLayout(
    @DrawableRes illustration: Int,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    inPage: Boolean = false,
    caption: String? = null,
    actions: @Composable () -> Unit
) {
    val typography = MaterialTheme.typography
    val gap = if (inPage) Spacing.page else Spacing.large
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (inPage) Spacing.page else Spacing.message)
            .padding(top = if (inPage) Spacing.page * 2 else Spacing.none, bottom = Sizes.statusEnd),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(gap, if (inPage) Alignment.Top else Alignment.CenterVertically)
    ) {
        if (!inPage) WorkplaceWordmark(Modifier.padding(bottom = Spacing.small))
        Image(
            painter = painterResource(illustration),
            contentDescription = null,
            modifier = Modifier.height(if (inPage) Sizes.illustrationLarge else Sizes.illustration),
            contentScale = ContentScale.Fit
        )
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = (if (inPage) typography.displayLargeEmphasized else typography.headlineMediumEmphasized)
                .copy(lineBreak = LineBreak.Heading)
        )
        Text(
            text = text,
            color = WorkplaceTheme.colours.textQuiet,
            textAlign = TextAlign.Center,
            style = LeadStyle
        )
        actions()
        if (caption != null) {
            Text(
                text = caption,
                color = WorkplaceTheme.colours.textQuiet,
                textAlign = TextAlign.Center,
                style = typography.bodySmall
            )
        }
    }
}
