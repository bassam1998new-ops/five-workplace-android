package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import space.thefive.workplace.core.design.ChipMark
import space.thefive.workplace.core.design.Corners
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Sizes
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceCheck
import space.thefive.workplace.core.design.WorkplaceChip
import space.thefive.workplace.core.design.WorkplaceDialog
import space.thefive.workplace.core.design.WorkplaceFacePick
import space.thefive.workplace.core.design.WorkplaceFaceStack
import space.thefive.workplace.core.design.WorkplaceMonth
import space.thefive.workplace.core.design.WorkplacePill
import space.thefive.workplace.core.design.WorkplaceScrollRow
import space.thefive.workplace.core.design.WorkplaceSectionTitle
import space.thefive.workplace.core.design.WorkplaceSkeleton
import space.thefive.workplace.core.design.WorkplaceSplitButton
import space.thefive.workplace.core.design.WorkplaceTabs
import space.thefive.workplace.core.design.WorkplaceTextField
import space.thefive.workplace.core.design.WorkplaceTile
import space.thefive.workplace.core.design.WorkplaceTimelineRow
import space.thefive.workplace.core.design.background
import space.thefive.workplace.core.design.dayText
import space.thefive.workplace.core.design.numberText
import space.thefive.workplace.core.design.timeText

private val Today = LocalDate.of(2026, 11, 20)
private val Look = FaceLook(FaceShape.Clover, SoftColour.Lilac)

@Composable
private fun someone() = Face(stringResource(R.string.design_sample_person), Look)

internal val chipSample = PartSample("chip") {
    WorkplaceScrollRow {
        WorkplaceChip(
            stringResource(R.string.design_sample_mine),
            onClick = {},
            selected = true,
            mark = ChipMark(R.drawable.design_ic_person)
        )
        WorkplaceChip(dayText(Today, Today), onClick = {}, selected = true)
        WorkplaceChip(dayText(Today.plusDays(3), Today), onClick = {}, selected = false)
        WorkplaceChip(stringResource(R.string.design_sample_person), onClick = {}, mark = ChipMark(face = someone()))
        WorkplaceChip(
            stringResource(R.string.design_sample_project),
            onClick = {},
            mark = ChipMark(R.drawable.design_ic_language),
            colour = SoftColour.Lilac
        )
    }
}

internal val markSample = PartSample("mark") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            WorkplaceCheck(checked = false, onCheckedChange = {}, name = stringResource(R.string.design_sample_done))
            WorkplaceCheck(checked = true, onCheckedChange = {}, name = stringResource(R.string.design_sample_done))
            WorkplaceTile(R.drawable.design_ic_groups, SoftColour.Butter)
            WorkplaceTile(R.drawable.design_ic_tag, SoftColour.Lilac, shape = FaceShape.Square)
        }
        Row(
            modifier = Modifier
                .background(SoftColour.Peach.background, RoundedCornerShape(Corners.group))
                .padding(Spacing.large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            WorkplacePill(
                stringResource(R.string.design_sample_going),
                modifier = Modifier.weight(1f, fill = false),
                icon = R.drawable.design_ic_check
            )
            WorkplacePill(
                stringResource(R.string.design_sample_late),
                modifier = Modifier.weight(1f, fill = false),
                urgent = true
            )
        }
        WorkplaceSectionTitle(stringResource(R.string.design_today), count = numberText(4))
        WorkplaceScrollRow {
            WorkplaceFacePick(someone(), stringResource(R.string.design_sample_person_short), {}, selected = true)
            WorkplaceFacePick(someone(), stringResource(R.string.design_sample_person_short), {}, selected = false)
            WorkplaceFacePick(
                someone(),
                stringResource(R.string.design_sample_person_short),
                {},
                presence = Presence.Focusing
            )
        }
        WorkplaceTabs(
            listOf(
                stringResource(R.string.design_sample_tab_tasks),
                stringResource(R.string.design_sample_tab_projects),
                stringResource(R.string.design_sample_tab_calendar)
            ),
            open = 1,
            onOpen = {}
        )
    }
}

internal val timelineSample = PartSample("timeline") {
    val title = stringResource(R.string.design_sample_event)
    val detail = stringResource(R.string.design_sample_event_detail)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        WorkplaceTimelineRow(
            timeText(LocalTime.of(9, 10)),
            title,
            onClick = {},
            detail = detail,
            colour = SoftColour.Lilac,
            past = true
        )
        WorkplaceTimelineRow(
            timeText(LocalTime.of(16, 0)),
            title,
            onClick = {},
            detail = detail,
            colour = SoftColour.Mint,
            trailing = { WorkplaceFaceStack(listOf(someone(), someone()), size = Sizes.faceTiny) }
        )
        WorkplaceTimelineRow(
            stringResource(R.string.design_today),
            title,
            onClick = {},
            detail = stringResource(R.string.design_sample_project),
            leading = { WorkplaceCheck(false, {}, stringResource(R.string.design_sample_done)) }
        )
    }
}

internal val fieldSample = PartSample("field") {
    val fieldName = stringResource(R.string.design_sample_field)
    val project = stringResource(R.string.design_sample_project)
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) {
        withFrameNanos {}
        focus.requestFocus()
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        WorkplaceTextField("", {}, fieldName)
        WorkplaceTextField(project, {}, fieldName, label = stringResource(R.string.design_sample_field_normal))
        WorkplaceTextField(
            text = project,
            onTextChange = {},
            name = fieldName,
            modifier = Modifier.focusRequester(focus),
            label = stringResource(R.string.design_sample_field_focus)
        )
        WorkplaceTextField(
            text = stringResource(R.string.design_sample_field_bad),
            onTextChange = {},
            name = fieldName,
            label = stringResource(R.string.design_sample_field_wrong),
            problem = stringResource(R.string.design_sample_field_problem)
        )
        WorkplaceTextField(
            text = project,
            onTextChange = {},
            name = fieldName,
            label = stringResource(R.string.design_sample_field_off),
            enabled = false
        )
        WorkplaceTextField(stringResource(R.string.design_sample_event), {}, fieldName, tall = true)
        WorkplaceSplitButton(
            stringResource(R.string.design_sample_done),
            onClick = {},
            moreName = stringResource(R.string.design_sample_more),
            onMore = {},
            icon = R.drawable.design_ic_check
        )
        WorkplaceSkeleton(rows = 2)
    }
}

internal val monthSample = PartSample("month", opensWindow = true) {
    WorkplaceDialog(stringResource(R.string.design_sample_due), onClose = {}) {
        WorkplaceMonth(Today, DayOfWeek.SUNDAY, onChoose = {}, chosen = Today.plusDays(5))
    }
}
