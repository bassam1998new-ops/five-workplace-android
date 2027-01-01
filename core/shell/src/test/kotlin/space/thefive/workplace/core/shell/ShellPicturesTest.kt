package space.thefive.workplace.core.shell

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.StackAction
import space.thefive.workplace.core.design.WorkplaceActionStack
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule
import space.thefive.workplace.core.testing.assertControlsAreLargeAndNamed
import space.thefive.workplace.core.testing.assertNoTextIsCut

@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
class ShellPicturesTest(private val look: Look) {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    private val arabic = look.language == "ar"

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(PhoneRule(look)).around(compose)

    @Test
    fun `a tab with a call, offline`() = draw("tab") {
        WorkplaceShell(rememberNavigator(), offline = true, call = call(), waiting = mapOf(Tab.Chat to 4)) {
            TabPage(sample("Work", "العمل"), action = action()) {}
        }
    }

    @Test
    fun `a tab with a timer and a problem`() = draw("problem") {
        val problem = PageState.Problem(sample("The list could not be loaded", "تعذر تحميل القائمة"), onRetry = {})
        WorkplaceShell(rememberNavigator(), offline = false, timer = timer()) {
            TabPage(sample("Work", "العمل")) { padding -> PageContent(problem, padding) { _, _ -> } }
        }
    }

    @Test
    fun `a page inside a tab`() = draw("inner") {
        InnerPage(sample("Project", "المشروع"), onBack = {}) { padding ->
            PageList(padding) { item { PageTitle(sample("Winter collection", "مجموعة الشتاء")) } }
        }
    }

    @Test
    fun `a page the person may not see`() = draw("no-access") {
        InnerPage(sample("Project", "المشروع"), onBack = {}) { padding ->
            PageContent(PageState.NotAllowed, padding) { _, _ -> }
        }
    }

    @Test
    fun `a page that cannot be loaded yet`() = draw("coming-soon") { ComingSoonPage(sample("Work", "العمل")) }

    @Test
    fun `the choices of a main action`() = draw("choices") {
        TabPage(
            title = sample("Work", "العمل"),
            action = action(),
            dimmed = true,
            menu = {
                WorkplaceActionStack(
                    open = true,
                    onClose = {},
                    actions = listOf(
                        StackAction(sample("Task", "مهمة"), DesignR.drawable.design_ic_add_task, SoftColour.Lilac) {},
                        StackAction(sample("Timer", "مؤقت"), DesignR.drawable.design_ic_timer, SoftColour.Peach) {}
                    )
                )
            }
        ) {}
    }

    private fun action() = MainAction(sample("New", "جديد"), DesignR.drawable.design_ic_add) {}

    private fun draw(name: String, content: @Composable () -> Unit) {
        compose.setContent { WorkplaceTheme(calmMotion = true, content = content) }
        compose.waitForIdle()

        compose.assertNoTextIsCut()
        compose.assertControlsAreLargeAndNamed()
        captureScreenRoboImage("src/test/pictures/$name-${look.name.lowercase()}.png")
    }

    private fun call() = RunningCall(sample("Weekly design call", "مكالمة التصميم الأسبوعية"), 754, true, {}, {}, {})

    private fun timer() = RunningTimer(sample("Quarterly plan", "الخطة الفصلية"), 3725, false, {}, {}, {})

    private fun sample(english: String, inArabic: String): String = if (arabic) inArabic else english

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun every(): List<Look> = Look.entries
    }
}
