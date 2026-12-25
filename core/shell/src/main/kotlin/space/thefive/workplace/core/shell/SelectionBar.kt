package space.thefive.workplace.core.shell

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText

/** Takes the place of the bar while [count] things are selected. Going back ends the selection, not the page. */
@Composable
fun SelectionBar(count: Int, onClose: () -> Unit, modifier: Modifier = Modifier, tools: @Composable () -> Unit) {
    BackHandler(onBack = onClose)
    val spoken = pluralStringResource(R.plurals.shell_selected, count, numberText(count))
    Surface(modifier = modifier, color = WorkplaceTheme.colours.field, contentColor = WorkplaceTheme.colours.text) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                .heightIn(min = Sizes.topBar)
                .padding(horizontal = Spacing.small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkplaceIconButton(
                icon = DesignR.drawable.design_ic_close,
                name = stringResource(R.string.shell_end_selection),
                onClick = onClose
            )
            Text(
                text = numberText(count),
                modifier = Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription = spoken
                    liveRegion = LiveRegionMode.Polite
                },
                style = MaterialTheme.typography.titleLargeEmphasized
            )
            tools()
        }
    }
}
