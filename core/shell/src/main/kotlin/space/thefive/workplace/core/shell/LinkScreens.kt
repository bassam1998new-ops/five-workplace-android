package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceAppTile
import space.thefive.workplace.core.design.WorkplaceButtonRow
import space.thefive.workplace.core.design.WorkplaceChoiceDialog
import space.thefive.workplace.core.design.WorkplaceNoticeCard
import space.thefive.workplace.core.design.WorkplaceOptionList
import space.thefive.workplace.core.design.WorkplaceOptionRow
import space.thefive.workplace.core.design.WorkplaceRoundedTile
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSwitch
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTopBanner
import space.thefive.workplace.core.design.rowPlace

/** One app offered in the "Open with" sheet (11.3:pick). */
@Immutable
data class OpenWithOption(
    val name: String,
    val isWorkplace: Boolean = false,
    @param:DrawableRes val icon: Int = DesignR.drawable.design_ic_language
)

/** Lets the person choose whether to open Workplace links in Workplace or a browser (11.3:pick). */
@Composable
fun OpenWithSheet(
    open: Boolean,
    options: List<OpenWithOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onJustOnce: () -> Unit,
    onAlways: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    WorkplaceSheet(
        open = open,
        onClose = onClose,
        modifier = modifier,
        title = stringResource(R.string.shell_links_open_with)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.page),
            verticalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            WorkplaceOptionList {
                options.forEachIndexed { index, option ->
                    WorkplaceOptionRow(
                        title = option.name,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) },
                        leading = {
                            if (option.isWorkplace) {
                                WorkplaceAppTile()
                            } else {
                                WorkplaceRoundedTile(option.icon, SoftColour.Sky)
                            }
                        },
                        place = rowPlace(index, options.size),
                        onSheet = true
                    )
                }
            }
            WorkplaceButtonRow(
                secondaryText = stringResource(R.string.shell_links_just_once),
                onSecondary = onJustOnce,
                primaryText = stringResource(R.string.shell_links_always),
                onPrimary = onAlways
            )
        }
    }
}

/** Top banner confirming that Workplace links now open in the app (11.3:on). */
@Composable
fun LinksOpenHereBanner(modifier: Modifier = Modifier) {
    WorkplaceTopBanner(
        text = stringResource(R.string.shell_links_open_here_now),
        icon = DesignR.drawable.design_ic_check,
        modifier = modifier,
        colour = SoftColour.Mint
    )
}

/**
 * The "This phone" link setting page (11.3:set and 11.3:off). Takes plain values and reports taps;
 * it does not touch Android settings directly.
 */
@Composable
fun ThisPhoneLinksPage(
    openLinksInApp: Boolean,
    onOpenLinksInAppChange: (Boolean) -> Unit,
    onTurnOn: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    host: String = WORKPLACE_LINK_HOST
) {
    val label = stringResource(R.string.shell_links_open_in_app)
    val displayHost = "\u2066${host.replace(".", ".\u200B")}\u2069"
    val largeText = LocalDensity.current.fontScale >= LARGE_TEXT
    InnerPage(title = stringResource(R.string.shell_this_phone), onBack = onBack, modifier = modifier) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = Spacing.small),
            verticalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            if (!openLinksInApp) {
                WorkplaceNoticeCard(
                    text = stringResource(R.string.shell_links_open_in_browser),
                    icon = DesignR.drawable.design_ic_link,
                    modifier = Modifier.padding(horizontal = Spacing.large),
                    colour = SoftColour.Butter,
                    actionText = stringResource(R.string.shell_links_turn_on),
                    onAction = onTurnOn
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.large, vertical = Spacing.small),
                verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.row),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkplaceRoundedTile(DesignR.drawable.design_ic_link, SoftColour.Sky)
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                        Text(text = label, style = MaterialTheme.typography.titleMedium)
                        if (!largeText) {
                            Text(
                                text = displayHost,
                                color = WorkplaceTheme.colours.textQuiet,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    WorkplaceSwitch(
                        checked = openLinksInApp,
                        onCheckedChange = onOpenLinksInAppChange,
                        name = label
                    )
                }
                if (largeText) {
                    Text(
                        text = displayHost,
                        color = WorkplaceTheme.colours.textQuiet,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/** Modal asking whether to switch to another company named by an incoming link (11.3:other). */
@Composable
fun OtherCompanyLinkDialog(
    companyName: String,
    onStayHere: () -> Unit,
    onSwitchCompany: () -> Unit,
    modifier: Modifier = Modifier
) {
    WorkplaceChoiceDialog(
        title = stringResource(R.string.shell_links_other_company, companyName),
        secondaryText = stringResource(R.string.shell_links_stay_here),
        onSecondary = onStayHere,
        primaryText = stringResource(R.string.shell_links_switch_company),
        onPrimary = onSwitchCompany,
        onDismiss = onStayHere,
        modifier = modifier
    )
}
