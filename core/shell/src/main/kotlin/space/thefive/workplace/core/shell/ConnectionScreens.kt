package space.thefive.workplace.core.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WindowAction
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceFullPage
import space.thefive.workplace.core.design.WorkplaceSnackbarState
import space.thefive.workplace.core.design.WorkplaceTopBanner

/** What the person changed and the app could not send yet. */
@Immutable
data class Unsent(val count: Int, val onSee: () -> Unit)

/** The app was opened with no connection and keeps nothing it could show. */
@Composable
fun OfflinePage(onRetry: () -> Unit, modifier: Modifier = Modifier, retrying: Boolean = false) {
    WorkplaceFullPage(
        picture = DesignR.drawable.design_dina_desk,
        title = stringResource(R.string.shell_offline_title),
        text = stringResource(R.string.shell_offline_text),
        modifier = modifier
    ) {
        WorkplaceButton(
            text = stringResource(R.string.shell_try_again),
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth(),
            size = WorkplaceButtonSize.OnPage,
            working = if (retrying) stringResource(R.string.shell_checking) else null
        )
    }
}

private enum class Notice { BackOnline, Unsent }

/** Over the top of every page: for a moment that the connection is back, and what still waits to be sent. */
@Composable
internal fun ConnectionNotice(offline: Boolean, unsent: Unsent?, modifier: Modifier = Modifier) {
    var wasOffline by remember { mutableStateOf(offline) }
    var back by remember { mutableStateOf(false) }
    LaunchedEffect(offline) {
        back = wasOffline && !offline
        wasOffline = offline
        if (back) {
            delay(BACK_ONLINE_MS)
            back = false
        }
    }
    val notice = when {
        back -> Notice.BackOnline
        unsent != null -> Notice.Unsent
        else -> null
    }
    AnimatedContent(
        targetState = notice,
        modifier = modifier,
        transitionSpec = {
            slideInVertically { -it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
        },
        label = "connection"
    ) { shown ->
        val place = Modifier.statusBarsPadding().padding(Spacing.pill)
        when (shown) {
            Notice.BackOnline -> WorkplaceTopBanner(
                text = stringResource(R.string.shell_back_online),
                icon = DesignR.drawable.design_ic_check,
                modifier = place
            )

            Notice.Unsent -> UnsentBanner(unsent, place)

            null -> Box(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun UnsentBanner(unsent: Unsent?, modifier: Modifier = Modifier) {
    // It stays on the banner while the banner slides away.
    val last = remember { mutableStateOf(unsent) }
    if (unsent != null) last.value = unsent
    val waiting = last.value ?: return
    WorkplaceTopBanner(
        text = pluralStringResource(R.plurals.shell_unsent, waiting.count, waiting.count.toString()),
        icon = DesignR.drawable.design_ic_cloud,
        modifier = modifier,
        colour = null,
        action = WindowAction(stringResource(R.string.shell_see_them), onClick = waiting.onSee)
    )
}

/** How far a newer version of the app is on this phone. */
enum class NewVersion {
    Available,
    Downloaded,

    /** It is there, and waits until the call is over. */
    AfterCall
}

/** Tells once about [version] in [messages]. A call is never cut off for it. */
@Composable
fun NewVersionMessage(version: NewVersion?, messages: WorkplaceSnackbarState, onRestart: () -> Unit) {
    val restart by rememberUpdatedState(onRestart)
    val action = stringResource(R.string.shell_restart)
    val text = when (version) {
        NewVersion.Available -> stringResource(R.string.shell_update_found)
        NewVersion.Downloaded -> stringResource(R.string.shell_update_ready)
        NewVersion.AfterCall -> stringResource(R.string.shell_update_after_call)
        null -> return
    }
    LaunchedEffect(version, messages) {
        val label = action.takeIf { version != NewVersion.AfterCall }
        if (messages.show(text, label)) restart()
    }
}

private const val BACK_ONLINE_MS = 3_000L
