package space.thefive.workplace.core.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate

/** Pick one day. Nothing is chosen until the person presses Set. Days before [from] are off. */
@Composable
fun WorkplaceDayWindow(
    title: String,
    today: LocalDate,
    weekStart: DayOfWeek,
    onSet: (LocalDate) -> Unit,
    onClose: () -> Unit,
    chosen: LocalDate? = null,
    from: LocalDate = today
) {
    var picked by rememberSaveable { mutableStateOf(chosen) }
    WorkplaceWindow(
        title = title,
        text = picked?.let { fullDateText(it) } ?: stringResource(R.string.design_pick_a_day),
        other = WindowAction(stringResource(R.string.design_cancel), onClick = onClose),
        main = WindowAction(stringResource(R.string.design_set), enabled = picked != null) { picked?.let(onSet) },
        onClose = onClose
    ) {
        WorkplaceMonth(today = today, weekStart = weekStart, onChoose = { picked = it }, chosen = picked, from = from)
    }
}
