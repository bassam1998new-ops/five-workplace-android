package space.thefive.workplace.core.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

/** The brand wordmark, tinted to match day and night ink. */
@Composable
fun WorkplaceWordmark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.design_logo),
        contentDescription = stringResource(R.string.design_brand_name),
        modifier = modifier.height(Sizes.logo),
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(WorkplaceTheme.colours.text)
    )
}
