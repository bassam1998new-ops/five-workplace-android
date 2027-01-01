package space.thefive.workplace.core.shell

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.WorkplaceSnackbarState
import space.thefive.workplace.core.design.WorkplaceTheme

/** What the person can do when the connection or the version of the app changes. */
@RunWith(RobolectricTestRunner::class)
class ConnectionScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private var offline by mutableStateOf(false)
    private var unsent by mutableStateOf<Unsent?>(null)
    private val did = mutableListOf<Any>()

    private fun showShell() = compose.setContent {
        WorkplaceTheme(calmMotion = true) {
            WorkplaceShell(rememberNavigator(), offline, unsent = unsent) { ComingSoonPage("Now") }
        }
    }

    @Test
    fun `says for a moment that the connection is back`() {
        showShell()
        compose.onNodeWithText("Back online").assertDoesNotExist()
        offline = true
        compose.waitForIdle()
        compose.onNodeWithText("Back online").assertDoesNotExist()

        compose.mainClock.autoAdvance = false
        change { offline = false }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText("Back online").assertIsDisplayed()

        compose.mainClock.advanceTimeBy(4_000)
        compose.onNodeWithText("Back online").assertDoesNotExist()
    }

    @Test
    fun `tells what waits to be sent until it is sent`() {
        unsent = Unsent(1) { did += "see" }
        showShell()
        compose.onNodeWithText("1 change waits to be sent").assertIsDisplayed()
        compose.onNodeWithText("See them").performClick()
        unsent = null
        compose.waitForIdle()

        compose.onNodeWithText("See them").assertDoesNotExist()
        assertThat(did).containsExactly("see")
    }

    @Test
    fun `a page without connection can be tried again, but not twice at once`() {
        var retrying by mutableStateOf(false)
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                OfflinePage(
                    onRetry = {
                        did += "retry"
                        retrying = true
                    },
                    retrying = retrying
                )
            }
        }
        compose.onNodeWithText("Try again").performClick()

        compose.onNodeWithText("Checking…").assertIsNotEnabled()
        assertThat(did).containsExactly("retry")
    }

    @Test
    fun `a new version restarts the app only when asked, and never during a call`() {
        var version by mutableStateOf(NewVersion.AfterCall)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                val messages = remember { WorkplaceSnackbarState() }
                WorkplaceShell(rememberNavigator(), offline = false, messages = messages) { ComingSoonPage("Now") }
                NewVersionMessage(version, messages, onRestart = { did += "restart" })
            }
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText("Update ready. It installs after your call.").assertIsDisplayed()
        compose.onNodeWithText("Restart").assertDoesNotExist()

        change { version = NewVersion.Downloaded }
        compose.mainClock.advanceTimeBy(1_000)
        assertThat(did).isEmpty()
        compose.onNodeWithText("Restart").performClick()
        compose.mainClock.advanceTimeBy(1_000)

        assertThat(did).containsExactly("restart")
    }

    @Test
    fun `each step of an update offers what can be done`() {
        var update by mutableStateOf<AppUpdate?>(AppUpdate.Found("1.3.0", 24, listOf("Calls start faster")))
        compose.setContent { WorkplaceTheme(calmMotion = true) { AppUpdateSheet(update, onAction = { did += it }) } }

        press("Update")
        update = AppUpdate.Downloading(share = 0.4f, megabytes = 24)
        compose.onNodeWithText("40% of 24 MB").assertIsDisplayed()
        press("Hide")
        update = AppUpdate.Failed
        press("Try again")
        update = AppUpdate.NoRoom(megabytes = 80)
        press("Free up room")
        press("Later")
        update = null
        compose.waitForIdle()

        compose.onNodeWithText("Later").assertDoesNotExist()
        assertThat(did).containsExactly(
            AppUpdateAction.Install,
            AppUpdateAction.Close,
            AppUpdateAction.TryAgain,
            AppUpdateAction.FreeUpRoom,
            AppUpdateAction.Close
        ).inOrder()
    }

    /** With the clock held still, a change is only seen once it is told. */
    private fun change(block: () -> Unit) = compose.runOnUiThread {
        block()
        Snapshot.sendApplyNotifications()
    }

    private fun press(text: String) {
        compose.waitForIdle()
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }
}
