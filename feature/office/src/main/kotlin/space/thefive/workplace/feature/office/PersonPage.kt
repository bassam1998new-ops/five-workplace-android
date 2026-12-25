package space.thefive.workplace.feature.office

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.shell.InnerPage

@Composable
fun PersonPage(onBack: () -> Unit, modifier: Modifier = Modifier) {
    InnerPage(title = stringResource(R.string.office_person), onBack = onBack, modifier = modifier)
}
