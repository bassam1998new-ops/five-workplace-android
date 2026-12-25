package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The soft colours behind faces, decision cards and swipe actions. [Urgent] is for actions that take something away. */
enum class SoftColour { Butter, Lilac, Mint, Peach, Sky, Lime, Cloud, Urgent }

internal val SoftColour.background: Color
    @Composable get() = with(WorkplaceTheme.colours) {
        when (this@background) {
            SoftColour.Butter -> butter
            SoftColour.Lilac -> lilac
            SoftColour.Mint -> mint
            SoftColour.Peach -> peach
            SoftColour.Sky -> sky
            SoftColour.Lime -> lime
            SoftColour.Cloud -> cloud
            SoftColour.Urgent -> urgentSoft
        }
    }

internal val SoftColour.content: Color
    @Composable get() = with(WorkplaceTheme.colours) {
        if (this@content == SoftColour.Urgent) onUrgentSoft else onSoft
    }
