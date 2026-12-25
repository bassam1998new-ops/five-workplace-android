package space.thefive.workplace.core.design

import androidx.compose.animation.core.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon

/** [target] as a shape. A new target grows out of the old one, or replaces it at once in calm motion. */
@Composable
internal fun rememberMorphingShape(target: RoundedPolygon): Shape {
    val calm = WorkplaceTheme.calmMotion
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val progress = remember { Animatable(1f) }
    var morph by remember { mutableStateOf(Morph(target, target)) }
    var end by remember { mutableStateOf(target) }
    LaunchedEffect(target) {
        if (target !== end) {
            progress.snapTo(if (calm) 1f else 0f)
            morph = Morph(end, target)
            end = target
            progress.animateTo(1f, spec)
        }
    }
    return MorphShape(morph, progress.value)
}

/** A step of a [Morph] between two shapes of the unit square, stretched over the box. */
private data class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress)
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}
