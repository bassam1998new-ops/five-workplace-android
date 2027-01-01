package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** What a tag says about its row. */
enum class TagTone { Plain, Good, Waiting, Problem, Strong }

/** One word at the end of a row in a list, such as the state of an invitation. */
@Composable
fun WorkplaceTag(text: String, modifier: Modifier = Modifier, tone: TagTone = TagTone.Plain) {
    val colours = WorkplaceTheme.colours
    val (container, content) = when (tone) {
        TagTone.Plain -> colours.fieldStrong to colours.text
        TagTone.Good -> colours.mint to colours.onSoft
        TagTone.Waiting -> colours.butter to colours.onSoft
        TagTone.Problem -> colours.urgentSoft to colours.onUrgentSoft
        TagTone.Strong -> colours.action to colours.onAction
    }
    Text(
        text = text,
        modifier = modifier
            .background(container, RoundedCornerShape(Corners.small))
            .heightIn(min = Sizes.pill)
            .wrapContentHeight()
            .padding(horizontal = Spacing.tag, vertical = Spacing.hair),
        color = content,
        style = TagStyle
    )
}
