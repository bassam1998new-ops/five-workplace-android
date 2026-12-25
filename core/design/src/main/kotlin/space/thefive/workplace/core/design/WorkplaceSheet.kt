package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics

enum class WorkplaceSheetHeight {
    /** As tall as what is in it. */
    Content,

    /** Tall: opens partly and can be pulled up to the whole screen. */
    Tall
}

/**
 * A sheet that comes up from the bottom. It is shown while [open] is true and animates away when it turns false.
 *
 * @param onClose the person closed it (swipe, back, outside, handle); called once, the caller then sets [open] false.
 */
@Composable
fun WorkplaceSheet(
    open: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    height: WorkplaceSheetHeight = WorkplaceSheetHeight.Content,
    title: String? = null,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var shown by remember { mutableStateOf(open) }
    if (open) shown = true
    if (!shown) return

    val state = rememberModalBottomSheetState(skipPartiallyExpanded = height == WorkplaceSheetHeight.Content)
    var told by remember { mutableStateOf(false) }
    LaunchedEffect(open) {
        if (!open) {
            state.hide()
            shown = false
        } else {
            told = false
            // Opened again while it was on its way out.
            if (state.currentValue != SheetValue.Hidden && state.targetValue == SheetValue.Hidden) state.show()
        }
    }
    val colours = WorkplaceTheme.colours
    ModalBottomSheet(
        onDismissRequest = {
            if (open && !told) {
                told = true
                onClose()
            }
        },
        modifier = modifier
            .statusBarsPadding()
            .then(if (title == null) Modifier else Modifier.semantics { paneTitle = title }),
        sheetState = state,
        shape = RoundedCornerShape(topStart = Corners.sheet, topEnd = Corners.sheet),
        containerColor = colours.sheet,
        contentColor = colours.text,
        scrimColor = colours.scrim,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                width = Sizes.handleWidth,
                height = Sizes.handleHeight,
                color = colours.textQuiet.copy(alpha = HANDLE_ALPHA)
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(if (height == WorkplaceSheetHeight.Tall) Modifier.fillMaxHeight() else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(bottom = Spacing.large)
        ) {
            if (title != null || subtitle != null) SheetHeader(title, subtitle, leading, trailing)
            CompositionLocalProvider(LocalBehindFace provides colours.sheet) { content() }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String?,
    subtitle: String?,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.page, end = Spacing.page, top = Spacing.tiny, bottom = Spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            if (title != null) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMediumEmphasized
                )
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = WorkplaceTheme.colours.textQuiet,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        trailing?.invoke()
    }
}

private const val HANDLE_ALPHA = 0.5f
