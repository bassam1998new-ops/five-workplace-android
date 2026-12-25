package space.thefive.workplace.feature.work

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.shell.InnerPage

@Composable
fun ProjectPage(onBack: () -> Unit, modifier: Modifier = Modifier) {
    InnerPage(title = stringResource(R.string.work_project), onBack = onBack, modifier = modifier)
}
