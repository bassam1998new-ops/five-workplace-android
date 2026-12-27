package space.thefive.workplace

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** What an alert, widget or web link asks the app to open. */
internal sealed interface Link {
    data class Item(val kind: String?, val id: String?) : Link {
        fun intent(context: Context): Intent = Intent(context, MainActivity::class.java)
            .setAction(ACTION)
            .putExtra(KIND, kind)
            .putExtra(ID, id)
    }

    data class Web(val url: String?) : Link {
        fun intent(context: Context): Intent = Intent(Intent.ACTION_VIEW, url?.toUri())
            .setClass(context, MainActivity::class.java)
    }

    companion object {
        private const val ACTION = "space.thefive.workplace.action.OPEN"
        private const val KIND = "space.thefive.workplace.extra.KIND"
        private const val ID = "space.thefive.workplace.extra.ID"

        /** Null when the app was opened in any other way, or again from the list of recent apps. */
        fun from(intent: Intent): Link? {
            val again = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
            if (again) return null
            return when (intent.action) {
                ACTION -> runCatching { Item(intent.getStringExtra(KIND), intent.getStringExtra(ID)) }
                    .getOrDefault(Item(null, null))

                Intent.ACTION_VIEW -> runCatching { Web(intent.dataString) }
                    .getOrDefault(Web(null))

                else -> null
            }
        }
    }
}
