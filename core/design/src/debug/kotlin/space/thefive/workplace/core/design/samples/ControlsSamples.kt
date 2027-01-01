package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonGroup
import space.thefive.workplace.core.design.WorkplaceButtonKind
import space.thefive.workplace.core.design.WorkplaceButtonSize
import space.thefive.workplace.core.design.WorkplaceChoice
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceIconButtonKind
import space.thefive.workplace.core.design.WorkplaceIconToggleButton
import space.thefive.workplace.core.design.WorkplaceSlidingChoice
import space.thefive.workplace.core.design.WorkplaceSwitch
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTickRow

internal val buttonSample = PartSample("button") {
    val save = stringResource(R.string.design_sample_controls_save)
    val saving = stringResource(R.string.design_sample_controls_saving)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        Buttons {
            WorkplaceButton(save, onClick = {})
            WorkplaceButton(
                stringResource(R.string.design_sample_controls_cancel),
                onClick = {},
                kind = WorkplaceButtonKind.Quiet
            )
            WorkplaceButton(save, onClick = {}, kind = WorkplaceButtonKind.Outlined)
            WorkplaceButton(
                stringResource(R.string.design_sample_controls_remove),
                onClick = {},
                kind = WorkplaceButtonKind.Danger,
                icon = R.drawable.design_ic_delete
            )
        }
        Buttons {
            WorkplaceButton(save, onClick = {}, size = WorkplaceButtonSize.Small)
            WorkplaceButton(save, onClick = {}, size = WorkplaceButtonSize.Normal)
            WorkplaceButton(
                stringResource(R.string.design_sample_controls_join),
                onClick = {},
                size = WorkplaceButtonSize.Large,
                icon = R.drawable.design_ic_call_filled
            )
        }
        Buttons {
            WorkplaceButton(save, onClick = {}, enabled = false)
            WorkplaceButton(save, onClick = {}, kind = WorkplaceButtonKind.Quiet, enabled = false)
            WorkplaceButton(save, onClick = {}, kind = WorkplaceButtonKind.Outlined, enabled = false)
            WorkplaceButton(save, onClick = {}, working = saving)
            WorkplaceButton(save, onClick = {}, kind = WorkplaceButtonKind.Quiet, working = saving)
            WorkplaceButton(save, onClick = {}, kind = WorkplaceButtonKind.Outlined, working = saving)
        }
        Buttons {
            WorkplaceButton(save, onClick = {}, interactionSource = pressedSource())
            WorkplaceButton(
                save,
                onClick = {},
                size = WorkplaceButtonSize.Large,
                kind = WorkplaceButtonKind.Quiet,
                interactionSource = pressedSource()
            )
            WorkplaceButton(
                save,
                onClick = {},
                kind = WorkplaceButtonKind.Outlined,
                interactionSource = pressedSource()
            )
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(WorkplaceTheme.colours.peach, RoundedCornerShape(Corners.group))
                .padding(Spacing.large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            WorkplaceButton(save, onClick = {})
            WorkplaceButton(
                stringResource(R.string.design_sample_controls_cancel),
                onClick = {},
                kind = WorkplaceButtonKind.OnSoft
            )
            WorkplaceButton(save, onClick = {}, kind = WorkplaceButtonKind.OnSoft, enabled = false)
        }
        WorkplaceButton(
            stringResource(R.string.design_sample_controls_long),
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

internal val iconButtonSample = PartSample("icon-button") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        Buttons {
            WorkplaceIconButton(R.drawable.design_ic_search, stringResource(R.string.design_sample_controls_search), {})
            WorkplaceIconButton(
                R.drawable.design_ic_more_vert,
                stringResource(R.string.design_sample_controls_more),
                onClick = {},
                kind = WorkplaceIconButtonKind.Filled
            )
            WorkplaceIconButton(
                R.drawable.design_ic_add,
                stringResource(R.string.design_sample_controls_add),
                onClick = {},
                kind = WorkplaceIconButtonKind.Main
            )
            WorkplaceIconButton(
                R.drawable.design_ic_add,
                stringResource(R.string.design_sample_controls_add),
                onClick = {},
                kind = WorkplaceIconButtonKind.Main,
                enabled = false
            )
            WorkplaceIconButton(
                R.drawable.design_ic_more_vert,
                stringResource(R.string.design_sample_controls_more),
                onClick = {},
                kind = WorkplaceIconButtonKind.Filled,
                interactionSource = pressedSource()
            )
        }
        Buttons {
            Microphone(startsOn = false)
            Microphone(startsOn = true)
            Microphone(startsOn = false, enabled = false)
            Microphone(startsOn = true, enabled = false)
        }
    }
}

internal val buttonGroupSample = PartSample("button-group") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        Group(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_people)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_rooms))
        )
        Group(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_yes), R.drawable.design_ic_check),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_maybe), R.drawable.design_ic_help),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_no), R.drawable.design_ic_close)
        )
        Group(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_mine)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_everyone)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_late)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_done))
        )
        Group(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_long)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_cancel))
        )
    }
}

internal val slidingChoiceSample = PartSample("sliding-choice") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        Sliding(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_people)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_rooms))
        )
        Sliding(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_yes), R.drawable.design_ic_check),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_maybe), R.drawable.design_ic_help),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_no), R.drawable.design_ic_close)
        )
        Sliding(
            WorkplaceChoice(stringResource(R.string.design_sample_controls_long)),
            WorkplaceChoice(stringResource(R.string.design_sample_controls_cancel))
        )
    }
}

internal val switchSample = PartSample("switch") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        TickOption(stringResource(R.string.design_sample_controls_not_ticked), startsOn = false)
        TickOption(stringResource(R.string.design_sample_controls_ticked), startsOn = true)
        TickOption(stringResource(R.string.design_sample_controls_locked), startsOn = false, locked = true)
        Buttons {
            Setting(startsOn = true)
            Setting(startsOn = false)
            Setting(startsOn = true, enabled = false)
            Setting(startsOn = false, enabled = false)
        }
    }
}

@Composable
private fun Buttons(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) { content() }
}

@Composable
private fun pressedSource(): MutableInteractionSource {
    val source = remember { MutableInteractionSource() }
    LaunchedEffect(source) {
        // The button starts listening in its first frame and hears nothing sent before that.
        withFrameNanos {}
        source.emit(PressInteraction.Press(Offset.Zero))
    }
    return source
}

@Composable
private fun Microphone(startsOn: Boolean, enabled: Boolean = true) {
    var on by remember { mutableStateOf(startsOn) }
    WorkplaceIconToggleButton(
        checked = on,
        onCheckedChange = { on = it },
        icon = R.drawable.design_ic_mic_off_filled,
        name = stringResource(R.string.design_sample_controls_mic),
        checkedIcon = R.drawable.design_ic_mic_filled,
        enabled = enabled
    )
}

@Composable
private fun Group(vararg choices: WorkplaceChoice) {
    var chosen by remember { mutableIntStateOf(0) }
    WorkplaceButtonGroup(choices.toList(), chosen, onChoose = { chosen = it })
}

@Composable
private fun Sliding(vararg choices: WorkplaceChoice) {
    var chosen by remember { mutableIntStateOf(1) }
    WorkplaceSlidingChoice(choices.toList(), chosen, onChoose = { chosen = it })
}

@Composable
private fun Setting(startsOn: Boolean, enabled: Boolean = true) {
    var on by remember { mutableStateOf(startsOn) }
    WorkplaceSwitch(on, { on = it }, stringResource(R.string.design_sample_controls_remind), enabled = enabled)
}

@Composable
private fun TickOption(title: String, startsOn: Boolean, locked: Boolean = false) {
    var on by remember { mutableStateOf(startsOn) }
    WorkplaceTickRow(title = title, checked = on, onCheckedChange = { on = it }, locked = locked)
}
