package space.thefive.workplace

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.shell.ComingSoonPage
import space.thefive.workplace.core.shell.HomePage
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.ItemPage
import space.thefive.workplace.core.shell.Navigator
import space.thefive.workplace.core.shell.PagePicture
import space.thefive.workplace.core.shell.WorkplaceShell

@Composable
internal fun Workplace(navigator: Navigator, offline: Boolean, modifier: Modifier = Modifier) {
    WorkplaceShell(navigator, offline, modifier) { page -> Page(page, onBack = navigator::back) }
}

/** The pages of the features need real data. Each one is opened here once the app can load what it shows. */
@Composable
private fun Page(page: NavKey, onBack: () -> Unit) {
    when (page) {
        is HomePage -> ComingSoonPage(stringResource(page.tab.label))
        is ItemPage -> ComingSoonPage(stringResource(page.kind.title), onBack = onBack)
        else -> UnknownLink(onBack)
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

@Composable
private fun UnknownLink(onBack: () -> Unit) {
    InnerPage(title = stringResource(R.string.link), onBack = onBack) { padding ->
        WorkplaceEmpty(
            title = stringResource(R.string.link_unknown),
            modifier = Modifier.fillMaxSize().padding(padding),
            text = stringResource(R.string.link_unknown_why),
            picture = { PagePicture(DesignR.drawable.design_ic_question_mark) }
        )
    }
}
