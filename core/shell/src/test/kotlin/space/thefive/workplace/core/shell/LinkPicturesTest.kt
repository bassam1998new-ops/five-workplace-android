package space.thefive.workplace.core.shell

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertControlsAreLargeAndNamed
import space.thefive.workplace.core.testing.assertNoTextIsCut

@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
class LinkPicturesTest(private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    private val arabic = look.language == "ar"

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look)).around(compose)

    @Test
    fun `11_3 pick open with`() = draw("link-11-3-pick") {
        Box(Modifier.fillMaxSize()) {
            ComingSoonPage(sample("Now", "الآن"))
            OpenWithSheet(
                open = true,
                options = listOf(
                    OpenWithOption("Workplace", isWorkplace = true),
                    OpenWithOption(sample("Chrome", "Chrome"))
                ),
                selectedIndex = 0,
                onSelect = {},
                onJustOnce = {},
                onAlways = {},
                onClose = {}
            )
        }
    }

    @Test
    fun `11_3 on always open here`() = draw("link-11-3-on") {
        Box(Modifier.fillMaxSize()) {
            WorkplaceShell(rememberNavigator(), offline = false) {
                ComingSoonPage(sample("Now", "الآن"))
            }
            LinksOpenHereBanner(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = Spacing.medium, vertical = Spacing.small)
            )
        }
    }

    @Test
    fun `11_3 set in settings`() = draw("link-11-3-set") {
        ThisPhoneLinksPage(
            openLinksInApp = true,
            onOpenLinksInAppChange = {},
            onTurnOn = {},
            onBack = {}
        )
    }

    @Test
    fun `11_3 off not allowed yet`() = draw("link-11-3-off") {
        ThisPhoneLinksPage(
            openLinksInApp = false,
            onOpenLinksInAppChange = {},
            onTurnOn = {},
            onBack = {}
        )
    }

    @Test
    fun `11_3 other link for another company`() = draw("link-11-3-other") {
        Box(Modifier.fillMaxSize()) {
            ComingSoonPage(sample("Now", "الآن"))
            OtherCompanyLinkDialog(
                companyName = sample("Blue Harbor", "بلو هاربور"),
                onStayHere = {},
                onSwitchCompany = {}
            )
        }
    }

    @Test
    fun `3_3 gone page not found`() = draw("link-3-3-gone") {
        PageNotFoundPage(onSearch = {}, onGoHome = {}, onBack = {})
    }

    @Test
    fun `3_3 out signed out`() = draw("link-3-3-out") {
        SignedOutNotFoundPage(onSignIn = {}, onBack = {})
    }

    @Test
    fun `3_3 down workplace is down`() = draw("link-3-3-down") {
        WorkplaceUnavailablePage(
            kind = WorkplaceUnavailableKind.Down,
            onSeeStatus = {},
            onRetry = {},
            nextTrySeconds = 22L,
            lastCheckTime = "9:12",
            onBack = {}
        )
    }

    @Test
    fun `3_3 plan planned work`() = draw("link-3-3-plan") {
        WorkplaceUnavailablePage(
            kind = WorkplaceUnavailableKind.PlannedWork(backAtTime = "9:30"),
            onSeeStatus = {},
            onRetry = {},
            nextTrySeconds = 22L,
            lastCheckTime = "9:12",
            onBack = {}
        )
    }

    private fun draw(name: String, content: @Composable () -> Unit) {
        compose.setContent { WorkplaceTheme(calmMotion = true, content = content) }
        compose.waitForIdle()

        compose.assertNoTextIsCut()
        compose.assertControlsAreLargeAndNamed()
        captureScreenRoboImage("src/test/pictures/$name-${look.name.lowercase()}.png")
    }

    private fun sample(english: String, inArabic: String): String = if (arabic) inArabic else english

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun every(): List<Look> = Look.entries
    }
}
