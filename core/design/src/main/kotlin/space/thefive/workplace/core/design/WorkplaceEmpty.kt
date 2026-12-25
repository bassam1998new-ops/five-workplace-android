package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign

/**
 * A page or list with nothing in it yet. Give it the space to centre in.
 *
 * @param scrolls when the text needs more room than that. False inside something that already scrolls.
 */
@Composable
fun WorkplaceEmpty(
    title: String,
    modifier: Modifier = Modifier,
    text: String? = null,
    scrolls: Boolean = true,
    picture: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {
    CentredMessage(modifier, scrolls) {
        if (picture != null) {
            Box(Modifier.size(Sizes.picture), contentAlignment = Alignment.Center) { picture() }
        }
        MessageText(title, text)
        if (action != null) {
            Box(Modifier.padding(top = Spacing.medium)) { action() }
        }
    }
}

@Composable
internal fun CentredMessage(modifier: Modifier, scrolls: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = Spacing.section, vertical = Spacing.section),
        verticalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
internal fun MessageText(title: String, text: String?) {
    Text(
        text = title,
        modifier = Modifier.semantics { heading() },
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineMediumEmphasized
    )
    if (text != null) {
        Text(
            text = text,
            color = WorkplaceTheme.colours.textQuiet,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
