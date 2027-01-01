package space.thefive.workplace

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.withTranslation
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import space.thefive.workplace.core.testing.Look
import space.thefive.workplace.core.testing.PhoneRule

/** What a person sees before the app itself can draw: its icon (11.7) and the screen while it opens (19.1). */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FirstLookPicturesTest(private val look: Look) {
    @get:Rule
    val phone = PhoneRule(look)

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `11_7 app icon`() {
        val icon = checkNotNull(context.getDrawable(R.mipmap.ic_launcher)) as AdaptiveIconDrawable
        icon.toBitmap(ICON_SIZE, ICON_SIZE).assertLooksLike("app-icon-11-7")
    }

    @Test
    fun `19_1 opening screen`() {
        val screen = context.resources.displayMetrics
        val size = (MARK_SIZE_DP * screen.density).toInt()
        val mark = checkNotNull(context.getDrawable(R.drawable.opening_mark)).toBitmap(size, size)
        val picture = createBitmap(screen.widthPixels, screen.heightPixels)
        Canvas(picture).apply {
            drawColor(context.getColor(R.color.window_background))
            withTranslation((width - mark.width) / 2f, (height - mark.height) / 2f) { drawBitmap(mark, 0f, 0f, null) }
        }
        picture.assertLooksLike("opening-19-1")
    }

    private fun Bitmap.assertLooksLike(name: String) =
        captureRoboImage("src/test/pictures/$name-${look.name.lowercase()}.png")

    private companion object {
        const val ICON_SIZE = 264

        /** How wide Android draws a mark without a background of its own. */
        const val MARK_SIZE_DP = 288

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun looks() = listOf(Look.DAY, Look.NIGHT)
    }
}
