package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics

/** The soft colour of a card. */
enum class WorkplaceTone { Lilac, Butter, Mint, Peach, Sky, Lime, Cloud }

internal fun WorkplaceColours.soft(tone: WorkplaceTone): Color = when (tone) {
    WorkplaceTone.Lilac -> lilac
    WorkplaceTone.Butter -> butter
    WorkplaceTone.Mint -> mint
    WorkplaceTone.Peach -> peach
    WorkplaceTone.Sky -> sky
    WorkplaceTone.Lime -> lime
    WorkplaceTone.Cloud -> cloud
}

/**
 * One thing that waits for a person's answer.
 *
 * @param key stays the same while the decision is the same, also when it moves in the list.
 * @param mainAction what dragging the card towards the end does, and the name of the main button.
 * @param otherAction the second button beside the main one.
 * @param answers when not empty, these are the buttons, one under another, and [mainAction] is only the drag.
 */
@Immutable
data class WorkplaceDecision(
    val key: String,
    val tone: WorkplaceTone,
    val label: String,
    @param:DrawableRes val icon: Int,
    val title: String,
    val mainAction: String,
    val detail: String? = null,
    val otherAction: String? = null,
    val answers: List<String> = emptyList()
)

sealed interface WorkplaceDecisionChoice {
    data object Main : WorkplaceDecisionChoice

    data object Other : WorkplaceDecisionChoice

    /** Put off for now: a drag towards the start. */
    data object Later : WorkplaceDecisionChoice

    data class Answer(val index: Int) : WorkplaceDecisionChoice
}

private const val LONG_TITLE = 46
private const val LARGE_FONT_SCALE = 1.3f

/** A decision on its soft card. It is as tall as its words need. */
@Composable
fun WorkplaceDecisionCard(
    decision: WorkplaceDecision,
    onChoose: (WorkplaceDecisionChoice) -> Unit,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {}
) {
    DecisionCardFace(decision, onChoose, contentAlpha = { 1f }, modifier, picture, content)
}

/** [contentAlpha] fades what is on the card while its colour stays, as a card comes to the front of the pile. */
@Composable
internal fun DecisionCardFace(
    decision: WorkplaceDecision,
    onChoose: (WorkplaceDecisionChoice) -> Unit,
    contentAlpha: () -> Float,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {}
) {
    val colours = WorkplaceTheme.colours
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.card),
        color = colours.soft(decision.tone),
        contentColor = colours.onSoft
    ) {
        Column(
            modifier = Modifier
                .graphicsLayer { alpha = contentAlpha() }
                .heightIn(min = Sizes.decisionCard)
                .padding(Spacing.large),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                Words(decision, onChoose)
                ContentBesidePicture(picture, content)
            }
            Box(Modifier.padding(top = Spacing.medium)) {
                if (decision.answers.isEmpty()) {
                    MainAndOther(decision, onChoose)
                } else {
                    Answers(decision.answers, onChoose)
                }
            }
        }
    }
}

/** The label, title and detail are read as one, and carry the two drags as TalkBack actions. */
@Composable
private fun Words(decision: WorkplaceDecision, onChoose: (WorkplaceDecisionChoice) -> Unit) {
    val later = stringResource(R.string.design_controls_later)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                customActions = listOf(
                    CustomAccessibilityAction(decision.mainAction) {
                        onChoose(WorkplaceDecisionChoice.Main)
                        true
                    },
                    CustomAccessibilityAction(later) {
                        onChoose(WorkplaceDecisionChoice.Later)
                        true
                    }
                )
            },
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Label(decision.label, decision.icon)
        Text(
            text = decision.title,
            modifier = Modifier.padding(horizontal = Spacing.tiny),
            style = if (decision.title.length > LONG_TITLE) {
                MaterialTheme.typography.headlineMediumEmphasized
            } else {
                MaterialTheme.typography.displaySmallEmphasized
            }
        )
        if (decision.detail != null) {
            Text(
                text = decision.detail,
                modifier = Modifier.padding(horizontal = Spacing.tiny),
                color = WorkplaceTheme.colours.onSoftQuiet,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun Label(text: String, @DrawableRes icon: Int) {
    Row(
        modifier = Modifier
            .background(WorkplaceTheme.colours.veil, RoundedCornerShape(Corners.medium))
            .padding(start = Spacing.small, end = Spacing.medium, top = Spacing.tiny, bottom = Spacing.tiny),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.iconTiny))
        Text(text = text, style = MaterialTheme.typography.labelMedium)
    }
}

/** The picture sits beside the content, and under it when large text needs the whole width. */
@Composable
private fun ContentBesidePicture(picture: (@Composable () -> Unit)?, content: @Composable () -> Unit) {
    if (picture == null) {
        content()
    } else if (LocalDensity.current.fontScale > LARGE_FONT_SCALE) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            content()
            Box(Modifier.align(Alignment.End)) { picture() }
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            Box(Modifier.weight(1f)) { content() }
            Box(Modifier.align(Alignment.Bottom)) { picture() }
        }
    }
}

@Composable
private fun MainAndOther(decision: WorkplaceDecision, onChoose: (WorkplaceDecisionChoice) -> Unit) {
    val main = @Composable { modifier: Modifier ->
        WorkplaceButton(
            text = decision.mainAction,
            onClick = { onChoose(WorkplaceDecisionChoice.Main) },
            modifier = modifier,
            size = WorkplaceButtonSize.Large
        )
    }
    val otherAction = decision.otherAction
    if (otherAction == null) {
        main(Modifier.fillMaxWidth())
        return
    }
    val other = @Composable { modifier: Modifier ->
        WorkplaceButton(
            text = otherAction,
            onClick = { onChoose(WorkplaceDecisionChoice.Other) },
            modifier = modifier,
            kind = WorkplaceButtonKind.OnSoft,
            size = WorkplaceButtonSize.Large
        )
    }
    val word = widestWordWidth(listOf(otherAction, decision.mainAction), MaterialTheme.typography.labelLarge)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (word + Spacing.page * 2 <= (maxWidth - Spacing.small) / 2) {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                other(Modifier.weight(1f).fillMaxHeight())
                main(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
                other(Modifier.fillMaxWidth())
                main(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Answers(answers: List<String>, onChoose: (WorkplaceDecisionChoice) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
        answers.forEachIndexed { index, answer ->
            WorkplaceButton(
                text = answer,
                onClick = { onChoose(WorkplaceDecisionChoice.Answer(index)) },
                modifier = Modifier.fillMaxWidth(),
                kind = if (index == 0) WorkplaceButtonKind.Main else WorkplaceButtonKind.OnSoft
            )
        }
    }
}
