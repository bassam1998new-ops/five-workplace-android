package space.thefive.workplace.core.design.samples

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceListItem
import space.thefive.workplace.core.design.WorkplaceTheme

/** A second icon in debug builds only. Night, language and text size follow the phone's settings. */
class PartsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WorkplaceTheme { PartsScreen() } }
    }
}

@Composable
internal fun PartsScreen(modifier: Modifier = Modifier) {
    var openPart by rememberSaveable { mutableStateOf<String?>(null) }
    val part = partSamples.find { it.name == openPart }
    BackHandler(enabled = part != null) { openPart = null }
    Surface(modifier.fillMaxSize(), color = WorkplaceTheme.colours.page) {
        when {
            part == null -> Column(Modifier.verticalScroll(rememberScrollState()).safeDrawingPadding()) {
                partSamples.forEach { WorkplaceListItem(title = it.name, onClick = { openPart = it.name }) }
            }

            part.opensWindow -> part.content()

            else -> Column(
                Modifier.verticalScroll(rememberScrollState()).safeDrawingPadding().padding(Spacing.large)
            ) { part.content() }
        }
    }
}
