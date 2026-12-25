package space.thefive.workplace.feature.work

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.time.LocalDate
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceDialog
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceFacePick
import space.thefive.workplace.core.design.WorkplaceFirstField
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceMonth
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetButton
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.content
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.rememberMorphingShape
import space.thefive.workplace.core.shell.PagePicture

@Composable
internal fun NewProjectSheet(
    open: Boolean,
    people: List<WorkPerson>,
    onClose: () -> Unit,
    onCreate: (NewProject) -> Unit
) {
    WorkplaceSheet(open = open, onClose = onClose, title = stringResource(R.string.work_new_project)) {
        var name by rememberSaveable { mutableStateOf("") }
        var colour by rememberSaveable { mutableStateOf(SoftColour.Sky) }
        var chosen by rememberSaveable { mutableStateOf(emptyList<String>()) }
        WorkplaceFirstField(name, { name = it }, stringResource(R.string.work_name))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(horizontal = Spacing.page, vertical = Spacing.large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            ProjectColours.forEach { (choice, words) ->
                ColourPick(choice, stringResource(words), choice == colour, { colour = choice }, Modifier.weight(1f))
            }
        }
        if (people.isNotEmpty()) {
            WorkplaceScrollRow {
                people.forEach { person ->
                    WorkplaceFacePick(
                        face = person.face,
                        name = person.shortName,
                        onClick = { chosen = if (person.id in chosen) chosen - person.id else chosen + person.id },
                        selected = person.id in chosen
                    )
                }
            }
        }
        WorkplaceSheetButton(
            text = stringResource(R.string.work_create),
            enabled = name.isNotBlank(),
            onClick = {
                onCreate(NewProject(name.trim(), colour, chosen.toSet()))
                onClose()
            }
        )
    }
}

private val ProjectColours = listOf(
    SoftColour.Lilac to R.string.work_colour_lilac,
    SoftColour.Butter to R.string.work_colour_yellow,
    SoftColour.Mint to R.string.work_colour_green,
    SoftColour.Peach to R.string.work_colour_peach,
    SoftColour.Sky to R.string.work_colour_blue,
    SoftColour.Lime to R.string.work_colour_lime
)

/** The chosen colour also changes its shape and gets a check, so it does not rest on colour alone. */
@Composable
private fun ColourPick(
    colour: SoftColour,
    name: String,
    chosen: Boolean,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = rememberMorphingShape(if (chosen) MaterialShapes.Cookie9Sided else MaterialShapes.Circle)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(colour.background)
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onChoose)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) {
        if (chosen) {
            Icon(
                painterResource(DesignR.drawable.design_ic_check),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = colour.content
            )
        }
    }
}

@Composable
internal fun PickTimerSheet(open: Boolean, tasks: List<WorkTask>, onClose: () -> Unit, onPick: (String) -> Unit) {
    WorkplaceSheet(open = open, onClose = onClose, title = stringResource(R.string.work_start_a_timer)) {
        if (tasks.isEmpty()) {
            WorkplaceEmpty(
                title = stringResource(R.string.work_no_tasks),
                modifier = Modifier.fillMaxWidth(),
                scrolls = false,
                picture = { PagePicture(DesignR.drawable.design_ic_timer, colour = SoftColour.Peach) }
            )
        }
        tasks.forEach { task ->
            WorkplaceListItem(
                title = task.title,
                secondLine = task.project?.name,
                onClick = {
                    onPick(task.id)
                    onClose()
                },
                leading = {
                    WorkplaceTile(
                        icon = task.project?.icon ?: DesignR.drawable.design_ic_task_alt,
                        colour = task.project?.colour ?: SoftColour.Cloud,
                        shape = FaceShape.Square
                    )
                },
                trailing = {
                    Icon(
                        painterResource(DesignR.drawable.design_ic_play_arrow),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.icon)
                    )
                }
            )
        }
    }
}

@Composable
internal fun WhoSheet(
    open: Boolean,
    people: List<WorkPerson>,
    chosen: String,
    onClose: () -> Unit,
    onPick: (String) -> Unit
) {
    WorkplaceSheet(open = open, onClose = onClose, title = stringResource(R.string.work_who_does_it)) {
        people.forEach { person ->
            WorkplaceListItem(
                title = person.called,
                secondLine =
                    pluralStringResource(R.plurals.work_open_tasks, person.openTasks, numberText(person.openTasks)),
                onClick = {
                    if (person.id != chosen) onPick(person.id)
                    onClose()
                },
                leading = { WorkplaceFace(person.face, presence = person.presence) },
                trailing = if (person.id == chosen) {
                    {
                        Icon(
                            painterResource(DesignR.drawable.design_ic_check),
                            contentDescription = stringResource(R.string.work_does_it_now),
                            modifier = Modifier.size(Sizes.icon)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
internal fun DueDialog(calendar: WorkCalendar, due: LocalDate?, onClose: () -> Unit, onChoose: (LocalDate) -> Unit) {
    WorkplaceDialog(title = stringResource(R.string.work_due), onClose = onClose) {
        WorkplaceMonth(
            today = calendar.today,
            weekStart = calendar.weekStart,
            onChoose = {
                onChoose(it)
                onClose()
            },
            modifier = Modifier.padding(top = Spacing.small),
            chosen = due
        )
    }
}
