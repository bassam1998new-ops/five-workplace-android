package space.thefive.workplace.feature.office.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.feature.office.OfficePage

@Preview(name = "Office")
@Composable
private fun OfficePreview() = WorkplaceTheme { OfficePage(PageState.Ready(officeSample()), onAction = {}) }

@Preview(name = "First day")
@Composable
private fun FirstDayPreview() = WorkplaceTheme { OfficePage(PageState.Ready(emptyOfficeSample()), onAction = {}) }
