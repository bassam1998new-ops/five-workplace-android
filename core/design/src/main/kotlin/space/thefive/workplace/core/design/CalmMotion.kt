package space.thefive.workplace.core.design

import android.content.ContentResolver
import android.database.ContentObserver
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

internal val LocalCalmMotion = staticCompositionLocalOf { false }

/** True while "Remove animations" is on in the phone's settings; follows the setting while the app is open. */
@Composable
internal fun rememberCalmMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var calm by remember(resolver) { mutableStateOf(resolver.animationsAreOff()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                calm = resolver.animationsAreOff()
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return calm
}

private fun ContentResolver.animationsAreOff(): Boolean =
    Settings.Global.getFloat(this, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
