package space.thefive.workplace

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.shell.HomePage
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.ItemPage
import space.thefive.workplace.core.shell.Navigator
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.shell.WorkplaceShell
import space.thefive.workplace.feature.agents.AgentPage
import space.thefive.workplace.feature.agents.AgentsPage
import space.thefive.workplace.feature.chat.ChatPage
import space.thefive.workplace.feature.chat.OneChatPage
import space.thefive.workplace.feature.now.NowPage
import space.thefive.workplace.feature.office.OfficePage
import space.thefive.workplace.feature.office.PersonPage
import space.thefive.workplace.feature.office.RoomPage
import space.thefive.workplace.feature.work.ProjectPage
import space.thefive.workplace.feature.work.ReportPage
import space.thefive.workplace.feature.work.TaskPage
import space.thefive.workplace.feature.work.WorkPage

@Composable
internal fun Workplace(navigator: Navigator, offline: Boolean, modifier: Modifier = Modifier) {
    WorkplaceShell(navigator, offline, modifier) { page -> Page(page, onBack = navigator::back) }
}

@Composable
private fun Page(page: NavKey, onBack: () -> Unit) {
    when (page) {
        is HomePage -> Home(page.tab)
        is ItemPage -> Item(page.kind, onBack)
        else -> UnknownLink(onBack)
    }
}

@Composable
private fun Home(tab: Tab) {
    when (tab) {
        Tab.Now -> NowPage()
        Tab.Office -> OfficePage()
        Tab.Chat -> ChatPage()
        Tab.Work -> WorkPage()
        Tab.Agents -> AgentsPage()
    }
}

@Composable
private fun Item(kind: ItemKind, onBack: () -> Unit) {
    when (kind) {
        ItemKind.Chat -> OneChatPage(onBack)
        ItemKind.Task -> TaskPage(onBack)
        ItemKind.Project -> ProjectPage(onBack)
        ItemKind.Report -> ReportPage(onBack)
        ItemKind.Person -> PersonPage(onBack)
        ItemKind.Room -> RoomPage(onBack)
        ItemKind.Agent -> AgentPage(onBack)
    }
}

@Composable
private fun UnknownLink(onBack: () -> Unit) {
    InnerPage(title = stringResource(R.string.link), onBack = onBack) { padding ->
        WorkplaceEmpty(
            title = stringResource(R.string.link_unknown),
            modifier = Modifier.fillMaxSize().padding(padding),
            text = stringResource(R.string.link_unknown_why)
        )
    }
}
