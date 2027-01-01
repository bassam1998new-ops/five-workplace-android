package space.thefive.workplace.feature.now.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.feature.now.HoursPage
import space.thefive.workplace.feature.now.NowPage

@Preview(name = "Usual", heightDp = 1200)
@Composable
private fun UsualPreview() = PagePreview { NowPage(PageState.Ready(nowSample()), meSample(), onAction = {}) }

@Preview(name = "Busy", heightDp = 1600)
@Composable
private fun BusyPreview() = PagePreview { NowPage(PageState.Ready(busyNowSample()), meSample(), onAction = {}) }

@Preview(name = "All clear")
@Composable
private fun ClearPreview() = PagePreview { NowPage(PageState.Ready(clearNowSample()), meSample(), onAction = {}) }

@Preview(name = "First day")
@Composable
private fun FirstDayPreview() = PagePreview { NowPage(PageState.Ready(firstDaySample()), meSample(), onAction = {}) }

@Preview(name = "Last week's hours")
@Composable
private fun HoursPreview() = PagePreview {
    HoursPage(PageState.Ready(hoursPageSample()), onBack = {}, onSend = {})
}

@Composable
private fun PagePreview(content: @Composable () -> Unit) = WorkplaceTheme(content = content)
