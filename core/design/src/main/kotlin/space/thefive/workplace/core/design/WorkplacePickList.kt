package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import java.text.Normalizer

/** One line of a [WorkplacePickList]. */
@Immutable
data class PickItem(val name: String, val secondLine: String? = null, val face: Face? = null)

/**
 * A list in a [WorkplaceSheet] to pick one from.
 *
 * @param chosen the place of the chosen item in [items], or null.
 * @param search puts a field above a long list, which then shows only what fits the words in it.
 */
@Composable
fun WorkplacePickList(
    items: List<PickItem>,
    chosen: Int?,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    search: Boolean = false
) {
    var words by rememberSaveable { mutableStateOf("") }
    val found = items.withIndex().filter { it.value.name.forSearch().contains(words.trim().forSearch()) }
    Column(modifier.fillMaxWidth()) {
        if (search) {
            WorkplaceTextField(
                text = words,
                onTextChange = { words = it },
                name = stringResource(R.string.design_search),
                modifier = Modifier.padding(start = Spacing.page, end = Spacing.page, bottom = Spacing.small),
                look = FieldLook.Low
            )
        }
        if (found.isEmpty()) NothingFound(words.trim())
        Column(Modifier.padding(horizontal = Spacing.small).selectableGroup()) {
            found.forEach { (place, item) -> PickRow(item, chosen = place == chosen, onPick = { onPick(place) }) }
        }
    }
}

@Composable
private fun PickRow(item: PickItem, chosen: Boolean, onPick: () -> Unit) {
    val colours = WorkplaceTheme.colours
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.field)
            .clip(RoundedCornerShape(Corners.medium))
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onPick)
            .padding(horizontal = Spacing.button, vertical = Spacing.narrow),
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.face != null) FaceArt(item.face, Sizes.facePicked)
        Column(Modifier.weight(1f)) {
            Text(text = item.name, color = colours.text, style = MaterialTheme.typography.titleSmall)
            if (item.secondLine != null) {
                Text(text = item.secondLine, color = colours.textQuiet, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (chosen) {
            Box(
                Modifier.size(Sizes.chip).background(colours.lilac, RoundedCornerShape(Corners.small)),
                Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.design_ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.icon),
                    tint = colours.onSoft
                )
            }
        }
    }
}

@Composable
private fun NothingFound(words: String) {
    Text(
        text = stringResource(R.string.design_nothing_with, words),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.topBar)
            .wrapContentHeight()
            .padding(horizontal = Spacing.page),
        color = WorkplaceTheme.colours.textQuiet,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium
    )
}

/** Without capitals and without the small marks above and below letters, which people leave out when they type. */
private fun String.forSearch(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(marks, "")

private val marks = Regex("\\p{Mn}+")
