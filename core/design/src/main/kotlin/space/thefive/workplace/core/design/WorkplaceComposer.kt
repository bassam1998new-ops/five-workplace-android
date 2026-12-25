package space.thefive.workplace.core.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.text

/**
 * Where a message is written or said, at the lower edge of a chat.
 *
 * @param name says what to write; shown while the field is empty.
 * @param recording the voice note that is being recorded, if there is one.
 * @param onVoice is null where nothing can be said, only written.
 * @param above stands over the field, such as the message that is answered.
 * @param leading and [camera] stand in the field, before and after the words. The camera leaves once there are words.
 */
@Composable
fun WorkplaceComposer(
    message: TextFieldState,
    name: String,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    recording: VoiceRecording? = null,
    onVoice: ((VoiceAction) -> Unit)? = null,
    fieldModifier: Modifier = Modifier,
    above: @Composable () -> Unit = {},
    leading: @Composable () -> Unit = {},
    camera: @Composable () -> Unit = {}
) {
    val written = message.text.isNotBlank()
    Surface(modifier = modifier, color = WorkplaceTheme.colours.page, contentColor = WorkplaceTheme.colours.text) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(vertical = Spacing.small)) {
            above()
            Row(
                modifier = Modifier.padding(horizontal = Spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                verticalAlignment = Alignment.Bottom
            ) {
                if (recording != null && onVoice != null) {
                    RecordingBar(recording, { onVoice(VoiceAction.Cancel) }, Modifier.weight(1f))
                } else {
                    WorkplaceMessageField(
                        message = message,
                        name = name,
                        modifier = fieldModifier.weight(1f),
                        leading = leading,
                        trailing = { if (!written) camera() }
                    )
                }
                if (onVoice != null && (recording != null || !written)) {
                    VoiceButton(recording = recording != null, onVoice = onVoice)
                } else {
                    SendButton(onSend, enabled = written)
                }
            }
        }
    }
}

@Composable
private fun SendButton(onSend: () -> Unit, enabled: Boolean) {
    WorkplaceIconButton(
        icon = R.drawable.design_ic_send,
        name = stringResource(R.string.design_send),
        onClick = onSend,
        modifier = Modifier.size(Sizes.field),
        kind = WorkplaceIconButtonKind.Main,
        enabled = enabled
    )
}
