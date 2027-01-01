package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.TagTone
import space.thefive.workplace.core.design.WorkplaceDropPlace
import space.thefive.workplace.core.design.WorkplaceNoticeCard
import space.thefive.workplace.core.design.WorkplaceSkeletonLines
import space.thefive.workplace.core.design.WorkplaceTag

internal val tagSample = PartSample("tag") {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        WorkplaceTag(stringResource(R.string.design_sample_invited), tone = TagTone.Good)
        WorkplaceTag(stringResource(R.string.design_sample_waiting), tone = TagTone.Waiting)
        WorkplaceTag(stringResource(R.string.design_sample_overdue), tone = TagTone.Problem)
        WorkplaceTag(stringResource(R.string.design_sample_waiting))
        WorkplaceTag(stringResource(R.string.design_sample_invited), tone = TagTone.Strong)
    }
}

internal val dropSample = PartSample("drop") {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        WorkplaceDropPlace(stringResource(R.string.design_sample_drop), allowed = true) { WorkplaceSkeletonLines() }
        WorkplaceDropPlace(stringResource(R.string.design_sample_no_drop), allowed = false)
        WorkplaceNoticeCard(
            text = stringResource(R.string.design_sample_not_saved),
            icon = R.drawable.design_ic_priority_high,
            colour = SoftColour.Urgent,
            actionText = stringResource(R.string.design_problem_retry),
            onAction = {},
            wide = false
        )
    }
}
