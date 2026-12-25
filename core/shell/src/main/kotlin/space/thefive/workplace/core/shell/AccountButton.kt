package space.thefive.workplace.core.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.WorkplaceFace

/** The person's own face in the bar of a tab. It opens their account. */
@Composable
fun AccountButton(face: Face, presence: Presence, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val name = stringResource(R.string.shell_your_account)
    Box(
        modifier = modifier
            .size(Sizes.touch)
            .clip(RoundedCornerShape(Corners.small))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) { WorkplaceFace(face, Modifier.clearAndSetSemantics {}, size = Sizes.buttonSmall, presence = presence) }
}
