package space.thefive.workplace.feature.work.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.feature.work.EventPage
import space.thefive.workplace.feature.work.ProjectPage
import space.thefive.workplace.feature.work.TaskPage
import space.thefive.workplace.feature.work.WorkPage
import space.thefive.workplace.feature.work.WorkSection

@Preview(name = "Tasks", heightDp = 1000)
@Composable
private fun TasksPreview() = PagePreview { WorkPage(PageState.Ready(workSample()), onAction = {}) }

@Preview(name = "Projects")
@Composable
private fun ProjectsPreview() = PagePreview {
    WorkPage(PageState.Ready(workSample()), onAction = {}, section = WorkSection.Projects)
}

@Preview(name = "Calendar")
@Composable
private fun CalendarPreview() = PagePreview {
    WorkPage(PageState.Ready(workSample()), onAction = {}, section = WorkSection.Calendar)
}

@Preview(name = "First day")
@Composable
private fun FirstDayPreview() = PagePreview { WorkPage(PageState.Ready(emptyWorkSample()), onAction = {}) }

@Preview(name = "One task", heightDp = 1000)
@Composable
private fun TaskPreview() = PagePreview { TaskPage(PageState.Ready(taskSample()), onBack = {}, onAction = {}) }

@Preview(name = "One project", heightDp = 1400)
@Composable
private fun ProjectPreview() = PagePreview {
    ProjectPage(PageState.Ready(projectSample()), onBack = {}, onAction = {})
}

@Preview(name = "One event")
@Composable
private fun EventPreview() = PagePreview { EventPage(PageState.Ready(eventSample()), onBack = {}, onAction = {}) }

@Composable
private fun PagePreview(content: @Composable () -> Unit) = WorkplaceTheme(content = content)
