package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceDecision
import space.thefive.workplace.core.design.WorkplaceDecisionChoice
import space.thefive.workplace.core.design.WorkplaceDecisionDeck
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTone

internal val decisionDeckSample = PartSample("decision-deck") {
    val ready = WorkplaceDecision(
        key = "ready",
        tone = WorkplaceTone.Peach,
        label = stringResource(R.string.design_sample_controls_ready),
        icon = R.drawable.design_ic_visibility,
        title = stringResource(R.string.design_sample_controls_page_title),
        mainAction = stringResource(R.string.design_sample_controls_approve),
        otherAction = stringResource(R.string.design_sample_controls_send_back)
    )
    val question = WorkplaceDecision(
        key = "question",
        tone = WorkplaceTone.Mint,
        label = stringResource(R.string.design_sample_controls_asks),
        icon = R.drawable.design_ic_help,
        title = stringResource(R.string.design_sample_controls_question),
        mainAction = stringResource(R.string.design_sample_controls_look),
        detail = stringResource(R.string.design_sample_controls_offer),
        answers = listOf(
            stringResource(R.string.design_sample_controls_this_year),
            stringResource(R.string.design_sample_controls_last_year)
        )
    )
    val late = WorkplaceDecision(
        key = "late",
        tone = WorkplaceTone.Sky,
        label = stringResource(R.string.design_sample_controls_overdue),
        icon = R.drawable.design_ic_schedule,
        title = stringResource(R.string.design_sample_controls_overdue_title),
        mainAction = stringResource(R.string.design_sample_controls_ask),
        detail = stringResource(R.string.design_sample_controls_overdue_detail),
        otherAction = stringResource(R.string.design_sample_controls_move)
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        Pile(listOf(ready, question, late))
        Pile(listOf(question, late))
        Pile(listOf(late))
    }
}

/** A pile that behaves as in the app: a decided card leaves and one put off goes to the bottom. */
@Composable
private fun Pile(start: List<WorkplaceDecision>) {
    var left by remember { mutableStateOf(start.map { it.key }) }
    WorkplaceDecisionDeck(
        decisions = left.mapNotNull { key -> start.find { it.key == key } },
        onChoose = { key, choice ->
            left = if (choice == WorkplaceDecisionChoice.Later) left - key + key else left - key
        },
        picture = if (start.first().key == "ready") {
            { Picture() }
        } else {
            null
        },
        content = { if (it.key == "ready") Draft() }
    )
}

@Composable
private fun Draft() {
    Column(
        Modifier
            .background(WorkplaceTheme.colours.raised, RoundedCornerShape(Corners.medium))
            .padding(Spacing.large)
    ) {
        Text(
            stringResource(R.string.design_sample_controls_version),
            color = WorkplaceTheme.colours.textQuiet,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun Picture() {
    Box(
        Modifier.size(Sizes.faceLarge).background(WorkplaceTheme.colours.veil, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.design_ic_smart_toy_filled),
            contentDescription = null,
            modifier = Modifier.size(Sizes.face)
        )
    }
}
