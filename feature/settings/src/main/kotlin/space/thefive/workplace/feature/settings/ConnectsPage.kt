package space.thefive.workplace.feature.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SettingEnd
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.TagTone
import space.thefive.workplace.core.design.WorkplaceButtonKind
import space.thefive.workplace.core.design.WorkplaceNoticeCard
import space.thefive.workplace.core.design.WorkplaceSettingHeading
import space.thefive.workplace.core.design.durationText
import space.thefive.workplace.core.shell.InnerPage
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PageState

enum class Service { Hr, Google, Outlook, Claude, OpenAi }

/**
 * What the company and the person have connected.
 *
 * @param mayAddHr the person may add the HR app for the company.
 * @param agent the agent that Claude works as, or null when Claude is not connected.
 * @param key null for someone who does not look after the AI keys of the company.
 */
@Immutable
data class ConnectsValues(
    val hr: Boolean,
    val mayAddHr: Boolean,
    val google: CalendarLink,
    val outlook: CalendarLink,
    val agent: String?,
    val key: KeyLink?
)

sealed interface CalendarLink {
    data object None : CalendarLink

    /** The other side ended the sign-in, so nothing arrives until the person connects again. */
    data object Stopped : CalendarLink

    data class Working(val minutesAgo: Int) : CalendarLink
}

/** @param ending the last characters of the key, or null when there is no key yet. */
@Immutable
data class KeyLink(val ending: String?)

/** What the person did on the page. The page itself changes nothing. */
sealed interface ConnectsAction {
    data class Connect(val service: Service) : ConnectsAction

    /** See or change something that is connected already. */
    data class Open(val service: Service) : ConnectsAction
}

/** Everything that is connected to Workplace, or can be. */
@Composable
fun ConnectsPage(
    state: PageState<ConnectsValues>,
    onBack: () -> Unit,
    onAction: (ConnectsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    InnerPage(
        title = stringResource(R.string.settings_connects),
        onBack = onBack,
        modifier = modifier,
        largeTitle = false
    ) { padding ->
        PageContent(state, padding) { values, inner -> PageList(inner) { connects(values, onAction) } }
    }
}

private fun LazyListScope.connects(values: ConnectsValues, onAction: (ConnectsAction) -> Unit) {
    val signedOut = values.google == CalendarLink.Stopped
    if (signedOut) {
        item { GoogleSignedOut(onConnect = { onAction(ConnectsAction.Connect(Service.Google)) }) }
    }
    item { WorkplaceSettingHeading(stringResource(R.string.settings_connects_company), first = !signedOut) }
    item { HrRow(values.hr, values.mayAddHr, onAction) }

    item { WorkplaceSettingHeading(stringResource(R.string.settings_connects_calendar)) }
    item { CalendarRow(Service.Google, values.google, onAction) }
    item { CalendarRow(Service.Outlook, values.outlook, onAction, line = true) }

    item { WorkplaceSettingHeading(stringResource(R.string.settings_connects_agents)) }
    item { ClaudeRow(values.agent, onAction) }

    if (values.key != null) {
        item { WorkplaceSettingHeading(stringResource(R.string.settings_connects_ai)) }
        item { KeyRow(values.key, onAction) }
    }
}

@Composable
private fun GoogleSignedOut(onConnect: () -> Unit) {
    WorkplaceNoticeCard(
        text = stringResource(R.string.settings_google_signed_out),
        icon = DesignR.drawable.design_ic_priority_high,
        modifier = Modifier.padding(horizontal = Spacing.page),
        actionText = stringResource(R.string.settings_connect_again),
        onAction = onConnect
    )
}

@Composable
private fun HrRow(connected: Boolean, mayAdd: Boolean, onAction: (ConnectsAction) -> Unit) {
    ServiceRow(
        service = Service.Hr,
        secondLine = stringResource(if (connected) R.string.settings_hr_connected else R.string.settings_hr_offer),
        end = when {
            connected -> connectedTag()
            mayAdd -> connectButton(Service.Hr, onAction, R.string.settings_add, WorkplaceButtonKind.Main)
            else -> null
        }
    )
}

@Composable
private fun CalendarRow(
    service: Service,
    link: CalendarLink,
    onAction: (ConnectsAction) -> Unit,
    line: Boolean = false
) {
    val kind = if (service == Service.Google) WorkplaceButtonKind.Main else WorkplaceButtonKind.Quiet
    val stopped = stringResource(R.string.settings_stopped)
    ServiceRow(
        service = service,
        secondLine = when (link) {
            CalendarLink.None -> stringResource(R.string.settings_not_connected)
            CalendarLink.Stopped -> stopped
            is CalendarLink.Working -> stringResource(R.string.settings_updated, durationText(link.minutesAgo))
        },
        end = when (link) {
            CalendarLink.None -> connectButton(service, onAction, kind = kind)
            CalendarLink.Stopped -> SettingEnd.Tag(stopped, TagTone.Problem)
            is CalendarLink.Working -> connectedTag()
        },
        line = line,
        onOpen = if (link is CalendarLink.Working) onAction else null
    )
}

@Composable
private fun ClaudeRow(agent: String?, onAction: (ConnectsAction) -> Unit) {
    if (agent == null) {
        ServiceRow(
            service = Service.Claude,
            secondLine = stringResource(R.string.settings_not_connected),
            end = connectButton(Service.Claude, onAction)
        )
    } else {
        ServiceRow(
            service = Service.Claude,
            secondLine = stringResource(R.string.settings_works_as, agent),
            end = connectedTag(R.string.settings_claude_connected),
            onOpen = onAction
        )
    }
}

@Composable
private fun KeyRow(key: KeyLink, onAction: (ConnectsAction) -> Unit) {
    if (key.ending == null) {
        ServiceRow(
            service = Service.OpenAi,
            secondLine = stringResource(R.string.settings_no_key),
            end = connectButton(Service.OpenAi, onAction, R.string.settings_add_key)
        )
    } else {
        ServiceRow(
            service = Service.OpenAi,
            secondLine = stringResource(R.string.settings_key_ending, key.ending),
            end = connectedTag(),
            onOpen = onAction
        )
    }
}
