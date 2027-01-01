package space.thefive.workplace.core.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import kotlin.math.roundToInt
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonKind
import space.thefive.workplace.core.design.WorkplaceButtonRow
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceFullPage
import space.thefive.workplace.core.design.WorkplaceLoading
import space.thefive.workplace.core.design.WorkplacePoints
import space.thefive.workplace.core.design.WorkplaceProgress
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceTheme

/** How looking for a newer app, and getting it, stands. */
@Immutable
sealed interface AppUpdate {
    data object Looking : AppUpdate

    /** @param news what is better in it, one line each. */
    data class Found(val version: String, val megabytes: Int, val news: List<String>) : AppUpdate

    /** @param share from 0 to 1. */
    data class Downloading(val share: Float, val megabytes: Int) : AppUpdate

    data object Failed : AppUpdate

    /** @param megabytes how much room it needs. */
    data class NoRoom(val megabytes: Int) : AppUpdate

    data object Offline : AppUpdate

    data class Newest(val version: String) : AppUpdate

    /** The app started for the first time after an update. */
    data class Installed(val version: String, val news: List<String>) : AppUpdate
}

enum class AppUpdateAction { Install, TryAgain, FreeUpRoom, Close }

/** The sheet of an update. It goes away when [update] turns null. */
@Composable
fun AppUpdateSheet(update: AppUpdate?, onAction: (AppUpdateAction) -> Unit, modifier: Modifier = Modifier) {
    var last by remember { mutableStateOf(update) }
    if (update != null) last = update
    val shown = last ?: return
    WorkplaceSheet(
        open = update != null,
        onClose = { onAction(AppUpdateAction.Close) },
        modifier = modifier,
        title = shown.title(),
        subtitle = shown.details(),
        centred = true,
        footer = if (shown == AppUpdate.Looking) null else ({ Buttons(shown, onAction) })
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.page),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { About(shown) }
    }
}

/** This version is too old to go on. [share] is how far the newer one is, or null before it was asked for. */
@Composable
fun UpdateNeededPage(share: Float?, onUpdate: () -> Unit, modifier: Modifier = Modifier) {
    WorkplaceFullPage(
        picture = DesignR.drawable.design_dina_tablet,
        title = stringResource(R.string.shell_update_needed),
        text = stringResource(R.string.shell_update_needed_text),
        modifier = modifier
    ) {
        if (share == null) {
            WorkplaceButton(
                text = stringResource(R.string.shell_update_now),
                onClick = onUpdate,
                modifier = Modifier.fillMaxWidth(),
                size = WorkplaceButtonSize.OnPage
            )
        } else {
            WorkplaceProgress(stringResource(R.string.shell_update_downloading), share)
            Text(
                text = stringResource(R.string.shell_percent, share.percent()),
                color = WorkplaceTheme.colours.textQuiet,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AppUpdate.title(): String = stringResource(
    when (this) {
        AppUpdate.Looking -> R.string.shell_update_looking
        is AppUpdate.Found -> R.string.shell_update_found
        is AppUpdate.Downloading -> R.string.shell_update_downloading
        AppUpdate.Failed -> R.string.shell_update_failed
        is AppUpdate.NoRoom -> R.string.shell_update_no_room
        AppUpdate.Offline -> R.string.shell_you_are_offline
        is AppUpdate.Newest -> R.string.shell_update_newest
        is AppUpdate.Installed -> R.string.shell_update_installed
    }
)

@Composable
private fun AppUpdate.details(): String? = when (this) {
    AppUpdate.Looking, AppUpdate.Failed -> null
    is AppUpdate.Found -> stringResource(R.string.shell_update_size, version, megabytes.toString())
    is AppUpdate.Downloading -> stringResource(R.string.shell_update_part, share.percent(), megabytes.toString())
    is AppUpdate.NoRoom -> stringResource(R.string.shell_update_room_needed, megabytes.toString())
    AppUpdate.Offline -> stringResource(R.string.shell_update_offline)
    is AppUpdate.Newest -> stringResource(R.string.shell_version, version)
    is AppUpdate.Installed -> stringResource(R.string.shell_version, version)
}

@Composable
private fun About(update: AppUpdate) {
    when (update) {
        AppUpdate.Looking -> WorkplaceLoading(
            name = stringResource(R.string.shell_update_looking),
            modifier = Modifier.padding(vertical = Spacing.large),
            size = Sizes.loading
        )

        is AppUpdate.Downloading -> WorkplaceProgress(
            name = stringResource(R.string.shell_update_downloading),
            share = update.share,
            modifier = Modifier.padding(vertical = Spacing.small)
        )

        is AppUpdate.Found -> News(update.news)

        is AppUpdate.Installed -> News(update.news)

        AppUpdate.Failed -> Dina(DesignR.drawable.design_dina_headset)

        is AppUpdate.NoRoom -> Dina(DesignR.drawable.design_dina_tablet)

        AppUpdate.Offline -> Dina(DesignR.drawable.design_dina_desk)

        is AppUpdate.Newest -> Dina(DesignR.drawable.design_dina_celebrate)
    }
}

@Composable
private fun News(lines: List<String>) {
    Box(contentAlignment = Alignment.Center) { WorkplacePoints(lines, wide = false) }
}

@Composable
private fun Dina(picture: Int) {
    Image(painterResource(picture), contentDescription = null, modifier = Modifier.size(Sizes.illustrationSmall))
}

@Composable
private fun Buttons(update: AppUpdate, onAction: (AppUpdateAction) -> Unit) {
    val close = { onAction(AppUpdateAction.Close) }
    val main = when (update) {
        is AppUpdate.Found -> R.string.shell_update to AppUpdateAction.Install
        AppUpdate.Failed -> R.string.shell_try_again to AppUpdateAction.TryAgain
        is AppUpdate.NoRoom -> R.string.shell_update_free_room to AppUpdateAction.FreeUpRoom
        else -> null
    }
    if (main == null) {
        val downloading = update is AppUpdate.Downloading
        WorkplaceButton(
            text = stringResource(if (downloading) R.string.shell_hide else R.string.shell_ok),
            onClick = close,
            modifier = Modifier.fillMaxWidth(),
            kind = if (downloading) WorkplaceButtonKind.Quiet else WorkplaceButtonKind.Main,
            size = WorkplaceButtonSize.OnSheet
        )
    } else {
        WorkplaceButtonRow(
            secondaryText = stringResource(R.string.shell_later),
            onSecondary = close,
            primaryText = stringResource(main.first),
            onPrimary = { onAction(main.second) }
        )
    }
}

private fun Float.percent(): String = (coerceIn(0f, 1f) * WHOLE).roundToInt().toString()

private const val WHOLE = 100
