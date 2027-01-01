package space.thefive.workplace.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Photos in a [WorkplaceSheet] to pick one from, three to a row.
 *
 * @param names what TalkBack says for each photo; there are as many photos as names.
 * @param photo draws the photo at a place and fills the room it gets.
 */
@Composable
fun WorkplacePhotoGrid(
    names: List<String>,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    photo: @Composable (Int) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.page),
        verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
    ) {
        names.indices.chunked(IN_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.tiny)) {
                row.forEach { place ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(cornersOf(place, names.size))
                            .background(WorkplaceTheme.colours.field)
                            .clickable(role = Role.Button, onClick = { onPick(place) })
                            .semantics { contentDescription = names[place] }
                    ) { photo(place) }
                }
                repeat(IN_ROW - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** The four corners of the whole grid are rounder than the corners inside it. */
private fun cornersOf(place: Int, count: Int): RoundedCornerShape {
    val last = count - 1
    fun corner(outer: Boolean) = if (outer) Corners.group else Corners.optionInner
    return RoundedCornerShape(
        topStart = corner(place == 0),
        topEnd = corner(place == minOf(IN_ROW - 1, last)),
        bottomEnd = corner(place == last),
        bottomStart = corner(place == last - last % IN_ROW)
    )
}

private const val IN_ROW = 3
