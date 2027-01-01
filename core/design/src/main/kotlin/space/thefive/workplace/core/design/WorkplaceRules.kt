package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

/** One thing that must be true of what is written, such as "A number". */
@Immutable
data class WorkplaceRule(val text: String, val met: Boolean)

/** The rules for what is written in the field above; each turns green once it is met. */
@Composable
fun WorkplaceRules(rules: List<WorkplaceRule>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        rules.forEach { Rule(it) }
    }
}

@Composable
private fun Rule(rule: WorkplaceRule) {
    val colours = WorkplaceTheme.colours
    val state = stringResource(if (rule.met) R.string.design_rule_met else R.string.design_rule_not_met)
    val content = if (rule.met) colours.onSoft else colours.text
    Row(
        modifier = Modifier
            .semantics(mergeDescendants = true) { stateDescription = state }
            .background(if (rule.met) colours.mint else colours.fieldStrong, RoundedCornerShape(Corners.small))
            .heightIn(min = Sizes.pill)
            .padding(horizontal = Spacing.tag, vertical = Spacing.hair),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.design_ic_check),
            contentDescription = null,
            modifier = Modifier.size(Sizes.iconTiny).alpha(if (rule.met) 1f else NOT_MET_ALPHA),
            tint = content
        )
        Text(text = rule.text, color = content, style = TagStyle)
    }
}

private const val NOT_MET_ALPHA = 0.25f
