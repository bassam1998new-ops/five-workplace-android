package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.VoiceRecording
import space.thefive.workplace.core.design.WorkplaceComposer
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplaceLivePill
import space.thefive.workplace.core.design.WorkplaceTypingBubble
import space.thefive.workplace.core.design.WorkplaceVoiceWave

internal val composerSample = PartSample("composer") {
    val name = stringResource(R.string.design_sample_composer_name)
    val add: @Composable () -> Unit = {
        WorkplaceIconButton(R.drawable.design_ic_add, stringResource(R.string.design_sample_composer_add), onClick = {})
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        WorkplaceTypingBubble(stringResource(R.string.design_sample_composer_person))
        WorkplaceLivePill(stringResource(R.string.design_sample_composer_live))
        WorkplaceVoiceWave(sampleLevels, Modifier.width(Sizes.voiceWidth), played = 0.5f)
        WorkplaceComposer(rememberTextFieldState(), name, onSend = {}, onVoice = {}, leading = add)
        WorkplaceComposer(
            message = rememberTextFieldState(stringResource(R.string.design_sample_chat_answer)),
            name = name,
            onSend = {},
            onVoice = {},
            leading = add
        )
        WorkplaceComposer(
            message = rememberTextFieldState(),
            name = name,
            onSend = {},
            recording = VoiceRecording(83, sampleLevels),
            onVoice = {}
        )
    }
}

private val sampleLevels = List(22) { 0.2f + it * 5 % 9 / 12f }
