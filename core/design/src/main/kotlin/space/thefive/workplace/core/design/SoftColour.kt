package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The soft colours behind faces, decision cards and swipe actions. [Urgent] is for actions that take something away. */
enum class SoftColour { Butter, Lilac, Mint, Peach, Sky, Lime, Cloud, Urgent }

val SoftColour.background: Color
    @Composable get() = of(WorkplaceTheme.colours)

/** The same colour for drawing, where nothing can be composed. */
fun SoftColour.of(colours: WorkplaceColours): Color = when (this) {
    SoftColour.Butter -> colours.butter
    SoftColour.Lilac -> colours.lilac
    SoftColour.Mint -> colours.mint
    SoftColour.Peach -> colours.peach
    SoftColour.Sky -> colours.sky
    SoftColour.Lime -> colours.lime
    SoftColour.Cloud -> colours.cloud
    SoftColour.Urgent -> colours.urgentSoft
}

val SoftColour.content: Color
    @Composable get() = with(WorkplaceTheme.colours) {
        if (this@content == SoftColour.Urgent) onUrgentSoft else onSoft
    }
