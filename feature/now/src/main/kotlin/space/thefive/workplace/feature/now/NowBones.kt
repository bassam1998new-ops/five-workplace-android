package space.thefive.workplace.feature.now

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceBone
import space.thefive.workplace.core.design.WorkplaceBones
import space.thefive.workplace.core.design.WorkplaceTheme

/** The places of Now while it loads: what is live, what needs the person, and two things of today. */
@Composable
internal fun NowBones(modifier: Modifier = Modifier) {
    WorkplaceBones(modifier.padding(horizontal = Spacing.large)) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            Card(Corners.track, Modifier.height(Sizes.live)) {
                WorkplaceBone(Modifier.size(Sizes.timeColumn, Sizes.faceSmall))
                Lines(listOf(Sizes.count, Sizes.timeColumn))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.large),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WorkplaceBone(Modifier.size(Sizes.picture, Sizes.choice))
                repeat(OTHERS) { WorkplaceBone(Modifier.size(Sizes.check), RoundedCornerShape(Corners.tick)) }
            }
            Pile()
            WorkplaceBone(Modifier.size(Sizes.count, Sizes.iconSmall), RoundedCornerShape(Corners.tiny))
            repeat(ROWS) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    Box(Modifier.width(Sizes.timeColumn)) {
                        WorkplaceBone(Modifier.size(Sizes.faceSmall, Sizes.iconTiny))
                    }
                    Card(Corners.menu, Modifier.height(Sizes.count)) {
                        WorkplaceBone(Modifier.size(Sizes.check))
                        Lines(listOf(Sizes.document, Sizes.chart))
                    }
                }
            }
        }
    }
}

/** The pile of decisions: one card, and the edges of two behind it. */
@Composable
private fun Pile() {
    val colours = WorkplaceTheme.colours
    Box(Modifier.padding(bottom = Sizes.deckStep * BEHIND)) {
        for (depth in BEHIND downTo 1) {
            Box(
                Modifier
                    .matchParentSize()
                    .offset(y = Sizes.deckStep * depth)
                    .padding(horizontal = Spacing.medium * depth)
                    .background(
                        lerp(colours.bar, colours.text, SHADE_PER_CARD * depth),
                        RoundedCornerShape(Corners.card)
                    )
            )
        }
        Card(Corners.card, Modifier.height(Sizes.decisionCard), Alignment.Top) {
            Column(
                modifier = Modifier.padding(top = Sizes.choice),
                verticalArrangement = Arrangement.spacedBy(Spacing.window)
            ) {
                WorkplaceBone(Modifier.size(Sizes.document, Sizes.choice), RoundedCornerShape(Corners.tick))
                Lines(listOf(Sizes.picture, Sizes.document, Sizes.chart))
            }
        }
    }
}

@Composable
private fun Card(
    corner: Dp,
    modifier: Modifier = Modifier,
    alignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(WorkplaceTheme.colours.bar, RoundedCornerShape(corner))
            .padding(horizontal = Spacing.large, vertical = Spacing.small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = alignment
    ) { content() }
}

/** Lines of words, each as wide as asked. */
@Composable
private fun Lines(widths: List<Dp>) {
    Column(Modifier.padding(vertical = Spacing.small), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        widths.forEach { WorkplaceBone(Modifier.size(it, Sizes.iconTiny), RoundedCornerShape(Corners.tiny)) }
    }
}

private const val OTHERS = 3
private const val ROWS = 2
private const val BEHIND = 2
private const val SHADE_PER_CARD = 0.06f
