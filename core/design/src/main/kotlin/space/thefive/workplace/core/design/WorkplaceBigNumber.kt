package space.thefive.workplace.core.design

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The one number a page is about. */
@Composable
fun WorkplaceBigNumber(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, maxLines = 1, softWrap = false, style = BigNumberStyle)
}
