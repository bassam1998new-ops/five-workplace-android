package space.thefive.workplace.feature.work

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.WorkplaceMenu
import space.thefive.workplace.core.design.WorkplaceMenuItem
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetHeight
import space.thefive.workplace.core.shell.MainAction
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.shell.TabPage

private enum class NewThing(
    @param:StringRes val label: Int,
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int
) {
    Task(R.string.work_task, R.string.work_new_task, DesignR.drawable.design_ic_add_task),
    Project(R.string.work_project, R.string.work_new_project, DesignR.drawable.design_ic_folder),
    Event(R.string.work_event, R.string.work_new_event, DesignR.drawable.design_ic_event),
    Timer(R.string.work_timer, R.string.work_start_timer, DesignR.drawable.design_ic_timer_filled)
}

@Composable
fun WorkPage(modifier: Modifier = Modifier) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    var making by rememberSaveable { mutableStateOf(NewThing.Task) }
    val items = NewThing.entries.map { thing ->
        WorkplaceMenuItem(
            text = stringResource(thing.label),
            icon = thing.icon,
            onClick = {
                making = thing
                sheetOpen = true
            }
        )
    }
    TabPage(
        tab = Tab.Work,
        action = MainAction(
            text = stringResource(R.string.work_new),
            icon = DesignR.drawable.design_ic_add,
            onClick = { menuOpen = true }
        ),
        modifier = modifier,
        menu = { WorkplaceMenu(open = menuOpen, onClose = { menuOpen = false }, groups = listOf(items)) }
    )
    WorkplaceSheet(
        open = sheetOpen,
        onClose = { sheetOpen = false },
        height = WorkplaceSheetHeight.Tall,
        title = stringResource(making.title)
    ) {}
}
