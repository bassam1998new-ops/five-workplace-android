package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.FieldKind
import space.thefive.workplace.core.design.FieldLook
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceButton
import space.thefive.workplace.core.design.WorkplaceButtonRow
import space.thefive.workplace.core.design.WorkplaceCodeField
import space.thefive.workplace.core.design.WorkplaceOptionList
import space.thefive.workplace.core.design.WorkplaceOptionRow
import space.thefive.workplace.core.design.WorkplaceOr
import space.thefive.workplace.core.design.WorkplacePoints
import space.thefive.workplace.core.design.WorkplaceRule
import space.thefive.workplace.core.design.WorkplaceRules
import space.thefive.workplace.core.design.WorkplaceSelect
import space.thefive.workplace.core.design.WorkplaceSheet
import space.thefive.workplace.core.design.WorkplaceSteps
import space.thefive.workplace.core.design.WorkplaceTextField
import space.thefive.workplace.core.design.WorkplaceTextLink
import space.thefive.workplace.core.design.rowPlace

internal val formSample = PartSample("form") {
    val name = stringResource(R.string.design_sample_form_full_name)
    val department = stringResource(R.string.design_sample_form_department)
    val team = stringResource(R.string.design_sample_form_team)
    val password = stringResource(R.string.design_sample_form_password)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        WorkplaceSteps(now = 2, count = 3)
        WorkplaceTextField(
            text = stringResource(R.string.design_sample_form_person),
            onTextChange = {},
            name = name,
            label = name,
            kind = FieldKind.Name,
            next = true
        )
        WorkplaceSelect(label = department, chosen = team, onClick = {})
        WorkplaceSelect(label = department, chosen = team, onClick = {}, enabled = false)
        WorkplaceTextField(
            text = stringResource(R.string.design_sample_form_secret),
            onTextChange = {},
            name = password,
            label = password,
            kind = FieldKind.Secret
        )
        WorkplaceRules(
            listOf(
                WorkplaceRule(stringResource(R.string.design_sample_form_rule_letters), met = true),
                WorkplaceRule(stringResource(R.string.design_sample_form_rule_number), met = true),
                WorkplaceRule(stringResource(R.string.design_sample_form_rule_capital), met = false)
            )
        )
        WorkplacePoints(
            listOf(
                stringResource(R.string.design_sample_form_point_first),
                stringResource(R.string.design_sample_form_point_second)
            )
        )
        WorkplaceTextLink(stringResource(R.string.design_sample_form_link), onClick = {})
    }
}

internal val signInSample = PartSample("sign-in") {
    val code = stringResource(R.string.design_sample_form_code)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        WorkplaceTextField(
            text = stringResource(R.string.design_sample_form_email_wrong),
            onTextChange = {},
            name = stringResource(R.string.design_sample_form_email),
            look = FieldLook.SignIn,
            kind = FieldKind.Email,
            problem = stringResource(R.string.design_sample_form_email_problem)
        )
        WorkplaceOr()
        WorkplaceTextField(
            text = "",
            onTextChange = {},
            name = stringResource(R.string.design_sample_form_company),
            look = FieldLook.SignIn,
            kind = FieldKind.Capitals
        )
        WorkplaceCodeField(code = "", onCodeChange = {}, name = code)
        WorkplaceCodeField(code = "41", onCodeChange = {}, name = code)
        WorkplaceCodeField(
            code = "418290",
            onCodeChange = {},
            name = code,
            problem = stringResource(R.string.design_sample_form_code_wrong)
        )
        WorkplaceCodeField(code = "418290", onCodeChange = {}, name = code, checking = true)
    }
}

/** What dragging does, for a person who does not drag. */
internal val moveSheetSample = PartSample("move-sheet", opensWindow = true) {
    var open by remember { mutableStateOf(true) }
    Box(Modifier.fillMaxSize()) {
        WorkplaceButton(stringResource(R.string.design_sample_form_move), onClick = { open = true })
    }
    WorkplaceSheet(
        open = open,
        onClose = { open = false },
        title = stringResource(R.string.design_sample_form_move_title),
        footer = {
            WorkplaceButtonRow(
                secondaryText = stringResource(R.string.design_sample_form_cancel),
                onSecondary = { open = false },
                primaryText = stringResource(R.string.design_sample_form_move),
                onPrimary = { open = false }
            )
        }
    ) {
        MovePlaces()
    }
}

@Composable
private fun MovePlaces() {
    val places = listOf(
        R.string.design_sample_form_move_todo,
        R.string.design_sample_form_move_doing,
        R.string.design_sample_form_move_review,
        R.string.design_sample_form_move_done
    )
    var chosen by remember { mutableIntStateOf(1) }
    WorkplaceOptionList(Modifier.padding(horizontal = Spacing.page)) {
        places.forEachIndexed { index, place ->
            WorkplaceOptionRow(
                title = stringResource(place),
                selected = index == chosen,
                onClick = { chosen = index },
                place = rowPlace(index, places.size)
            )
        }
    }
}
