package space.thefive.workplace.core.design.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R
import space.thefive.workplace.core.design.Spacing
import space.thefive.workplace.core.design.WorkplaceTheme

internal val colourSample = PartSample("colours") {
    val colours = WorkplaceTheme.colours
    Column {
        listOf(
            colours.page,
            colours.raised,
            colours.sheet,
            colours.bar,
            colours.field,
            colours.fieldStrong
        ).forEach { ColourRow(background = it, text = colours.text) }
        listOf(
            colours.lilac,
            colours.butter,
            colours.mint,
            colours.peach,
            colours.sky,
            colours.skyPale,
            colours.lime,
            colours.cloud
        ).forEach { ColourRow(background = it, text = colours.onSoft) }
        ColourRow(background = colours.action, text = colours.onAction)
        ColourRow(background = colours.urgent, text = colours.onUrgent)
        ColourRow(background = colours.urgentSoft, text = colours.onUrgentSoft)
    }
}

internal val textSample = PartSample("text") {
    Column {
        listOf(
            MaterialTheme.typography.displayLargeEmphasized,
            MaterialTheme.typography.displayMediumEmphasized,
            MaterialTheme.typography.displaySmallEmphasized,
            MaterialTheme.typography.headlineMediumEmphasized,
            MaterialTheme.typography.titleLarge,
            MaterialTheme.typography.titleMedium,
            MaterialTheme.typography.titleSmallEmphasized,
            MaterialTheme.typography.bodyLarge,
            MaterialTheme.typography.bodyMedium,
            MaterialTheme.typography.bodySmall,
            MaterialTheme.typography.labelLarge,
            MaterialTheme.typography.labelMedium,
            MaterialTheme.typography.labelSmall
        ).forEach { Text(text = stringResource(R.string.design_sample_line), style = it) }
    }
}

@Composable
private fun ColourRow(background: Color, text: Color) {
    Text(
        text = stringResource(R.string.design_sample_line),
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(Spacing.medium),
        color = text
    )
}
