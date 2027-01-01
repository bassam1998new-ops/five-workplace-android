package space.thefive.workplace

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.net.toUri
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
import org.robolectric.shadows.ShadowNetworkCapabilities
import space.thefive.workplace.core.shell.ItemKind
import space.thefive.workplace.core.shell.R as ShellR
import space.thefive.workplace.core.shell.Tab
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertControlsAreLargeAndNamed
import space.thefive.workplace.core.testing.assertNoTextIsCut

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
    fun `a tab whose data the app cannot load yet says so and offers nothing to press`() = inApp {
        Tab.entries.forEach { tab ->
            tab(tab).performClick()
            heading(tab.label).assertIsDisplayed()
            assertComingSoon(controls = Tab.entries.map { context.getString(it.label) })
        }
    }

    @Test
    fun `a link of every kind opens its place, and back leads to the first page of its tab`() = inApp { app ->
        val titles = mapOf(
            ItemKind.Chat to R.string.item_chat,
            ItemKind.Task to R.string.item_task,
            ItemKind.Project to R.string.item_project,
            ItemKind.Report to R.string.item_report,
            ItemKind.Person to R.string.item_person,
            ItemKind.Room to R.string.item_room,
            ItemKind.Agent to R.string.item_agent
        )
        assertThat(titles.keys).containsExactlyElementsIn(ItemKind.entries)
        titles.forEach { (kind, title) ->
            open(Link.Item(kind.word, ID).intent(context), app)
            heading(title).assertIsDisplayed()
            assertComingSoon(controls = listOf(context.getString(ShellR.string.shell_back)))
            back(app)
            tab(kind.tab).assertIsSelected()
        }
    }

    @Test
    fun `a web link opens its place, and back leads to the first page of its tab`() = inApp { app ->
        open(Link.Web("https://workplace.thefive.space/task/$ID").intent(context), app)
        heading(R.string.item_task).assertIsDisplayed()
        back(app)
        tab(Tab.Work).assertIsSelected()
    }

    @Test
    fun `the phone offers the app for item links only`() {
        val site = "https://workplace.thefive.space"
        fun opensHere(path: String): Boolean {
            val link = Intent(Intent.ACTION_VIEW, "$site$path".toUri()).setPackage(context.packageName)
            return context.packageManager.queryIntentActivities(link, 0).isNotEmpty()
        }
        ItemKind.entries.forEach { assertThat(opensHere("/${it.word}/$ID")).isTrue() }
        listOf("/", "/chat", "/signin", "/invite/$ID", "/prices").forEach { assertThat(opensHere(it)).isFalse() }
    }

    @Test
    fun `an unknown or strange link shows page not found and leads cleanly back to Now`() = inApp { app ->
        val broken = listOf(
            Link.Item("poll", ID).intent(context),
            Link.Item("task", "42").intent(context),
            Link.Item(null, null).intent(context),
            Link.Web(null).intent(context),
            Link.Web("http://workplace.thefive.space/task/$ID").intent(context),
            Link.Web("https://evil.example/task/$ID").intent(context),
            Link.Web("https://workplace.thefive.space/api/workplace/v1/health").intent(context)
        )
        broken.forEach { intent ->
            open(intent, app)
            compose.onNodeWithText(context.getString(ShellR.string.shell_not_found_title)).assertIsDisplayed()
            assertPageIsReadable()
            back(app)
            tab(Tab.Now).assertIsSelected()
        }
    }

    @Test
    fun `page not found buttons lead to search and back to home`() = inApp { app ->
        open(Link.Web("https://workplace.thefive.space/missing").intent(context), app)
        compose.onNodeWithText(context.getString(ShellR.string.shell_search)).performClick()
        heading(R.string.item_search).assertIsDisplayed()
        back(app)
        compose.onNodeWithText(context.getString(ShellR.string.shell_go_home)).performClick()
        tab(Tab.Now).assertIsSelected()
    }

    @Test
    fun `starts from a link once, and not again from the recent apps`() {
        val link = Link.Item(ItemKind.Task.word, ID).intent(context)
        ActivityScenario.launch<MainActivity>(link).use { app ->
            heading(R.string.item_task).assertIsDisplayed()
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
            val sign = context.getString(ShellR.string.shell_offline)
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

    private fun open(intent: Intent, app: ActivityScenario<MainActivity>) {
        app.onActivity { InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, intent) }
        compose.waitForIdle()
    }

    private fun back(app: ActivityScenario<MainActivity>) {
        app.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /** Nothing on the page can be pressed but [controls], so there is no way to a page without data. */
    private fun assertComingSoon(controls: List<String>) {
        compose.onNodeWithText(context.getString(ShellR.string.shell_coming_soon)).assertIsDisplayed()
        val names = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().map { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.single()
                ?: node.config[SemanticsProperties.Text].single().text
        }
        assertThat(names).containsExactlyElementsIn(controls)
        assertPageIsReadable()
    }

    private fun assertPageIsReadable() {
        compose.assertNoTextIsCut()
        compose.assertControlsAreLargeAndNamed()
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
