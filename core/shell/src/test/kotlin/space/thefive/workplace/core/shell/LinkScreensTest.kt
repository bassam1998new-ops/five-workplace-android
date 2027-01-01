package space.thefive.workplace.core.shell

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import space.thefive.workplace.core.design.WorkplaceTheme

@RunWith(RobolectricTestRunner::class)
class LinkScreensTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `open with sheet switches choice and reports just once and always`() {
        var selected by mutableIntStateOf(0)
        val taps = mutableListOf<String>()
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                OpenWithSheet(
                    open = true,
                    options = listOf(
                        OpenWithOption("Workplace", isWorkplace = true),
                        OpenWithOption("Chrome")
                    ),
                    selectedIndex = selected,
                    onSelect = {
                        selected = it
                        taps += "select:$it"
                    },
                    onJustOnce = { taps += "once" },
                    onAlways = { taps += "always" },
                    onClose = { taps += "close" }
                )
            }
        }

        compose.onNodeWithText("Workplace").assertIsSelected()
        compose.onNodeWithText("Chrome").performClick()
        compose.onNodeWithText("Chrome").assertIsSelected()
        compose.onNodeWithText("Just once").performClick()
        compose.onNodeWithText("Always").performClick()

        assertThat(taps).containsExactly("select:1", "once", "always").inOrder()
    }

    @Test
    fun `always open here banner shows confirmation text`() {
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                LinksOpenHereBanner()
            }
        }

        compose.onNodeWithText("Workplace links open here now.").assertIsDisplayed()
    }

    @Test
    fun `this phone links page shows warning when off and reports toggle and turn on`() {
        var openInApp by mutableStateOf(false)
        val taps = mutableListOf<String>()
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                ThisPhoneLinksPage(
                    openLinksInApp = openInApp,
                    onOpenLinksInAppChange = {
                        openInApp = it
                        taps += "switch:$it"
                    },
                    onTurnOn = {
                        openInApp = true
                        taps += "turnOn"
                    },
                    onBack = { taps += "back" }
                )
            }
        }

        compose.onNodeWithText("Workplace links open in the browser.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Open links in the app").assertIsOff()
        compose.onNodeWithText("Turn on").performClick()

        compose.onNodeWithText("Workplace links open in the browser.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Open links in the app").assertIsOn().performClick()
        compose.onNodeWithContentDescription("Back").performClick()

        assertThat(taps).containsExactly("turnOn", "switch:false", "back").inOrder()
    }

    @Test
    fun `other company dialog reports stay here and switch company`() {
        val taps = mutableListOf<String>()
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                OtherCompanyLinkDialog(
                    companyName = "Blue Harbor",
                    onStayHere = { taps += "stay" },
                    onSwitchCompany = { taps += "switch" }
                )
            }
        }

        compose.onNodeWithText("This link is for Blue Harbor").assertIsDisplayed()
        compose.onNodeWithText("Stay here").performClick()
        compose.onNodeWithText("Switch company").performClick()

        assertThat(taps).containsExactly("stay", "switch").inOrder()
    }

    @Test
    fun `page not found reports search, go to home and back`() {
        val taps = mutableListOf<String>()
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                PageNotFoundPage(
                    onSearch = { taps += "search" },
                    onGoHome = { taps += "home" },
                    onBack = { taps += "back" }
                )
            }
        }

        compose.onNodeWithText("We can't find this page.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("It may have moved, been deleted, or be private.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Search").performScrollTo().performClick()
        compose.onNodeWithText("Go to Home").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Back").performClick()

        assertThat(taps).containsExactly("search", "home", "back").inOrder()
    }

    @Test
    fun `signed out not found reports sign in and back`() {
        val taps = mutableListOf<String>()
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                SignedOutNotFoundPage(
                    onSignIn = { taps += "signin" },
                    onBack = { taps += "back" }
                )
            }
        }

        compose.onNodeWithText("We can't find this page.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Sign in").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Back").performClick()

        assertThat(taps).containsExactly("signin", "back").inOrder()
    }

    @Test
    fun `workplace down and planned work show countdown and report retry once while busy`() {
        var kind by mutableStateOf<WorkplaceUnavailableKind>(WorkplaceUnavailableKind.Down)
        var retrying by mutableStateOf(false)
        var retries = 0
        var statusOpened = 0
        compose.setContent {
            WorkplaceTheme(calmMotion = true) {
                WorkplaceUnavailablePage(
                    kind = kind,
                    onSeeStatus = { statusOpened++ },
                    onRetry = {
                        retries++
                        retrying = true
                    },
                    nextTrySeconds = 22L,
                    lastCheckTime = "9:12",
                    retrying = retrying
                )
            }
        }

        compose.onNodeWithText("Workplace is not working right now.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("We are on it. Your work is safe.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Next try in 0:22 · last check 9:12").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Try again").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Try again").performScrollTo().assertIsNotEnabled().performClick()
        assertThat(retries).isEqualTo(1)
        compose.onNodeWithText("See the status").performScrollTo().performClick()
        assertThat(statusOpened).isEqualTo(1)

        retrying = false
        kind = WorkplaceUnavailableKind.PlannedWork(backAtTime = "9:30")
        compose.onNodeWithText("Workplace is taking a short break").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Back at about 9:30. Your work is safe.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `web link navigation opens the right tab and back leads cleanly to home`() {
        lateinit var navigator: Navigator
        compose.setContent {
            navigator = rememberNavigator()
            WorkplaceTheme(calmMotion = true) {
                WorkplaceShell(navigator, offline = false) {}
            }
        }

        compose.runOnIdle { navigator.openUrl("https://workplace.thefive.space/task/$ID") }
        assertThat(navigator.tab).isEqualTo(Tab.Work)
        assertThat(navigator.page).isEqualTo(ItemPage(ItemKind.Task, ID))

        compose.runOnIdle { navigator.back() }
        assertThat(navigator.page).isEqualTo(HomePage(Tab.Work))

        compose.runOnIdle { navigator.openUrl("https://evil.example/chat/$ID") }
        assertThat(navigator.tab).isEqualTo(Tab.Now)
        assertThat(navigator.page).isEqualTo(UnknownLinkPage)

        compose.runOnIdle { navigator.goToHome() }
        assertThat(navigator.tab).isEqualTo(Tab.Now)
        assertThat(navigator.page).isEqualTo(HomePage(Tab.Now))
    }

    private companion object {
        const val ID = "3f0c9a52-7d1e-4b6a-9c58-0a1b2c3d4e5f"
    }
}
