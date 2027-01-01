package space.thefive.workplace.core.shell

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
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
    private var waiting by mutableStateOf(emptyMap<Tab, Int>())
    private val did = mutableListOf<String>()

    @Test
    fun `a tab keeps its page and its place while another tab is open`() {
        show()
        press("Chat")
        compose.onNodeWithTag("list").performScrollToNode(hasText("Chat line 60"))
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
    fun `the bar shows the title of a page once its large title has scrolled away`() {
        show()
        go { open(TASK) }
        compose.onNode(hasText("Page of Task") and isHeading()).assertIsDisplayed()
        compose.onNode(hasText("Task") and isHeading()).assertDoesNotExist()
        assertThat(navigator.page).isEqualTo(TASK)
    }

    @Test
    fun `pulling the list down asks for the page again`() {
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                TabPage("Chat") { padding ->
                    PageList(padding, Modifier.testTag("list"), refresh = PageRefresh(false) { did += "refresh" }) {
                        items(LINES) { Text("Line $it") }
                    }
                }
            }
        }
        compose.onNodeWithTag("list").performTouchInput { swipeDown(startY = height / 3f) }

        assertThat(did).containsExactly("refresh")
    }

    @Test
    fun `a tab shows how many things wait in it`() {
        waiting = mapOf(Tab.Chat to 3)
        show()

        compose.onNodeWithText("3", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `a page shows its content only when it is there and allowed`() {
        var state by mutableStateOf<PageState<String>>(PageState.Loading)
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                InnerPage("Task", onBack = {}) { padding -> PageContent(state, padding) { text, _ -> Text(text) } }
            }
        }
        compose.onNodeWithContentDescription("Loading").assertIsDisplayed()
        compose.onNode(hasText("Task") and isHeading()).assertIsDisplayed()

        state = PageState.NotAllowed
        compose.onNodeWithText("You don't have access").assertIsDisplayed()

        state = PageState.Problem("The task could not be loaded", onRetry = { did += "retry" })
        compose.onNodeWithText("Try again").performClick()
        assertThat(did).containsExactly("retry")

        state = PageState.Ready("The task")
        compose.onNodeWithText("The task").assertIsDisplayed()
    }

    private fun show() = compose.setContent { Shell() }

    @Composable
    private fun Shell() {
        navigator = rememberNavigator()
        WorkplaceTheme(calmMotion = true) {
            WorkplaceShell(navigator, offline, call = call, timer = timer, waiting = waiting) { TestPage(it) }
        }
    }

    @Composable
    private fun TestPage(page: NavKey) {
        when (page) {
            is HomePage -> TabPage(
                title = "Page ${page.tab}",
                action = MainAction("Do it", DesignR.drawable.design_ic_add) { did += "action" }
            ) { padding ->
                PageList(padding, Modifier.testTag("list")) {
                    items(LINES) { Text("${page.tab} line $it", Modifier.heightIn(min = 48.dp)) }
                }
            }

            is ItemPage -> InnerPage(page.kind.name, onBack = navigator::back) { padding ->
                PageList(padding, Modifier.testTag("list")) {
                    item { PageTitle("Page of ${page.kind}") }
                    items(LINES) { Text("Line $it", Modifier.heightIn(min = 48.dp)) }
                }
            }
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
