package space.thefive.workplace.core.design

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/** The areas of one page. They share the width, and scroll once large text needs more. */
@Composable
fun WorkplaceTabs(names: List<String>, open: Int, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colours = WorkplaceTheme.colours
    val line: @Composable TabIndicatorScope.() -> Unit = {
        TabRowDefaults.PrimaryIndicator(
            modifier = Modifier.tabIndicatorOffset(open, matchContentSize = true),
            width = Dp.Unspecified,
            height = Sizes.tabLine,
            color = colours.text
        )
    }
    val divider: @Composable () -> Unit = { HorizontalDivider(color = colours.line) }
    val tabs: @Composable () -> Unit = {
        names.forEachIndexed { index, name ->
            Tab(
                selected = index == open,
                onClick = { onOpen(index) },
                text = { Text(text = name, maxLines = 1, style = MaterialTheme.typography.titleSmall) },
                selectedContentColor = colours.text,
                unselectedContentColor = colours.textQuiet
            )
        }
    }
    if (LocalDensity.current.fontScale >= LARGE_TEXT) {
        PrimaryScrollableTabRow(
            selectedTabIndex = open,
            modifier = modifier,
            containerColor = Color.Transparent,
            edgePadding = Spacing.small,
            indicator = line,
            divider = divider,
            tabs = tabs
        )
    } else {
        PrimaryTabRow(
            selectedTabIndex = open,
            modifier = modifier,
            containerColor = Color.Transparent,
            indicator = line,
            divider = divider,
            tabs = tabs
        )
    }
}
