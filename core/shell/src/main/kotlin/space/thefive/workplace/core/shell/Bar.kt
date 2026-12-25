package space.thefive.workplace.core.shell

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.shortenedText

/** The top of a page. It grows with large text instead of cutting it. */
@Composable
internal fun Bar(
    title: @Composable () -> Unit,
    tools: @Composable () -> Unit,
    offline: Boolean,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(TopAppBarDefaults.windowInsets)
            .heightIn(min = Sizes.topBar)
            .padding(horizontal = if (onBack == null) Spacing.medium else Spacing.small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            WorkplaceIconButton(
                icon = DesignR.drawable.design_ic_arrow_back,
                name = stringResource(R.string.shell_back),
                onClick = onBack
            )
        }
        Box(Modifier.weight(1f)) { title() }
        if (offline) OfflineSign()
        tools()
    }
}

/** The title of an inner page. While its large title is on the page it stays out of sight and is not read twice. */
@Composable
internal fun BarTitle(text: String, shown: Boolean, large: Boolean, modifier: Modifier = Modifier) {
    val seen by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "title"
    )
    Text(
        text = text,
        modifier = modifier
            .alpha(seen)
            .then(if (large) Modifier.clearAndSetSemantics {} else Modifier.semantics { heading() }.shortenedText()),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.titleLargeEmphasized
    )
}

/** Many of a page's changes wait until the phone is online again. Shows nothing while it is. */
@Composable
fun OfflineSign(modifier: Modifier = Modifier) {
    if (!LocalOffline.current) return
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Corners.medium),
        color = WorkplaceTheme.colours.cloud,
        contentColor = WorkplaceTheme.colours.onSoft
    ) { OfflineWords(Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.tiny)) }
}

/** The same sign over the whole width, under the tabs of a page. */
@Composable
internal fun OfflineLine(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = WorkplaceTheme.colours.cloud,
        contentColor = WorkplaceTheme.colours.onSoft
    ) { OfflineWords(Modifier.padding(horizontal = Spacing.page, vertical = Spacing.small)) }
}

@Composable
private fun OfflineWords(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(DesignR.drawable.design_ic_cloud_off),
            contentDescription = null,
            modifier = Modifier.size(Sizes.iconTiny)
        )
        Text(stringResource(R.string.shell_offline), style = MaterialTheme.typography.labelMedium)
    }
}
