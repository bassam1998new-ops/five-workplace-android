package space.thefive.workplace.core.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonRow
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceStatusLayout
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.elapsedText

/** Why Workplace cannot be opened right now (3.3:down and 3.3:plan). */
@Immutable
sealed interface WorkplaceUnavailableKind {
    data object Down : WorkplaceUnavailableKind
    data class PlannedWork(val backAtTime: String? = null) : WorkplaceUnavailableKind
}

/**
 * Signed-in "Page not found" (3.3:gone). Uses the same neutral words whether the target moved,
 * was deleted, or is private so nobody learns that a private thing exists.
 */
@Composable
fun PageNotFoundPage(onSearch: () -> Unit, onGoHome: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    InnerPage(title = "", onBack = onBack, modifier = modifier, header = {}) { padding ->
        WorkplaceStatusLayout(
            illustration = DesignR.drawable.design_dina_point,
            title = stringResource(R.string.shell_not_found_title),
            text = stringResource(R.string.shell_not_found_text),
            modifier = Modifier.padding(padding),
            inPage = true
        ) {
            WorkplaceButtonRow(
                secondaryText = stringResource(R.string.shell_search),
                onSecondary = onSearch,
                primaryText = stringResource(R.string.shell_go_home),
                onPrimary = onGoHome,
                equalWidth = false
            )
        }
    }
}

/** Signed-out "Page not found" with brand wordmark and Sign in button (3.3:out). */
@Composable
fun SignedOutNotFoundPage(onSignIn: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    StatusPageShell(onBack = onBack, modifier = modifier) { padding ->
        WorkplaceStatusLayout(
            illustration = DesignR.drawable.design_dina_point,
            title = stringResource(R.string.shell_not_found_title),
            text = stringResource(R.string.shell_not_found_text),
            modifier = Modifier.padding(padding)
        ) {
            WorkplaceButton(
                text = stringResource(R.string.shell_sign_in),
                onClick = onSignIn,
                size = WorkplaceButtonSize.OnPage
            )
        }
    }
}

/**
 * Full-page outage or planned work screen (3.3:down and 3.3:plan).
 *
 * @param nextTrySeconds remaining countdown seconds shown with Western digits, or null when not counting down.
 * @param lastCheckTime formatted time of the last check, or null if not yet checked.
 */
@Composable
fun WorkplaceUnavailablePage(
    kind: WorkplaceUnavailableKind,
    onSeeStatus: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    nextTrySeconds: Long? = null,
    lastCheckTime: String? = null,
    retrying: Boolean = false,
    onBack: (() -> Unit)? = null
) {
    val title = when (kind) {
        WorkplaceUnavailableKind.Down -> stringResource(R.string.shell_down_title)
        is WorkplaceUnavailableKind.PlannedWork -> stringResource(R.string.shell_planned_title)
    }
    val text = when (kind) {
        WorkplaceUnavailableKind.Down -> stringResource(R.string.shell_down_text)

        is WorkplaceUnavailableKind.PlannedWork -> if (kind.backAtTime != null) {
            stringResource(R.string.shell_planned_text, kind.backAtTime)
        } else {
            stringResource(R.string.shell_planned_text_plain)
        }
    }
    val countdown = nextTrySeconds?.let { elapsedText(it.coerceAtLeast(0L)) }
    val caption = when {
        countdown != null && lastCheckTime != null ->
            stringResource(R.string.shell_next_try_and_check, countdown, lastCheckTime)

        countdown != null -> stringResource(R.string.shell_next_try, countdown)

        lastCheckTime != null -> stringResource(R.string.shell_last_check, lastCheckTime)

        else -> null
    }
    StatusPageShell(onBack = onBack, modifier = modifier) { padding ->
        WorkplaceStatusLayout(
            illustration = DesignR.drawable.design_dina_desk,
            title = title,
            text = text,
            modifier = Modifier.padding(padding),
            caption = caption
        ) {
            WorkplaceButtonRow(
                secondaryText = stringResource(R.string.shell_see_status),
                onSecondary = onSeeStatus,
                primaryText = stringResource(R.string.shell_try_again),
                onPrimary = onRetry,
                equalWidth = false,
                primaryWorking = if (retrying) stringResource(DesignR.string.design_problem_retrying) else null
            )
        }
    }
}

@Composable
private fun StatusPageShell(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    if (onBack != null) {
        InnerPage(title = "", onBack = onBack, modifier = modifier, header = {}, content = content)
    } else {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = WorkplaceTheme.colours.page,
            contentColor = WorkplaceTheme.colours.text
        ) {
            Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                content(PaddingValues())
            }
        }
    }
}
