package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.PickItem
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.TimeNote
import space.thefive.workplace.core.design.WindowAction
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceDayWindow
import space.thefive.workplace.core.design.WorkplacePhotoGrid
import space.thefive.workplace.core.design.WorkplacePickList
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.WorkplaceTimeWindow
import space.thefive.workplace.core.design.WorkplaceWindow
import space.thefive.workplace.core.design.faceLookFor
import space.thefive.workplace.core.design.numberText

private val today = LocalDate.of(2026, 11, 20)

internal val pickerSamples = listOf(
    pickerSample("pick-day", R.string.design_sample_pick_until) { title, close ->
        WorkplaceDayWindow(title, today, DayOfWeek.SUNDAY, onSet = { close() }, onClose = close)
    },
    pickerSample("pick-day-chosen", R.string.design_sample_pick_ends) { title, close ->
        WorkplaceDayWindow(
            title = title,
            today = today,
            weekStart = DayOfWeek.SUNDAY,
            onSet = { close() },
            onClose = close,
            chosen = today.plusDays(6),
            from = today.plusDays(4)
        )
    },
    pickerSample("pick-time", R.string.design_sample_pick_ends) { title, close ->
        val length = stringResource(R.string.design_sample_pick_length)
        WorkplaceTimeWindow(title, LocalTime.of(13, 0), { close() }, close, note = { TimeNote(length) })
    },
    pickerSample("pick-time-wrong", R.string.design_sample_pick_ends) { title, close ->
        val wrong = stringResource(R.string.design_sample_pick_before)
        WorkplaceTimeWindow(title, LocalTime.of(9, 5), { close() }, close, note = { TimeNote(wrong, wrong = true) })
    },
    pickerSample("pick-list", R.string.design_sample_pick_zone) { title, close ->
        val names = listOf(
            R.string.design_sample_pick_berlin,
            R.string.design_sample_pick_cairo,
            R.string.design_sample_pick_dubai
        ).map { PickItem(stringResource(it)) }
        WorkplaceSheet(open = true, onClose = close, title = title) {
            WorkplacePickList(names, chosen = 1, onPick = { close() }, search = true)
        }
    },
    pickerSample("pick-person", R.string.design_sample_pick_lead) { title, close ->
        WorkplaceSheet(open = true, onClose = close, title = title) {
            WorkplacePickList(
                items = listOf(
                    person(R.string.design_sample_pick_sam, R.string.design_sample_pick_sam_work),
                    person(R.string.design_sample_pick_lee, R.string.design_sample_pick_lee_work)
                ),
                chosen = 1,
                onPick = { close() }
            )
        }
    },
    pickerSample("pick-photo", R.string.design_sample_pick_photos) { title, close ->
        WorkplaceSheet(open = true, onClose = close, title = title) {
            val names = List(5) { stringResource(R.string.design_sample_pick_photo, numberText(it + 1)) }
            WorkplacePhotoGrid(names, onPick = { close() }) {
                Icon(
                    painterResource(R.drawable.design_ic_image),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(Spacing.section),
                    tint = WorkplaceTheme.colours.textQuiet
                )
            }
        }
    },
    pickerSample("window", R.string.design_sample_pick_leave) { title, close ->
        WorkplaceWindow(
            title = title,
            text = stringResource(R.string.design_sample_pick_leave_text),
            other = WindowAction(stringResource(R.string.design_sample_pick_leave_yes), onClick = close),
            main = WindowAction(stringResource(R.string.design_sample_pick_leave_no), onClick = close),
            onClose = close
        )
    }
)

@Composable
private fun person(name: Int, work: Int): PickItem {
    val words = stringResource(name)
    return PickItem(words, stringResource(work), Face(words, faceLookFor(words)))
}

private fun pickerSample(name: String, title: Int, window: @Composable (String, () -> Unit) -> Unit) =
    PartSample(name, opensWindow = true) {
        var open by remember { mutableStateOf(true) }
        val words = stringResource(title)
        Box(Modifier.fillMaxSize()) { WorkplaceButton(words, onClick = { open = true }) }
        if (open) window(words) { open = false }
    }
