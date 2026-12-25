package space.thefive.workplace.feature.agents

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.shell.InnerPage

@Composable
fun AgentPage(onBack: () -> Unit, modifier: Modifier = Modifier) {
    InnerPage(title = stringResource(R.string.agents_agent), onBack = onBack, modifier = modifier)
}
