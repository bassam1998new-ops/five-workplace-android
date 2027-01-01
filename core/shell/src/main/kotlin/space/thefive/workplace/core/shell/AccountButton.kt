package space.thefive.workplace.core.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceFace

/** The person's own face in the bar of a tab. It opens their account. */
@Composable
fun AccountButton(face: Face, presence: Presence, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FaceButton(stringResource(R.string.shell_your_account), face, onClick, modifier, presence)
}

/** Dina in the bar of Now. It opens the talk with her. */
@Composable
fun DinaButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val name = stringResource(R.string.shell_ask_dina)
    val look = FaceLook(FaceShape.Cookie9, SoftColour.Lilac)
    FaceButton(name, Face(name, look, painterResource(DesignR.drawable.design_dina_face)), onClick, modifier)
}

@Composable
private fun FaceButton(
    name: String,
    face: Face,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    presence: Presence? = null
) {
    Box(
        modifier = modifier
            .size(Sizes.touch)
            .clip(RoundedCornerShape(Corners.small))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) { WorkplaceFace(face, Modifier.clearAndSetSemantics {}, size = Sizes.faceBar, presence = presence) }
}
