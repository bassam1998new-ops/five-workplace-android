package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Two actions that sit side by side when their words fit, and stack with the main action first at large text sizes.
 *
 * @param equalWidth fills the width equally as in sheets and dialogs; false keeps each button sized to its words.
 */
@Composable
fun WorkplaceButtonRow(
    secondaryText: String,
    onSecondary: () -> Unit,
    primaryText: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    equalWidth: Boolean = true,
    primaryWorking: String? = null
) {
    val size = if (equalWidth) WorkplaceButtonSize.OnSheet else WorkplaceButtonSize.OnPage
    val secondary: @Composable (Modifier) -> Unit = {
        WorkplaceButton(
            text = secondaryText,
            onClick = onSecondary,
            modifier = it,
            kind = WorkplaceButtonKind.Quiet,
            size = size
        )
    }
    val primary: @Composable (Modifier) -> Unit = {
        WorkplaceButton(text = primaryText, onClick = onPrimary, modifier = it, size = size, working = primaryWorking)
    }
    if (equalWidth) {
        EqualButtons(listOf(secondaryText, primaryWorking ?: primaryText), secondary, primary, modifier)
    } else {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            secondary(Modifier)
            primary(Modifier)
        }
    }
}

@Composable
private fun EqualButtons(
    words: List<String>,
    secondary: @Composable (Modifier) -> Unit,
    primary: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    val size = WorkplaceButtonSize.OnSheet
    val widest = widestWordWidth(words, size.textStyle)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (widest + size.side * 2 <= (maxWidth - Spacing.small) / 2) {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                secondary(Modifier.weight(1f).fillMaxHeight())
                primary(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                primary(Modifier.fillMaxWidth())
                secondary(Modifier.fillMaxWidth())
            }
        }
    }
}
