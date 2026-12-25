package space.thefive.workplace.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.shell.InnerPage

@Composable
fun OneChatPage(onBack: () -> Unit, modifier: Modifier = Modifier) {
    InnerPage(title = stringResource(R.string.chat_chat), onBack = onBack, modifier = modifier)
}
