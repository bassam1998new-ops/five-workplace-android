package space.thefive.workplace.core.shell

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceEmpty

/**
 * Stands where a page will be until the app can load what that page shows. It offers nothing to press but the way
 * back.
 */
@Composable
fun ComingSoonPage(title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    val words = @Composable { padding: PaddingValues ->
        WorkplaceEmpty(
            title = stringResource(R.string.shell_coming_soon),
            modifier = Modifier.fillMaxSize().padding(padding),
            picture = { PagePicture(DesignR.drawable.design_ic_hourglass_top, colour = SoftColour.Lilac) }
        )
    }
    if (onBack == null) {
        TabPage(title, modifier, content = words)
    } else {
        InnerPage(title, onBack, modifier, content = words)
    }
}
