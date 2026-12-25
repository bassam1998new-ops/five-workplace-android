package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SnackbarBar
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceBubbleRun
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceChatBubble
import space.thefive.workplace.core.design.WorkplaceDelivery
import space.thefive.workplace.core.design.WorkplaceEmpty
import space.thefive.workplace.core.design.WorkplaceMenu
import space.thefive.workplace.core.design.WorkplaceMenuItem
import space.thefive.workplace.core.design.WorkplaceProblem
import space.thefive.workplace.core.design.WorkplaceQuote
import space.thefive.workplace.core.design.WorkplaceReaction
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSheetHeight

private val sheetSample = PartSample("sheet", opensWindow = true) { SheetExample(WorkplaceSheetHeight.Content) }

private val tallSheetSample = PartSample("sheet-tall", opensWindow = true) { SheetExample(WorkplaceSheetHeight.Tall) }

private val menuSample = PartSample("menu", opensWindow = true) {
    var open by remember { mutableStateOf(true) }
    // Fills the screen so that the picture shows the menu over the page.
    Box(Modifier.fillMaxSize()) {
        Box {
            WorkplaceButton(
                text = stringResource(R.string.design_sample_menu_open),
                onClick = { open = true }
            )
            WorkplaceMenu(
                open = open,
                onClose = { open = false },
                groups = listOf(
                    listOf(
                        WorkplaceMenuItem(
                            stringResource(
                                R.string.design_sample_menu_share
                            ),
                            R.drawable.design_ic_arrow_forward,
                            {
                            }
                        ),
                        WorkplaceMenuItem(
                            stringResource(R.string.design_sample_menu_newest),
                            R.drawable.design_ic_schedule,
                            {},
                            chosen = true
                        ),
                        WorkplaceMenuItem(
                            stringResource(R.string.design_sample_menu_archive),
                            R.drawable.design_ic_cloud_off,
                            {},
                            enabled = false
                        )
                    ),
                    listOf(
                        WorkplaceMenuItem(
                            stringResource(R.string.design_sample_menu_delete),
                            R.drawable.design_ic_delete,
                            {},
                            dangerous = true
                        )
                    )
                )
            )
        }
    }
}

private val snackbarSample = PartSample("snackbar") {
    Column {
        SnackbarBar(stringResource(R.string.design_sample_snack_plain), actionLabel = null, onAction = {})
        SnackbarBar(
            stringResource(R.string.design_sample_snack_action),
            actionLabel = stringResource(R.string.design_sample_snack_undo),
            onAction = {}
        )
        SnackbarBar(
            stringResource(R.string.design_sample_snack_long),
            actionLabel = stringResource(R.string.design_sample_snack_undo),
            onAction = {}
        )
    }
}

private val emptySample = PartSample("empty") {
    Column {
        WorkplaceEmpty(title = stringResource(R.string.design_sample_empty_title))
        WorkplaceEmpty(
            title = stringResource(R.string.design_sample_empty_title),
            text = stringResource(R.string.design_sample_empty_text),
            picture = {
                Icon(
                    painterResource(R.drawable.design_ic_task_alt),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.faceLarge)
                )
            },
            action = {
                WorkplaceButton(
                    text = stringResource(R.string.design_sample_empty_button),
                    onClick = {}
                )
            }
        )
    }
}

private val problemSample = PartSample("problem") {
    Column {
        listOf(false, true).forEach { retrying ->
            WorkplaceProblem(
                title = stringResource(R.string.design_sample_problem_title),
                onRetry = {},
                text = stringResource(R.string.design_sample_problem_text),
                retrying = retrying
            )
        }
    }
}

private val chatBubbleSample = PartSample("chat-bubble") {
    val sender = stringResource(R.string.design_sample_chat_sender)
    val time = stringResource(R.string.design_sample_chat_time)
    val question = stringResource(R.string.design_sample_chat_question)
    val answer = stringResource(R.string.design_sample_chat_answer)
    val short = stringResource(R.string.design_sample_chat_short)
    val reactions = listOf(
        WorkplaceReaction("👍", stringResource(R.string.design_sample_chat_thumb), count = 2, chosen = true),
        WorkplaceReaction("🎉", stringResource(R.string.design_sample_chat_party), count = 1)
    )
    val face: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.design_ic_smart_toy_filled),
            contentDescription = null,
            modifier = Modifier.size(Sizes.faceSmall)
        )
    }
    Column(Modifier.fillMaxWidth().padding(bottom = Spacing.small)) {
        WorkplaceChatBubble(
            answer,
            own = false,
            run = WorkplaceBubbleRun.First,
            sender = sender,
            time = time,
            face = face
        )
        WorkplaceChatBubble(question, own = false, run = WorkplaceBubbleRun.Middle, face = face)
        WorkplaceChatBubble(short, own = false, run = WorkplaceBubbleRun.Last, reactions = reactions, face = face)
        WorkplaceChatBubble(question, own = true, run = WorkplaceBubbleRun.First)
        WorkplaceChatBubble(answer, own = true, run = WorkplaceBubbleRun.Middle)
        WorkplaceChatBubble(short, own = true, run = WorkplaceBubbleRun.Last, reactions = reactions)
        WorkplaceChatBubble(
            stringResource(R.string.design_sample_chat_thanks),
            own = false,
            quote = WorkplaceQuote(sender, answer)
        )
        WorkplaceChatBubble(stringResource(R.string.design_sample_chat_in_arabic), own = false)
        WorkplaceChatBubble(stringResource(R.string.design_sample_chat_in_english), own = true)
        WorkplaceChatBubble(short, own = true, delivery = WorkplaceDelivery.Sending)
        WorkplaceChatBubble(short, own = true, delivery = WorkplaceDelivery.NotSent)
    }
}

internal val surfaceSamples =
    listOf(sheetSample, tallSheetSample, menuSample, snackbarSample, emptySample, problemSample, chatBubbleSample)

@Composable
private fun SheetExample(height: WorkplaceSheetHeight) {
    var open by remember { mutableStateOf(true) }
    // Fills the screen so that the picture shows the sheet over the page.
    Box(Modifier.fillMaxSize()) {
        WorkplaceButton(
            text = stringResource(R.string.design_sample_sheet_open),
            onClick = { open = true }
        )
    }
    WorkplaceSheet(
        open = open,
        onClose = { open = false },
        height = height,
        title = stringResource(R.string.design_sample_sheet_title),
        subtitle = stringResource(R.string.design_sample_sheet_subtitle)
    ) {
        Column(Modifier.padding(horizontal = Spacing.page)) {
            Text(stringResource(R.string.design_sample_sheet_line))
            WorkplaceButton(
                text = stringResource(R.string.design_sample_sheet_button),
                onClick = { open = false },
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.medium)
            )
        }
    }
}
