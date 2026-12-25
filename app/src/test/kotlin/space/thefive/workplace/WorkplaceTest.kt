package space.thefive.workplace

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import androidx.activity.ComponentDialog
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowNetworkCapabilities
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertControlsAreLargeAndNamed
import space.thefive.workplace.core.testing.assertNoTextIsCut
import space.thefive.workplace.feature.agents.R as AgentsR
import space.thefive.workplace.feature.chat.R as ChatR
import space.thefive.workplace.feature.now.R as NowR
import space.thefive.workplace.feature.office.R as OfficeR
import space.thefive.workplace.feature.work.R as WorkR

/** The whole app as it is installed, in both languages and at the largest text size. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class WorkplaceTest(private val look: Look) {
    private val compose = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look)).around(compose)

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val networks = context.getSystemService(ConnectivityManager::class.java)

    @Test
    fun `opens on Now in the direction of the language`() = inApp { app ->
        tab(Tab.Now).assertIsSelected()
        val direction = if (look.language == "ar") View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        app.onActivity { assertThat(it.resources.configuration.layoutDirection).isEqualTo(direction) }
    }

    @Test
    fun `every tab has one main action, whose sheet closes with back`() = inApp {
        val sheets = mapOf(
            Tab.Now to (NowR.string.now_ask_dina to NowR.string.now_dina),
            Tab.Office to (OfficeR.string.office_book_room to OfficeR.string.office_book_room),
            Tab.Chat to (ChatR.string.chat_new_chat to ChatR.string.chat_new_chat),
            Tab.Agents to (AgentsR.string.agents_give_task to AgentsR.string.agents_give_task)
        )
        sheets.forEach { (tab, words) ->
            val (action, title) = words
            tab(tab).performClick()
            assertPageIsReadable()
            press(action)
            assertSheetThenBack(title)
            tab(tab).assertIsSelected()
        }
    }

    @Test
    fun `New in Work offers four things, each with its own sheet`() = inApp {
        val things = mapOf(
            WorkR.string.work_task to WorkR.string.work_new_task,
            WorkR.string.work_project to WorkR.string.work_new_project,
            WorkR.string.work_event to WorkR.string.work_new_event,
            WorkR.string.work_timer to WorkR.string.work_start_timer
        )
        tab(Tab.Work).performClick()
        things.forEach { (thing, title) ->
            press(WorkR.string.work_new)
            assertPageIsReadable()
            press(thing)
            assertSheetThenBack(title)
        }
    }

    @Test
    fun `a link of every kind opens its page, and back leads to the first page of its tab`() = inApp { app ->
        val titles = mapOf(
            ItemKind.Chat to ChatR.string.chat_chat,
            ItemKind.Task to WorkR.string.work_task,
            ItemKind.Project to WorkR.string.work_project,
            ItemKind.Report to WorkR.string.work_report,
            ItemKind.Person to OfficeR.string.office_person,
            ItemKind.Room to OfficeR.string.office_room,
            ItemKind.Agent to AgentsR.string.agents_agent
        )
        assertThat(titles.keys).containsExactlyElementsIn(ItemKind.entries)
        titles.forEach { (kind, title) ->
            open(Link(kind.word, ID), app)
            heading(title).assertIsDisplayed()
            assertPageIsReadable()
            back(app)
            tab(kind.tab).assertIsSelected()
        }
    }

    @Test
    fun `an unknown link says so and leads back to Now`() = inApp { app ->
        listOf(Link("poll", ID), Link("task", "42"), Link(null, null)).forEach { link ->
            open(link, app)
            compose.onNodeWithText(context.getString(R.string.link_unknown)).assertIsDisplayed()
            assertPageIsReadable()
            back(app)
            tab(Tab.Now).assertIsSelected()
        }
    }

    @Test
    fun `starts from a link once, and not again from the recent apps`() {
        val link = Link(ItemKind.Task.word, ID).intent(context)
        ActivityScenario.launch<MainActivity>(link).use { app ->
            heading(WorkR.string.work_task).assertIsDisplayed()
            back(app)
            app.recreate()
            tab(Tab.Work).assertIsSelected()
        }
        ActivityScenario.launch<MainActivity>(link.addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)).use {
            tab(Tab.Now).assertIsSelected()
        }
    }

    @Test
    fun `the offline sign follows the connection of the phone`() {
        internet(works = true)
        inApp {
            val sign = context.getString(space.thefive.workplace.core.shell.R.string.shell_offline)
            compose.onNodeWithText(sign).assertDoesNotExist()

            internet(works = false)
            compose.onNodeWithText(sign).assertIsDisplayed()
            assertPageIsReadable()

            internet(works = true)
            compose.onNodeWithText(sign).assertDoesNotExist()
        }
    }

    private fun inApp(test: (ActivityScenario<MainActivity>) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use(test)
    }

    private fun internet(works: Boolean) {
        val capabilities = ShadowNetworkCapabilities.newInstance()
        if (works) {
            shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            shadowOf(capabilities).removeCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
        val phone = shadowOf(networks)
        phone.setNetworkCapabilities(networks.activeNetwork, capabilities)
        phone.networkCallbacks.forEach { it.onCapabilitiesChanged(networks.activeNetwork!!, capabilities) }
    }

    private fun open(link: Link, app: ActivityScenario<MainActivity>) {
        app.onActivity { InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, link.intent(it)) }
        compose.waitForIdle()
    }

    private fun back(app: ActivityScenario<MainActivity>) {
        app.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /** A sheet is a window of its own, and the back of the phone goes to the window in front. */
    private fun assertSheetThenBack(@StringRes title: Int) {
        heading(title).assertIsDisplayed()
        assertPageIsReadable()
        compose.runOnIdle {
            (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed()
        }
        compose.waitForIdle()
        heading(title).assertDoesNotExist()
    }

    private fun assertPageIsReadable() {
        compose.assertNoTextIsCut()
        compose.assertControlsAreLargeAndNamed()
    }

    private fun press(@StringRes text: Int) {
        val words = context.getString(text)
        compose.onNode((hasText(words) or hasContentDescription(words)) and hasClickAction()).performClick()
    }

    private fun heading(@StringRes text: Int) = compose.onNode(hasText(context.getString(text)) and isHeading())

    private fun tab(tab: Tab) = compose.onNode(
        hasText(context.getString(tab.label)) and
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    )

    companion object {
        private const val ID = "3f0c9a52-7d1e-4b6a-9c58-0a1b2c3d4e5f"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun every(): List<Look> = listOf(Look.DAY, Look.ARABIC, Look.LARGEST_TEXT, Look.LARGEST_TEXT_ARABIC)
    }
}
