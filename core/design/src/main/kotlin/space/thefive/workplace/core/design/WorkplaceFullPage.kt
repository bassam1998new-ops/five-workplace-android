package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign

/** One thing stands in the way of the whole app: the sign of the app, Dina, why, and what the person can do. */
@Composable
fun WorkplaceFullPage(
    @DrawableRes picture: Int,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit
) {
    val colours = WorkplaceTheme.colours
    Surface(modifier = modifier.fillMaxSize(), color = colours.page, contentColor = colours.text) {
        Column(Modifier.safeDrawingPadding().padding(horizontal = Spacing.message)) {
            WorkplaceWordmark(Modifier.padding(top = Spacing.rowGap))
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.fieldVertical, Alignment.CenterVertically)
            ) {
                Image(
                    painter = painterResource(picture),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.illustrationSmall)
                )
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMediumEmphasized
                )
                Text(
                    text = text,
                    color = colours.textQuiet,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
                action()
            }
        }
    }
}
