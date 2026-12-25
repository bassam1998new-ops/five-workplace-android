package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.Dp

/** Up to three faces overlapping, then how many more there are. */
@Composable
fun WorkplaceFaceStack(faces: List<Face>, modifier: Modifier = Modifier, size: Dp = Sizes.faceSmall) {
    val shown = faces.take(MOST_FACES)
    val more = faces.size - shown.size
    val rest = if (more > 0) pluralStringResource(R.plurals.design_faces_more, more, numberText(more)) else null
    val spoken = (shown.map { it.name } + listOfNotNull(rest))
        .joinToString(stringResource(R.string.design_list_separator))
    Row(
        modifier.clearAndSetSemantics {
            contentDescription = spoken
            role = Role.Image
        },
        horizontalArrangement = Arrangement.spacedBy(-size * OVERLAP),
        verticalAlignment = Alignment.CenterVertically
    ) {
        shown.forEach { FaceArt(it, size) }
        if (more > 0) {
            Box(
                Modifier.size(size).background(SoftColour.Cloud.background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                FaceLetters(
                    stringResource(R.string.design_faces_more_short, numberText(more)),
                    size,
                    SoftColour.Cloud.content
                )
            }
        }
    }
}

private const val MOST_FACES = 3
private const val OVERLAP = 0.25f
