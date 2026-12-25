package space.thefive.workplace.core.shell

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.width
import androidx.navigation3.runtime.NavKey
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.WorkplaceTheme

@RunWith(RobolectricTestRunner::class)
class WorkplaceShellTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navigator: Navigator
    private var offline by mutableStateOf(false)
    private var call by mutableStateOf<RunningCall?>(null)
    private var timer by mutableStateOf<RunningTimer?>(null)
    private val did = mutableListOf<String>()

    @Test
    fun `a tab keeps its page and its place while another tab is open`() {
        show()
        press("Chat")
        compose.onNodeWithText("Chat line 60").performScrollTo()
        press("Office")
        press("Chat")
        compose.onNodeWithText("Chat line 60").assertIsDisplayed()

        go { open(CHAT) }
        press(Tab.Now)
        press(Tab.Chat)
        compose.onNodeWithText("Page of Chat").assertIsDisplayed()
    }

    @Test
    fun `pressing the open tab goes to its first page`() {
        show()
        go { open(CHAT) }
        go { openTab(Tab.Now) }

        assertThat(navigator.page).isEqualTo(HomePage(Tab.Now))
        tabNamed("Now").assertIsSelected()
    }

    @Test
    fun `back goes through the pages of the tab, then to Now, then out of the app`() {
        show()
        press("Work")
        go { open(TASK) }
        go { open(PROJECT) }

        val pages = List(4) {
            back()
            navigator.page
        }

        assertThat(pages)
            .containsExactly(TASK, HomePage(Tab.Work), HomePage(Tab.Now), HomePage(Tab.Now))
            .inOrder()
        assertThat(compose.activity.isFinishing).isTrue()
    }

    @Test
    fun `the back button of a page goes back`() {
        show()
        go { open(TASK) }
        compose.onNodeWithContentDescription("Back").performClick()

        assertThat(navigator.page).isEqualTo(HomePage(Tab.Now))
    }

    @Test
    fun `a link opens in its own tab, right above the first page`() {
        show()
        go { openTab(Tab.Work) }
        go { open(PROJECT) }
        go { openTab(Tab.Chat) }

        go { openLink("task", TASK.id) }
        assertThat(navigator.page).isEqualTo(TASK)
        back()
        assertThat(navigator.page).isEqualTo(HomePage(Tab.Work))
    }

    @Test
    fun `opening the page that is open does not stack it twice`() {
        show()
        go { open(TASK) }
        go { open(TASK) }
        back()

        assertThat(navigator.page).isEqualTo(HomePage(Tab.Now))
    }

    @Test
    fun `opens again where the person left it`() {
        val phone = StateRestorationTester(compose)
        phone.setContent { Shell() }
        go { openTab(Tab.Work) }
        go { open(TASK) }

        phone.emulateSavedInstanceStateRestore()

        assertThat(navigator.tab).isEqualTo(Tab.Work)
        assertThat(navigator.page).isEqualTo(TASK)
        back()
        assertThat(navigator.page).isEqualTo(HomePage(Tab.Work))
    }

    @Test
    fun `the offline sign comes and goes with the connection, also on a page inside a tab`() {
        show()
        compose.onNodeWithText("Offline").assertDoesNotExist()

        offline = true
        compose.onNodeWithText("Offline").assertIsDisplayed()
        go { open(TASK) }
        compose.onNodeWithText("Offline").assertIsDisplayed()

        offline = false
        compose.onNodeWithText("Offline").assertDoesNotExist()
    }

    @Test
    fun `a call comes before a timer, and the timer shows again after it`() {
        show()
        timer =
            RunningTimer("Quarterly plan", 754, false, { did += "paused $it" }, { did += "open" }, { did += "stop" })
        compose.onNodeWithText("12:34").assertIsDisplayed()

        call = RunningCall("Design call", 61, true, { did += "microphone $it" }, { did += "call" }, { did += "leave" })
        compose.onNodeWithText("Quarterly plan").assertDoesNotExist()
        compose.onNodeWithText("Design call").performClick()
        compose.onNodeWithContentDescription("Microphone").performClick()
        compose.onNodeWithContentDescription("Leave the call").performClick()

        call = null
        compose.onNodeWithText("Quarterly plan").performClick()
        compose.onNodeWithContentDescription("Pause the timer").performClick()
        compose.onNodeWithContentDescription("Stop the timer").performClick()

        assertThat(did)
            .containsExactly("call", "microphone false", "leave", "open", "paused true", "stop")
            .inOrder()
    }

    @Test
    fun `the main action keeps its name when scrolling shrinks it to its icon`() {
        show()
        val button = compose.onNodeWithContentDescription("Do it")
        val wide = button.getUnclippedBoundsInRoot().width
        compose.onNodeWithTag("list").performTouchInput { swipeUp() }

        assertThat(button.getUnclippedBoundsInRoot().width).isLessThan(wide)
        button.performClick()
        assertThat(did).containsExactly("action")
    }

    @Test
    fun `a problem takes the place of the page and can be tried again`() {
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                InnerPage(
                    title = "Task",
                    onBack = {},
                    problem = PageProblem("The task could not be loaded", onRetry = { did += "retry" })
                ) { Text("The task") }
            }
        }

        compose.onNodeWithText("The task").assertDoesNotExist()
        compose.onNodeWithText("Try again").performClick()
        assertThat(did).containsExactly("retry")
    }

    private fun show() = compose.setContent { Shell() }

    @Composable
    private fun Shell() {
        navigator = rememberNavigator()
        WorkplaceTheme(calmMotion = true) {
            WorkplaceShell(navigator, offline, call = call, timer = timer) { TestPage(it) }
        }
    }

    @Composable
    private fun TestPage(page: NavKey) {
        when (page) {
            is HomePage -> TabPage(
                tab = page.tab,
                action = MainAction("Do it", DesignR.drawable.design_ic_add, { did += "action" })
            ) { padding ->
                Column(
                    Modifier.testTag("list").fillMaxSize().verticalScroll(rememberScrollState()).padding(padding)
                ) { repeat(LINES) { Text("${page.tab} line $it") } }
            }

            is ItemPage -> InnerPage(page.kind.name, onBack = navigator::back) { Text("Page of ${page.kind}") }
        }
    }

    private fun tabNamed(name: String) =
        compose.onNode(hasText(name) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

    private fun press(name: String) {
        tabNamed(name).performClick()
    }

    /** From a page inside a tab, where the tabs are hidden. */
    private fun press(tab: Tab) = go { openTab(tab) }

    private fun go(move: Navigator.() -> Unit) {
        compose.runOnIdle { navigator.move() }
        compose.waitForIdle()
    }

    private fun back() {
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private companion object {
        const val LINES = 80
        const val ID = "3f0c9a52-7d1e-4b6a-9c58-0a1b2c3d4e5f"
        val CHAT = ItemPage(ItemKind.Chat, ID)
        val TASK = ItemPage(ItemKind.Task, ID)
        val PROJECT = ItemPage(ItemKind.Project, ID)
    }
}
