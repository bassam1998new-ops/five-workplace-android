package space.thefive.workplace.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Where a row sits. A [Plain] row lies on the page; the others are cards of one group. */
enum class RowPlace { Plain, Alone, First, Middle, Last }

fun rowPlace(index: Int, count: Int): RowPlace = when {
    count == 1 -> RowPlace.Alone
    index == 0 -> RowPlace.First
    index == count - 1 -> RowPlace.Last
    else -> RowPlace.Middle
}

/** A small sign after the title of a row. [name] says it to TalkBack. */
@Immutable
data class RowMark(@param:DrawableRes val icon: Int, val name: String)

/** What holding a row does, with the words TalkBack offers for it. */
data class LongPress(val label: String, val action: () -> Unit)

/**
 * One row of a list. Rows of a group are stacked with [Spacing.hair] between them.
 *
 * @param secondLine a preview, shortened to one line until the phone's text is large.
 * @param selected null when the row cannot be selected.
 * @param done the title is struck through.
 * @param start less when [leading] brings its own room, such as a check.
 * @param secondContent takes the place of [secondLine] when it is more than words, see [WorkplaceSecondLine].
 * @param marks small signs after the title.
 */
@Composable
fun WorkplaceListItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondLine: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    unread: Boolean = false,
    selected: Boolean? = null,
    enabled: Boolean = true,
    longPress: LongPress? = null,
    place: RowPlace = RowPlace.Plain,
    done: Boolean = false,
    secondContent: (@Composable () -> Unit)? = null,
    marks: List<RowMark> = emptyList(),
    start: Dp = if (place == RowPlace.Plain) Spacing.page else Spacing.large,
    interactionSource: MutableInteractionSource? = null
) {
    val colours = WorkplaceTheme.colours
    val container = if (place == RowPlace.Plain) LocalBehindFace.current.takeOrElse { colours.page } else colours.bar
    val padding = PaddingValues(
        start = start,
        end = if (place == RowPlace.Plain) Spacing.page else Spacing.large,
        top = Spacing.small,
        bottom = Spacing.small
    )
    val unreadWords = stringResource(R.string.design_row_unread)
    val rowModifier = modifier
        .heightIn(min = Sizes.row)
        .semantics { if (unread) stateDescription = unreadWords }
    val leadingContent: (@Composable () -> Unit)? = leading?.let {
        { Leading(behind = if (selected == true) colours.lilac else container, selected == true, enabled, it) }
    }
    val supporting: (@Composable () -> Unit)? =
        secondContent ?: secondLine?.let { { WorkplaceSecondLine(AnnotatedString(it), unread = unread) } }
    val content: @Composable () -> Unit = { TitleRow(marks) { Title(title, unread, done) } }

    // Material has one row that can be selected and one that cannot, with the same arguments.
    // jscpd:ignore-start
    if (selected == null) {
        SegmentedListItem(
            onClick = onClick,
            shapes = rowShapes(place),
            modifier = rowModifier,
            enabled = enabled,
            leadingContent = leadingContent,
            trailingContent = trailing,
            supportingContent = supporting,
            verticalAlignment = Alignment.CenterVertically,
            onLongClick = longPress?.action,
            onLongClickLabel = longPress?.label,
            colors = rowColours(container, unread),
            contentPadding = padding,
            interactionSource = interactionSource,
            content = content
        )
    } else {
        SegmentedListItem(
            selected = selected,
            onClick = onClick,
            shapes = rowShapes(place),
            modifier = rowModifier,
            enabled = enabled,
            leadingContent = leadingContent,
            trailingContent = trailing,
            supportingContent = supporting,
            verticalAlignment = Alignment.CenterVertically,
            onLongClick = longPress?.action,
            onLongClickLabel = longPress?.label,
            colors = rowColours(container, unread),
            contentPadding = padding,
            interactionSource = interactionSource,
            content = content
        )
    }
    // jscpd:ignore-end
}

@Composable
private fun rowColours(container: Color, unread: Boolean): ListItemColors {
    val colours = WorkplaceTheme.colours
    return ListItemDefaults.segmentedColors(
        containerColor = container,
        contentColor = colours.text,
        supportingContentColor = if (unread) colours.text else colours.textQuiet,
        trailingContentColor = colours.textQuiet,
        disabledContainerColor = container,
        selectedContainerColor = colours.lilac,
        selectedContentColor = colours.onSoft,
        selectedSupportingContentColor = colours.onSoftQuiet,
        selectedTrailingContentColor = colours.onSoftQuiet
    )
}

private fun rowShapes(place: RowPlace): ListItemShapes {
    val rest = place.shape()
    val pressed = RoundedCornerShape(Corners.medium)
    return ListItemShapes(
        shape = rest,
        selectedShape = RoundedCornerShape(Corners.group),
        pressedShape = pressed,
        focusedShape = pressed,
        hoveredShape = rest,
        draggedShape = pressed
    )
}

@Composable
private fun Leading(behind: Color, selected: Boolean, enabled: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBehindFace provides behind) {
        Box(Modifier.alpha(if (enabled) 1f else OFF_ALPHA)) {
            if (selected) SelectedMark() else content()
        }
    }
}

@Composable
private fun Title(text: String, unread: Boolean, done: Boolean) {
    Text(
        text = text,
        color = if (done) WorkplaceTheme.colours.textQuiet else Color.Unspecified,
        textDecoration = if (done) TextDecoration.LineThrough else null,
        style = if (unread) {
            MaterialTheme.typography.titleMediumEmphasized
        } else {
            MaterialTheme.typography.titleMedium
        }
    )
}

/** Rows that follow each other share one rounded outline; [inner] rounds the corners between them. */
internal fun RowPlace.shape(inner: Dp = Corners.tiny): RoundedCornerShape {
    val outer = Corners.group
    return when (this) {
        RowPlace.Plain -> RoundedCornerShape(0.dp)
        RowPlace.Alone -> RoundedCornerShape(outer)
        RowPlace.First -> RoundedCornerShape(outer, outer, inner, inner)
        RowPlace.Middle -> RoundedCornerShape(inner)
        RowPlace.Last -> RoundedCornerShape(inner, inner, outer, outer)
    }
}

/** Takes the face's place in a selected row, so that selection does not rest on colour alone. */
@Composable
private fun SelectedMark() {
    Box(
        Modifier
            .size(Sizes.face)
            .clip(rememberMorphingShape(MaterialShapes.Cookie9Sided))
            .background(WorkplaceTheme.colours.action),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.design_ic_check),
            contentDescription = null,
            modifier = Modifier.size(Sizes.icon),
            tint = WorkplaceTheme.colours.onAction
        )
    }
}

@Composable
private fun TitleRow(marks: List<RowMark>, title: @Composable () -> Unit) {
    if (marks.isEmpty()) {
        title()
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f, fill = false)) { title() }
            marks.forEach {
                Icon(painterResource(it.icon), contentDescription = it.name, modifier = Modifier.size(Sizes.iconTiny))
            }
        }
    }
}

/** The quiet line under a title: one line, until the phone's text is large. */
@Composable
fun WorkplaceSecondLine(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    unread: Boolean = false,
    @DrawableRes icon: Int? = null
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.tiny),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.iconTiny))
        }
        SecondLine(text, unread)
    }
}

@Composable
private fun SecondLine(text: AnnotatedString, unread: Boolean) {
    val whole = LocalDensity.current.fontScale >= LARGE_TEXT
    Text(
        text = text,
        modifier = if (whole) Modifier else Modifier.shortenedText(),
        style = if (unread) {
            MaterialTheme.typography.bodySmallEmphasized
        } else {
            MaterialTheme.typography.bodySmall
        },
        maxLines = if (whole) Int.MAX_VALUE else 1,
        overflow = TextOverflow.Ellipsis
    )
}
