package space.thefive.workplace

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import space.thefive.workplace.core.shell.ComingSoonPage
import space.thefive.workplace.core.shell.HomePage
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.ItemPage
import space.thefive.workplace.core.shell.Navigator
import space.thefive.workplace.core.shell.PageNotFoundPage
import space.thefive.workplace.core.shell.SearchPage
import space.thefive.workplace.core.shell.WorkplaceShell

@Composable
internal fun Workplace(navigator: Navigator, offline: Boolean, modifier: Modifier = Modifier) {
    WorkplaceShell(navigator, offline, modifier) { page -> Page(page, navigator) }
}

/** The pages of the features need real data. Each one is opened here once the app can load what it shows. */
@Composable
private fun Page(page: NavKey, navigator: Navigator) {
    when (page) {
        is HomePage -> ComingSoonPage(stringResource(page.tab.label))

        is ItemPage -> ComingSoonPage(stringResource(page.kind.title), onBack = navigator::back)

        SearchPage -> ComingSoonPage(stringResource(R.string.item_search), onBack = navigator::back)

        else -> PageNotFoundPage(
            onSearch = { navigator.open(SearchPage) },
            onGoHome = navigator::goToHome,
            onBack = navigator::back
        )
    }
}

@get:StringRes
private val ItemKind.title: Int
    get() = when (this) {
        ItemKind.Chat -> R.string.item_chat
        ItemKind.Task -> R.string.item_task
        ItemKind.Project -> R.string.item_project
        ItemKind.Report -> R.string.item_report
        ItemKind.Person -> R.string.item_person
        ItemKind.Room -> R.string.item_room
        ItemKind.Agent -> R.string.item_agent
    }
