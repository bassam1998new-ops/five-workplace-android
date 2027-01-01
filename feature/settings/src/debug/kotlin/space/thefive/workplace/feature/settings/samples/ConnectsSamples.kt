package space.thefive.workplace.feature.settings.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.feature.settings.CalendarLink
import space.thefive.workplace.feature.settings.ConnectsValues
import space.thefive.workplace.feature.settings.KeyLink
import space.thefive.workplace.feature.settings.R

@Composable
fun connectedSample(): ConnectsValues = ConnectsValues(
    hr = true,
    mayAddHr = true,
    google = CalendarLink.Working(minutesAgo = 2),
    outlook = CalendarLink.None,
    agent = stringResource(R.string.settings_sample_agent),
    key = KeyLink("7KQ4")
)

val nothingConnectedSample: ConnectsValues = ConnectsValues(
    hr = false,
    mayAddHr = true,
    google = CalendarLink.None,
    outlook = CalendarLink.None,
    agent = null,
    key = KeyLink(ending = null)
)
