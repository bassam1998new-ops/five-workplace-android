package space.thefive.workplace.core.design.samples

import androidx.compose.runtime.Composable

/**
 * One part in all its states, shown on the parts screen of debug builds and in the picture tests.
 *
 * @param opensWindow the part draws over the page (a sheet, a menu), so its picture is of the whole screen.
 */
class PartSample(val name: String, val opensWindow: Boolean = false, val content: @Composable () -> Unit) {
    override fun toString(): String = name
}

val partSamples: List<PartSample> = listOf(
    colourSample,
    textSample,
    buttonSample,
    iconButtonSample,
    buttonGroupSample,
    slidingChoiceSample,
    switchSample,
    decisionDeckSample,
    faceSample,
    listSample,
    swipeSample,
    progressSample,
    chipSample,
    markSample,
    timelineSample,
    fieldSample,
    monthSample,
    composerSample,
    tagSample,
    dropSample,
    formSample,
    signInSample,
    moveSheetSample,
    settingSample
) + pickerSamples + surfaceSamples
