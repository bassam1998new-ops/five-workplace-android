package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.SettingEnd
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.TagTone
import space.thefive.workplace.core.design.WorkplaceLogoTile
import space.thefive.workplace.core.design.WorkplaceRoundedTile
import space.thefive.workplace.core.design.WorkplaceSettingHeading
import space.thefive.workplace.core.design.WorkplaceSettingRow

internal val settingSample = PartSample("setting") {
    val title = stringResource(R.string.design_sample_setting_title)
    val line = stringResource(R.string.design_sample_setting_line)
    val logo = R.drawable.design_logo_google
    Column {
        WorkplaceSettingHeading(stringResource(R.string.design_sample_setting_heading), first = true)
        WorkplaceSettingRow(title, line, leading = { WorkplaceLogoTile(logo) })
        WorkplaceSettingRow(
            title = title,
            secondLine = line,
            leading = { WorkplaceRoundedTile(R.drawable.design_ic_groups, SoftColour.Lilac) },
            end = SettingEnd.Tag(stringResource(R.string.design_sample_setting_good), TagTone.Good),
            line = true,
            onClick = {}
        )
        WorkplaceSettingRow(
            title = title,
            secondLine = line,
            leading = { WorkplaceLogoTile(logo) },
            end = SettingEnd.Button(stringResource(R.string.design_sample_setting_button), onClick = {}),
            line = true
        )
    }
}
