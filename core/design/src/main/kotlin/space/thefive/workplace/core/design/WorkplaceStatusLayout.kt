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
import androidx.compose.ui.text.style.TextAlign

/** Full-page centred status screen with Dina art, optional wordmark, actions, and optional quiet caption. */
@Composable
fun WorkplaceStatusLayout(
    @DrawableRes illustration: Int,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    showLogo: Boolean = false,
    largeHeading: Boolean = false,
    caption: String? = null,
    actions: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.page, vertical = Spacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.large, Alignment.CenterVertically)
    ) {
        if (showLogo) {
            WorkplaceWordmark(Modifier.padding(bottom = Spacing.small))
        }
        Image(
            painter = painterResource(illustration),
            contentDescription = null,
            modifier = Modifier.height(Sizes.illustration),
            contentScale = ContentScale.Fit
        )
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = if (largeHeading) {
                MaterialTheme.typography.displayMediumEmphasized
            } else {
                MaterialTheme.typography.headlineMediumEmphasized
            }
        )
        Text(
            text = text,
            color = WorkplaceTheme.colours.textQuiet,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
        actions()
        if (caption != null) {
            Text(
                text = caption,
                color = WorkplaceTheme.colours.textQuiet,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
