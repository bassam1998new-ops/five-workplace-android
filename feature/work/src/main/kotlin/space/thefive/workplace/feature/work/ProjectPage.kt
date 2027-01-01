package space.thefive.workplace.feature.work

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceFacePick
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.MainAction
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.PageState

/**
 * One project.
 *
 * @param plan how it can catch up; null when it is on time or nobody has a plan.
 * @param choices for a new task in it.
 */
@Immutable
data class ProjectValues(
    val project: WorkProject,
    val choices: NewTaskChoices,
    val milestones: List<Milestone> = emptyList(),
    val tasks: List<WorkTask> = emptyList(),
    val team: List<WorkPerson> = emptyList(),
    val chat: ProjectChat? = null,
    val plan: GetBackPlan? = null
)

@Immutable
data class Milestone(val id: String, val name: String, val day: LocalDate, val done: Boolean = false)

@Immutable
data class ProjectChat(val id: String, val name: String)

/** Who can let the person into a private project. */
@Immutable
data class AccessAsk(val name: String, val asked: Boolean = false)

/** What the person did on the page of a project. The page itself changes nothing. */
sealed interface ProjectAction {
    data object Share : ProjectAction

    data object AskForAccess : ProjectAction

    data class AddNewTask(val task: NewTask) : ProjectAction

    data class OpenPerson(val id: String) : ProjectAction

    data class OpenChat(val id: String) : ProjectAction

    data class DoPlan(val steps: Set<String>) : ProjectAction
}

internal enum class ProjectOverlay { NewTask, GetBack }

/** @param access whom to ask when the person may not see the project. */
@Composable
fun ProjectPage(
    state: PageState<ProjectValues>,
    onBack: () -> Unit,
    onAction: (ProjectAction) -> Unit,
    modifier: Modifier = Modifier,
    access: AccessAsk? = null
) {
    var overlay by rememberSaveable { mutableStateOf<ProjectOverlay?>(null) }
    val values = (state as? PageState.Ready)?.value
    InnerPage(
        title = values?.project?.mark?.name ?: stringResource(R.string.work_project),
        onBack = onBack,
        modifier = modifier,
        tone = values?.project?.mark?.colour,
        action = if (values == null) {
            null
        } else {
            MainAction(
                text = stringResource(R.string.work_task),
                icon = DesignR.drawable.design_ic_add,
                onClick = { overlay = ProjectOverlay.NewTask }
            )
        },
        tools = {
            if (values != null) {
                WorkplaceIconButton(
                    icon = DesignR.drawable.design_ic_share,
                    name = stringResource(R.string.work_share),
                    onClick = { onAction(ProjectAction.Share) }
                )
            }
        }
    ) { padding ->
        PageContent(
            state = state,
            padding = padding,
            gone = stringResource(R.string.work_project_gone),
            notAllowed = { PrivateProject(access, { onAction(ProjectAction.AskForAccess) }, it) }
        ) { project, inner ->
            PageList(inner) {
                item(key = "hero") { ProjectHero(project, onGetBack = { overlay = ProjectOverlay.GetBack }) }
                projectContent(project, onAction)
            }
        }
    }
    if (values != null) {
        NewTaskSheet(
            open = overlay == ProjectOverlay.NewTask,
            choices = values.choices,
            onClose = { overlay = null },
            onAdd = { onAction(ProjectAction.AddNewTask(it)) },
            project = values.project.mark.id
        )
        if (values.plan != null) {
            GetBackSheet(
                open = overlay == ProjectOverlay.GetBack,
                project = values.project,
                plan = values.plan,
                onClose = { overlay = null },
                onDo = { onAction(ProjectAction.DoPlan(it)) }
            )
        }
    }
}

private fun LazyListScope.projectContent(values: ProjectValues, onAction: (ProjectAction) -> Unit) {
    if (values.milestones.isNotEmpty()) {
        item(key = "milestones") { WorkplaceSectionTitle(stringResource(R.string.work_milestones)) }
        item(key = "line") { Milestones(values.milestones, Modifier.padding(horizontal = Spacing.page)) }
    }
    val open = values.tasks.filterNot { it.done }
    item(key = "tasks") { WorkplaceSectionTitle(stringResource(R.string.work_tasks), count = numberText(open.size)) }
    if (open.isEmpty()) {
        item(key = "no tasks") {
            Text(
                text = stringResource(R.string.work_no_open_tasks),
                modifier = Modifier.padding(horizontal = Spacing.page, vertical = Spacing.small),
                color = WorkplaceTheme.colours.textQuiet,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    items(open, key = { "task ${it.id}" }) { task ->
        TaskRow(task, values.choices.calendar.today, onAction, Modifier.animateItem())
    }
    if (values.team.isNotEmpty()) {
        item(key = "team") { WorkplaceSectionTitle(stringResource(R.string.work_team)) }
        item(key = "people") { Team(values.team, onOpen = { onAction(ProjectAction.OpenPerson(it)) }) }
    }
    if (values.chat != null) {
        item(key = "chat") {
            WorkplaceListItem(
                title = values.chat.name,
                onClick = { onAction(ProjectAction.OpenChat(values.chat.id)) },
                modifier = Modifier.padding(top = Spacing.small),
                secondLine = stringResource(R.string.work_project_chat),
                leading = {
                    WorkplaceTile(DesignR.drawable.design_ic_tag, SoftColour.Lilac, shape = FaceShape.Circle)
                },
                trailing = { RowIcon(DesignR.drawable.design_ic_chevron_right) }
            )
        }
    }
}

@Composable
private fun Team(team: List<WorkPerson>, onOpen: (String) -> Unit) {
    WorkplaceScrollRow {
        team.forEach { person ->
            WorkplaceFacePick(
                face = person.face,
                name = person.called,
                onClick = { onOpen(person.id) }.takeIf { !person.isMe },
                presence = person.presence
            )
        }
    }
}

@Composable
private fun PrivateProject(access: AccessAsk?, onAsk: () -> Unit, modifier: Modifier = Modifier) {
    WorkplaceEmpty(
        title = stringResource(R.string.work_project_private),
        modifier = modifier,
        picture = { PagePicture(DesignR.drawable.design_ic_lock) },
        action = access?.let {
            {
                WorkplaceButton(
                    text = stringResource(if (it.asked) R.string.work_asked else R.string.work_ask_access, it.name),
                    onClick = onAsk,
                    enabled = !it.asked
                )
            }
        }
    )
}
