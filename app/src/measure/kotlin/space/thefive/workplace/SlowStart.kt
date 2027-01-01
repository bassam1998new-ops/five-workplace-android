package space.thefive.workplace

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

private const val TOO_SLOW_MS = 3_000L

internal class SlowStart : ContentProvider() {
    override fun onCreate(): Boolean {
        Thread.sleep(TOO_SLOW_MS)
        return true
    }

    override fun query(uri: Uri, columns: Array<String>?, where: String?, args: Array<String>?, sort: String?): Cursor? =
        null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, where: String?, args: Array<String>?): Int = 0

    override fun update(uri: Uri, values: ContentValues?, where: String?, args: Array<String>?): Int = 0
}
