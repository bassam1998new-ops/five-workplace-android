package space.thefive.workplace.feature.now

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile

/** Large centred words under a calm picture. */
@Composable
internal fun Greeting(
    title: String,
    text: String,
    @DrawableRes icon: Int,
    colour: SoftColour,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.page, vertical = Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WorkplaceTile(icon, colour, shape = FaceShape.Sunny, size = Sizes.picture)
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displayLargeEmphasized
        )
        Text(
            text = text,
            color = WorkplaceTheme.colours.textQuiet,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
