package space.thefive.workplace.feature.now

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.graphics.shapes.RoundedPolygon
import space.thefive.workplace.core.design.LARGE_TEXT
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceEvent
import space.thefive.workplace.core.design.WorkplaceIconButton
import space.thefive.workplace.core.design.WorkplacePictureMessage
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.rememberMorphingShape
import space.thefive.workplace.core.design.timeText
import space.thefive.workplace.core.shell.AccountButton
import space.thefive.workplace.core.shell.DinaButton
import space.thefive.workplace.core.shell.PageContent
import space.thefive.workplace.core.shell.PageList
import space.thefive.workplace.core.shell.PageRefresh
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.core.shell.TabPage

/** What needs the person, decided with one thumb, and then what is next today. */
@Composable
fun NowPage(state: PageState<NowValues>, me: NowPerson, onAction: (NowAction) -> Unit, modifier: Modifier = Modifier) {
    TabPage(
        title = stringResource(R.string.now_app),
        modifier = modifier,
        wordmark = true,
        tools = {
            WorkplaceIconButton(
                icon = DesignR.drawable.design_ic_notifications,
                name = stringResource(R.string.now_notifications),
                onClick = { onAction(NowAction.OpenNotifications) }
            )
            DinaButton(onClick = { onAction(NowAction.AskDina) })
            AccountButton(me.face, me.presence, { onAction(NowAction.OpenAccount) })
        }
    ) { padding ->
        PageContent(state, padding, loading = { NowBones(it) }) { now, inner ->
            val refreshing = (state as? PageState.Ready)?.refreshing == true
            PageList(
                padding = inner,
                spacing = Spacing.small,
                refresh = PageRefresh(refreshing) { onAction(NowAction.Refresh) }
            ) {
                if (now.firstDay != null) {
                    firstDay(now.firstDay) { onAction(NowAction.TakeFirstStep(it)) }
                } else {
                    today(now, onAction)
                }
            }
        }
    }
}

private fun LazyListScope.today(now: NowValues, onAction: (NowAction) -> Unit) {
    if (now.live != null) {
        item(key = "live") {
            LiveStrip(now.live, { onAction(NowAction.WalkOver(now.live.id)) }, Modifier.animateItem())
        }
    }
    if (now.decisions.isEmpty()) {
        item(key = "clear") { AllClear(now.events.firstOrNull { !it.past && it.start != null }) }
    } else {
        item(key = "count") { NeedYou(now.waiting) }
        item(key = "deck") { Decisions(now.decisions, onAction, Modifier.padding(horizontal = Spacing.large)) }
    }
    if (now.tasks.isNotEmpty() || now.events.isNotEmpty()) {
        item(key = "next") { WorkplaceSectionTitle(stringResource(R.string.now_next_today)) }
    }
    items(now.tasks, key = { "task ${it.id}" }) { TaskOfToday(it, onAction, Modifier.animateItem()) }
    items(now.events, key = { "event ${it.id}" }) { EventOfToday(it, onAction, Modifier.animateItem()) }
}

/** A big count in a shape that changes with it. */
@Composable
private fun NeedYou(count: Int, modifier: Modifier = Modifier) {
    val whole = pluralStringResource(R.plurals.now_count_need_you, count, numberText(count))
    val layout = modifier
        .fillMaxWidth()
        .padding(horizontal = Spacing.page, vertical = Spacing.tiny)
        .clearAndSetSemantics {
            contentDescription = whole
            heading()
        }
    val content = @Composable {
        val colours = WorkplaceTheme.colours
        Box(
            Modifier.size(Sizes.count).background(colours.urgent, rememberMorphingShape(shapeOf(count))),
            Alignment.Center
        ) {
            Text(
                text = numberText(count),
                color = colours.onUrgent,
                style = if (LocalDensity.current.fontScale >= LARGE_TEXT) {
                    MaterialTheme.typography.titleLargeEmphasized
                } else {
                    MaterialTheme.typography.displayMediumEmphasized
                }
            )
        }
        Text(
            text = pluralStringResource(R.plurals.now_need_you, count),
            style = MaterialTheme.typography.displayLargeEmphasized
        )
    }
    if (LocalDensity.current.fontScale >= LARGE_TEXT) {
        Column(layout, verticalArrangement = Arrangement.spacedBy(Spacing.small)) { content() }
    } else {
        Row(
            modifier = layout,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) { content() }
    }
}

private fun shapeOf(count: Int): RoundedPolygon = CountShapes.getOrElse(count - 1) { MaterialShapes.Cookie9Sided }

private val CountShapes = listOf(
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Cookie7Sided,
    MaterialShapes.Sunny,
    MaterialShapes.Flower
)

@Composable
private fun AllClear(next: WorkplaceEvent?, modifier: Modifier = Modifier) {
    val start = next?.start
    WorkplacePictureMessage(
        picture = DesignR.drawable.design_dina_celebrate,
        title = stringResource(R.string.now_all_clear),
        modifier = modifier,
        text = if (next == null || start == null) {
            null
        } else {
            stringResource(R.string.now_next_is, next.title, timeText(start))
        },
        pictureSize = Sizes.picture,
        top = Spacing.section,
        scrolls = false
    )
}
