package space.thefive.workplace

import android.content.Context
import android.content.Intent

/** What an alert or a widget asks the app to open. */
internal data class Link(val kind: String?, val id: String?) {
    fun intent(context: Context): Intent = Intent(context, MainActivity::class.java)
        .setAction(ACTION)
        .putExtra(KIND, kind)
        .putExtra(ID, id)

    companion object {
        private const val ACTION = "space.thefive.workplace.action.OPEN"
        private const val KIND = "space.thefive.workplace.extra.KIND"
        private const val ID = "space.thefive.workplace.extra.ID"

        /** Null when the app was opened in any other way, or again from the list of recent apps. */
        fun from(intent: Intent): Link? {
            val again = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
            if (again || intent.action != ACTION) return null
            return Link(intent.getStringExtra(KIND), intent.getStringExtra(ID))
        }
    }
}
