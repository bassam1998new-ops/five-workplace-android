package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

/** The field a sheet starts with: writing can begin at once. */
@Composable
fun WorkplaceFirstField(
    text: String,
    onTextChange: (String) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    tall: Boolean = false
) {
    val focus = remember { FocusRequester() }
    WorkplaceTextField(
        text = text,
        onTextChange = onTextChange,
        name = name,
        modifier = modifier.padding(horizontal = Spacing.page).focusRequester(focus),
        tall = tall
    )
    LaunchedEffect(focus) { focus.requestFocus() }
}

/** What a sheet is for, at its lower edge. */
@Composable
fun WorkplaceSheetButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    WorkplaceButton(
        text = text,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Spacing.page, end = Spacing.page, top = Spacing.large),
        size = WorkplaceButtonSize.Large,
        enabled = enabled
    )
}
