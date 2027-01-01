package space.thefive.workplace.core.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.design.WorkplaceSnackbarState
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertControlsAreLargeAndNamed
import space.thefive.workplace.core.testing.assertNoTextIsCut

/** The pictures of 11.5 "Offline and new version" and 11.8 "App update", in every state. */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
class ConnectionPicturesTest(private val look: Look, private val state: State) {
    private val compose = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look)).around(compose)

    /** One state, named as in the design. */
    class State(val name: String, val content: @Composable () -> Unit) {
        override fun toString() = name
    }

    @Test
    fun `looks like the design`() {
        compose.mainClock.autoAdvance = false
        compose.setContent { WorkplaceTheme(calmMotion = true, content = state.content) }
        compose.mainClock.advanceTimeBy(SETTLED_MS)

        compose.assertNoTextIsCut()
        compose.assertControlsAreLargeAndNamed()
        captureScreenRoboImage("src/test/pictures/$state-${look.name.lowercase()}.png")
    }

    companion object {
        private const val SETTLED_MS = 1_500L
        private val news = listOf("Calls start faster", "Night colours on widgets", "Answer from the lock screen")

        @Composable
        private fun Shell(unsent: Unsent? = null, version: NewVersion? = null, wasOffline: Boolean = false) {
            var offline by remember { mutableStateOf(wasOffline) }
            val messages = remember { WorkplaceSnackbarState() }
            LaunchedEffect(Unit) { offline = false }
            WorkplaceShell(rememberNavigator(), offline, unsent = unsent, messages = messages) {
                ComingSoonPage("Now")
            }
            NewVersionMessage(version, messages, onRestart = {})
        }

        @Composable
        private fun Update(update: AppUpdate) {
            ComingSoonPage("Settings", onBack = {})
            AppUpdateSheet(update, onAction = {})
        }

        private val states = listOf(
            State("connection-off") { OfflinePage(onRetry = {}) },
            State("connection-try") { OfflinePage(onRetry = {}, retrying = true) },
            State("connection-back") { Shell(wasOffline = true) },
            State("connection-save") { Shell(unsent = Unsent(3) {}) },
            State("connection-new") { Shell(version = NewVersion.Available) },
            State("connection-call") { Shell(version = NewVersion.AfterCall) },
            State("update-ready") { Shell(version = NewVersion.Downloaded) },
            State("update-look") { Update(AppUpdate.Looking) },
            State("update-none") { Update(AppUpdate.Newest("1.2.0")) },
            State("update-ask") { Update(AppUpdate.Found("1.3.0", 24, news)) },
            State("update-down") { Update(AppUpdate.Downloading(share = 0.4f, megabytes = 24)) },
            State("update-new") { Update(AppUpdate.Installed("1.3.0", news)) },
            State("update-fail") { Update(AppUpdate.Failed) },
            State("update-room") { Update(AppUpdate.NoRoom(megabytes = 80)) },
            State("update-off") { Update(AppUpdate.Offline) },
            State("update-old") { UpdateNeededPage(share = null, onUpdate = {}) },
            State("update-run") { UpdateNeededPage(share = 0.46f, onUpdate = {}) }
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun every(): List<Array<Any>> = Look.entries.flatMap { look -> states.map { arrayOf(look, it) } }
    }
}
