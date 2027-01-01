package space.thefive.workplace.core.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** What stands at the end of a [WorkplaceSettingRow]. */
@Immutable
sealed interface SettingEnd {
    data class Tag(val text: String, val tone: TagTone = TagTone.Plain) : SettingEnd

    data class Button(
        val text: String,
        val kind: WorkplaceButtonKind = WorkplaceButtonKind.Quiet,
        val onClick: () -> Unit
    ) : SettingEnd
}

/** The name over the [WorkplaceSettingRow]s that belong together. The [first] one of a page lies close to the bar. */
@Composable
fun WorkplaceSettingHeading(text: String, modifier: Modifier = Modifier, first: Boolean = false) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.page + Spacing.tiny)
            .padding(top = if (first) Spacing.tiny else Spacing.wideButton, bottom = Spacing.medium)
            .semantics { heading() },
        color = WorkplaceTheme.colours.text,
        style = MaterialTheme.typography.titleMedium
    )
}

/**
 * One thing in settings and how it stands. At the largest text sizes the [end] moves under the words.
 *
 * @param line a thin line over the row, for every row but the first under its heading.
 * @param onClick null when the row leads nowhere.
 */
@Composable
fun WorkplaceSettingRow(
    title: String,
    secondLine: String,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
    end: SettingEnd? = null,
    line: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val below = LocalDensity.current.fontScale >= LARGE_TEXT
    val side = Spacing.page + Spacing.tiny
    // TalkBack reads the row as one, but a button at its end stays apart from the words.
    val asOne = Modifier.semantics(mergeDescendants = true) {}
    val apart = end is SettingEnd.Button
    val press = if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)
    Column(modifier.fillMaxWidth()) {
        if (line) HorizontalDivider(Modifier.padding(horizontal = side), color = WorkplaceTheme.colours.line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (apart) Modifier else asOne)
                .then(press)
                .heightIn(min = Sizes.settingRow)
                .padding(horizontal = side),
            horizontalArrangement = Arrangement.spacedBy(Spacing.rowGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            Column(
                modifier = Modifier.weight(1f).padding(vertical = Spacing.narrow),
                verticalArrangement = Arrangement.spacedBy(Spacing.narrow)
            ) {
                Words(title, secondLine, if (apart) asOne else Modifier)
                if (below && end != null) End(title, end)
            }
            if (!below && end != null) End(title, end)
        }
    }
}

@Composable
private fun Words(title: String, secondLine: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(text = title, color = WorkplaceTheme.colours.text, style = MaterialTheme.typography.titleSmall)
        Text(
            text = secondLine,
            color = WorkplaceTheme.colours.textQuiet,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun End(title: String, end: SettingEnd) {
    when (end) {
        is SettingEnd.Tag -> WorkplaceTag(end.text, tone = end.tone)

        is SettingEnd.Button -> {
            val name = stringResource(R.string.design_setting_action, end.text, title)
            WorkplaceButton(
                text = end.text,
                onClick = end.onClick,
                modifier = Modifier.semantics { contentDescription = name },
                kind = end.kind,
                size = WorkplaceButtonSize.InRow
            )
        }
    }
}
