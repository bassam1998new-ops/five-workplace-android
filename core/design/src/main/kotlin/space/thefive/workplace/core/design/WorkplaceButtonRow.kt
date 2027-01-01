package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Two actions that sit side by side when their words fit, and stack with the main action first at large text sizes.
 *
 * @param equalWidth fills the width equally as in sheets and dialogs; false keeps each button sized to its words.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkplaceButtonRow(
    secondaryText: String,
    onSecondary: () -> Unit,
    primaryText: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    equalWidth: Boolean = true,
    secondaryKind: WorkplaceButtonKind = WorkplaceButtonKind.Quiet,
    primaryKind: WorkplaceButtonKind = WorkplaceButtonKind.Main,
    size: WorkplaceButtonSize = WorkplaceButtonSize.Normal,
    primaryLoading: Boolean = false
) {
    if (!equalWidth) {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            WorkplaceButton(text = secondaryText, onClick = onSecondary, kind = secondaryKind, size = size)
            WorkplaceButton(
                text = primaryText,
                onClick = onPrimary,
                kind = primaryKind,
                size = size,
                loading = primaryLoading
            )
        }
        return
    }
    val word = widestWordWidth(listOf(secondaryText, primaryText), MaterialTheme.typography.labelLarge)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val half = (maxWidth - Spacing.small) / 2
        if (word + size.side * 2 <= half) {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                WorkplaceButton(
                    text = secondaryText,
                    onClick = onSecondary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    kind = secondaryKind,
                    size = size
                )
                WorkplaceButton(
                    text = primaryText,
                    onClick = onPrimary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    kind = primaryKind,
                    size = size,
                    loading = primaryLoading
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                WorkplaceButton(
                    text = primaryText,
                    onClick = onPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    kind = primaryKind,
                    size = size,
                    loading = primaryLoading
                )
                WorkplaceButton(
                    text = secondaryText,
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth(),
                    kind = secondaryKind,
                    size = size
                )
            }
        }
    }
}
