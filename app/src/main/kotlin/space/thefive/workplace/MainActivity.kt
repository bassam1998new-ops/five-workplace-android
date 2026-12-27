package space.thefive.workplace

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.rememberNavigator

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    internal lateinit var connection: Connection

    private var link by mutableStateOf<Link?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A restored app is already past the link that once started it.
        if (savedInstanceState == null) link = Link.from(intent)
        setContent {
            val navigator = rememberNavigator()
            val offline by connection.offline.collectAsStateWithLifecycle(initialValue = false)
            LaunchedEffect(link) {
                when (val incoming = link) {
                    is Link.Item -> navigator.openLink(incoming.kind, incoming.id)
                    is Link.Web -> navigator.openUrl(incoming.url)
                    null -> Unit
                }
                link = null
            }
            WorkplaceTheme { Workplace(navigator, offline) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        link = Link.from(intent) ?: link
    }
}
