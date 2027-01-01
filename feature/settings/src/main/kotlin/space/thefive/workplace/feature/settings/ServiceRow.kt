package space.thefive.workplace.feature.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SettingEnd
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.TagTone
import space.thefive.workplace.core.design.WorkplaceButtonKind
import space.thefive.workplace.core.design.WorkplaceLogoTile
import space.thefive.workplace.core.design.WorkplaceRoundedTile
import space.thefive.workplace.core.design.WorkplaceSettingRow

/** One service with its logo and name. [onOpen] is null when pressing the row leads nowhere. */
@Composable
internal fun ServiceRow(
    service: Service,
    secondLine: String,
    end: SettingEnd?,
    line: Boolean = false,
    onOpen: ((ConnectsAction) -> Unit)? = null
) {
    WorkplaceSettingRow(
        title = stringResource(service.title()),
        secondLine = secondLine,
        leading = { ServiceTile(service) },
        end = end,
        line = line,
        onClick = onOpen?.let { { it(ConnectsAction.Open(service)) } }
    )
}

@StringRes
private fun Service.title(): Int = when (this) {
    Service.Hr -> R.string.settings_hr
    Service.Google -> R.string.settings_google
    Service.Outlook -> R.string.settings_outlook
    Service.Claude -> R.string.settings_claude
    Service.OpenAi -> R.string.settings_openai
}

@Composable
private fun ServiceTile(service: Service) {
    when (service) {
        Service.Hr -> WorkplaceRoundedTile(DesignR.drawable.design_ic_groups, SoftColour.Lilac)
        Service.Google -> WorkplaceLogoTile(DesignR.drawable.design_logo_google)
        Service.Outlook -> WorkplaceLogoTile(DesignR.drawable.design_logo_outlook)
        Service.Claude -> WorkplaceLogoTile(DesignR.drawable.design_logo_claude)
        Service.OpenAi -> WorkplaceLogoTile(DesignR.drawable.design_logo_openai)
    }
}

@Composable
internal fun connectedTag(@StringRes text: Int = R.string.settings_connected): SettingEnd =
    SettingEnd.Tag(stringResource(text), TagTone.Good)

@Composable
internal fun connectButton(
    service: Service,
    onAction: (ConnectsAction) -> Unit,
    @StringRes text: Int = R.string.settings_connect,
    kind: WorkplaceButtonKind = WorkplaceButtonKind.Quiet
): SettingEnd = SettingEnd.Button(stringResource(text), kind) { onAction(ConnectsAction.Connect(service)) }
