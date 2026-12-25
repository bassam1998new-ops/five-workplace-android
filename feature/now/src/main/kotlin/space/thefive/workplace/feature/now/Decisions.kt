package space.thefive.workplace.feature.now

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceDecision
import space.thefive.workplace.core.design.WorkplaceDecisionChoice
import space.thefive.workplace.core.design.WorkplaceDecisionDeck
import space.thefive.workplace.core.design.WorkplaceFace
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.durationText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.weekdayText

/** The pile of what waits for the person. */
@Composable
internal fun Decisions(decisions: List<Decision>, onAction: (NowAction) -> Unit, modifier: Modifier = Modifier) {
    val byId = decisions.associateBy { it.id }
    WorkplaceDecisionDeck(
        decisions = decisions.map { it.card() },
        onChoose = { id, choice -> byId[id]?.let { onAction(it.action(choice)) } },
        modifier = modifier,
        picture = { card -> byId[card.key]?.let { DecisionPicture(it) } },
        content = { card ->
            when (val decision = byId[card.key]) {
                is Decision.Ready -> Draft(decision)
                is Decision.Hours -> HoursOfCard(decision.days)
                else -> Unit
            }
        }
    )
}

@Composable
private fun Decision.card(): WorkplaceDecision = when (this) {
    is Decision.Ready -> WorkplaceDecision(
        key = id,
        tone = SoftColour.Peach,
        label = stringResource(R.string.now_ready),
        icon = DesignR.drawable.design_ic_visibility,
        title = title,
        mainAction = stringResource(R.string.now_approve),
        otherAction = stringResource(R.string.now_send_back)
    )

    is Decision.Question -> WorkplaceDecision(
        key = id,
        tone = if (stuck) SoftColour.Butter else SoftColour.Mint,
        label = stringResource(if (stuck) R.string.now_stuck else R.string.now_asks, agent.name),
        icon = if (stuck) DesignR.drawable.design_ic_front_hand else DesignR.drawable.design_ic_help,
        title = question,
        mainAction = stringResource(R.string.now_look),
        detail = task,
        answers = answers
    )

    is Decision.Late -> WorkplaceDecision(
        key = id,
        tone = SoftColour.Sky,
        label = pluralStringResource(R.plurals.now_days_late, days, numberText(days)),
        icon = DesignR.drawable.design_ic_schedule,
        title = title,
        mainAction = stringResource(R.string.now_ask, person.name),
        detail = stringResource(R.string.now_person_and_project, person.name, project),
        otherAction = stringResource(R.string.now_move_to, weekdayText(nextDay))
    )

    is Decision.Hours -> WorkplaceDecision(
        key = id,
        tone = SoftColour.Lilac,
        label = stringResource(R.string.now_before, weekdayText(sendBefore)),
        icon = DesignR.drawable.design_ic_schedule,
        title = stringResource(R.string.now_hours_title),
        mainAction = stringResource(R.string.now_send, durationText(days.sumOf { it.minutes })),
        otherAction = stringResource(R.string.now_open)
    )
}

private fun Decision.action(choice: WorkplaceDecisionChoice): NowAction = when (choice) {
    WorkplaceDecisionChoice.Later -> NowAction.PutOff(id)

    WorkplaceDecisionChoice.Open -> NowAction.OpenDecision(id)

    is WorkplaceDecisionChoice.Answer -> NowAction.Answer(id, choice.index)

    WorkplaceDecisionChoice.Main -> when (this) {
        is Decision.Ready -> NowAction.Approve(id)
        is Decision.Question -> NowAction.OpenDecision(id)
        is Decision.Late -> NowAction.AskLate(id)
        is Decision.Hours -> NowAction.SendHours(id)
    }

    WorkplaceDecisionChoice.Other -> when (this) {
        is Decision.Ready -> NowAction.SendBack(id)
        is Decision.Late -> NowAction.MoveLate(id, nextDay)
        is Decision.Question, is Decision.Hours -> NowAction.OpenDecision(id)
    }
}

@Composable
private fun DecisionPicture(decision: Decision) {
    when (decision) {
        is Decision.Ready -> WorkplaceFace(decision.agent, size = Sizes.faceLarge)
        is Decision.Question -> WorkplaceFace(decision.agent, size = Sizes.count)
        is Decision.Late -> WorkplaceFace(decision.person, size = Sizes.faceLarge)
        is Decision.Hours -> Unit
    }
}

/** The first words of a finished text, as a sheet of paper laid down by hand. */
@Composable
private fun Draft(ready: Decision.Ready) {
    val version = numberText(ready.version)
    Surface(
        modifier = Modifier
            .widthIn(max = Sizes.document)
            .rotate(if (LocalDensity.current.fontScale >= LARGE_TEXT) 0f else PAPER_TILT),
        shape = RoundedCornerShape(Corners.menu),
        color = WorkplaceTheme.colours.raised,
        contentColor = WorkplaceTheme.colours.text,
        shadowElevation = Spacing.tiny
    ) {
        Column(Modifier.padding(Spacing.large), verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
            ready.preview.forEach { words ->
                Text(
                    text = words,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMediumEmphasized
                        .copy(textDirection = TextDirection.ContentOrLtr)
                )
            }
            Text(
                text = if (ready.size == null) {
                    stringResource(R.string.now_version, version)
                } else {
                    stringResource(R.string.now_version_with, version, ready.size)
                },
                color = WorkplaceTheme.colours.textQuiet,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private const val PAPER_TILT = -2.5f
