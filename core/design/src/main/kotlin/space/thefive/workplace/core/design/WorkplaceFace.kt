package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon

/** The colour a row lies on, for the rim of the presence dot of a face in it. */
internal val LocalBehindFace = compositionLocalOf { Color.Unspecified }

enum class FaceShape { Circle, Square, Cookie4, Cookie6, Cookie7, Cookie9, Clover, Sunny, Arch, Pentagon, Gem }

/** The shape and colour of one face. */
data class FaceLook(val shape: FaceShape, val colour: SoftColour)

/**
 * Who or what a face shows: the [picture], or else the [icon] (rooms), or else the initials of the [name].
 */
@Immutable
data class Face(
    val name: String,
    val look: FaceLook,
    val picture: Painter? = null,
    @param:DrawableRes val icon: Int? = null
)

enum class Presence(@param:StringRes internal val words: Int) {
    Free(R.string.design_presence_free),
    Busy(R.string.design_presence_busy),
    Focusing(R.string.design_presence_focusing),
    Away(R.string.design_presence_away),
    Out(R.string.design_presence_out)
}

/** The same [id] always gets the same look, on every phone. */
fun faceLookFor(id: String): FaceLook {
    val colours = SoftColour.entries - SoftColour.Urgent
    val hash = id.hashCode().mod(FaceShape.entries.size * colours.size)
    return FaceLook(FaceShape.entries[hash % FaceShape.entries.size], colours[hash / FaceShape.entries.size])
}

/**
 * A person, an agent or a room.
 *
 * @param rim the colour behind the face, drawn around the presence dot.
 */
@Composable
fun WorkplaceFace(
    face: Face,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.face,
    presence: Presence? = null,
    rim: Color = LocalBehindFace.current.takeOrElse { WorkplaceTheme.colours.page }
) {
    val spoken = if (presence == null) {
        face.name
    } else {
        stringResource(R.string.design_face_with_presence, face.name, stringResource(presence.words))
    }
    Box(
        modifier
            .size(size)
            .clearAndSetSemantics {
                contentDescription = spoken
                role = Role.Image
            }
    ) {
        FaceArt(face, size)
        if (presence != null) {
            PresenceDot(
                presence = presence,
                rim = rim,
                size = (size * DOT_SHARE).coerceIn(Sizes.dotSmallest, Sizes.dotLargest),
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = DotOverhang, y = DotOverhang)
            )
        }
    }
}

@Composable
internal fun FaceArt(face: Face, size: Dp, modifier: Modifier = Modifier) {
    val shape = rememberMorphingShape(face.look.shape.polygon)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(face.look.colour.background),
        contentAlignment = Alignment.Center
    ) {
        when {
            face.picture != null -> Image(
                painter = face.picture,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            face.icon != null -> Icon(
                painter = painterResource(face.icon),
                contentDescription = null,
                modifier = Modifier.size(size * ICON_SHARE),
                tint = face.look.colour.content
            )

            else -> FaceLetters(initials(face.name), size, face.look.colour.content)
        }
    }
}

/** Letters that grow with the face, not with the phone's text size: the face has a fixed size. */
@Composable
internal fun FaceLetters(letters: String, size: Dp, colour: Color) {
    val textSize = with(LocalDensity.current) { (size * LETTERS_SHARE).toSp() }
    Text(
        text = letters,
        color = colour,
        style = MaterialTheme.typography.titleMedium.copy(fontSize = textSize, lineHeight = textSize)
    )
}

@Composable
private fun PresenceDot(presence: Presence, rim: Color, size: Dp, modifier: Modifier = Modifier) {
    val colour = with(WorkplaceTheme.colours) {
        when (presence) {
            Presence.Free -> good
            Presence.Busy -> urgent
            Presence.Focusing -> focus
            Presence.Away -> butter
            Presence.Out -> fieldStrong
        }
    }
    Box(
        modifier
            .size(size)
            .background(rim, CircleShape)
            .padding(Sizes.dotRim)
            .background(colour, CircleShape)
    )
}

/** The first letter of the first two words, kept apart so Arabic letters do not join into a new word. */
internal fun initials(name: String): String = name
    .split(' ')
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString(NO_JOIN) { it.substring(0, it.offsetByCodePoints(0, 1)).uppercase() }

private val FaceShape.polygon: RoundedPolygon
    get() = when (this) {
        FaceShape.Circle -> MaterialShapes.Circle
        FaceShape.Square -> MaterialShapes.Square
        FaceShape.Cookie4 -> MaterialShapes.Cookie4Sided
        FaceShape.Cookie6 -> MaterialShapes.Cookie6Sided
        FaceShape.Cookie7 -> MaterialShapes.Cookie7Sided
        FaceShape.Cookie9 -> MaterialShapes.Cookie9Sided
        FaceShape.Clover -> MaterialShapes.Clover4Leaf
        FaceShape.Sunny -> MaterialShapes.Sunny
        FaceShape.Arch -> MaterialShapes.Arch
        FaceShape.Pentagon -> MaterialShapes.Pentagon
        FaceShape.Gem -> MaterialShapes.Gem
    }

private const val NO_JOIN = "\u200C"
private const val DOT_SHARE = 0.3f
private const val ICON_SHARE = 0.52f
private const val LETTERS_SHARE = 0.36f
private val DotOverhang = 1.dp
