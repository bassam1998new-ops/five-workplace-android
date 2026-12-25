package space.thefive.workplace.feature.office

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetHeight
import space.thefive.workplace.core.shell.MainAction
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.shell.TabPage

@Composable
fun OfficePage(modifier: Modifier = Modifier) {
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    TabPage(
        tab = Tab.Office,
        action = MainAction(
            text = stringResource(R.string.office_book_room),
            icon = DesignR.drawable.design_ic_calendar_add_on,
            onClick = { sheetOpen = true }
        ),
        modifier = modifier
    )
    WorkplaceSheet(
        open = sheetOpen,
        onClose = { sheetOpen = false },
        height = WorkplaceSheetHeight.Tall,
        title = stringResource(R.string.office_book_room)
    ) {}
}
