package space.thefive.workplace.feature.chat.samples

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.FaceLook
import space.thefive.workplace.core.design.FaceShape
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.feature.chat.ChatPerson
import space.thefive.workplace.feature.chat.R

@Composable
internal fun nour() = personSample("nour", R.string.chat_sample_nour, FaceShape.Sunny, SoftColour.Butter, Presence.Free)

@Composable
internal fun sam() = personSample(
    "sam",
    R.string.chat_sample_sam,
    FaceShape.Clover,
    SoftColour.Lilac,
    Presence.Busy,
    R.string.chat_sample_job_sam
)

@Composable
internal fun lee() = personSample(
    "lee",
    R.string.chat_sample_lee,
    FaceShape.Pentagon,
    SoftColour.Sky,
    Presence.Free,
    R.string.chat_sample_job_lee
)

@Composable
internal fun rana() = personSample(
    "rana",
    R.string.chat_sample_rana,
    FaceShape.Cookie4,
    SoftColour.Peach,
    Presence.Away,
    R.string.chat_sample_job_rana
)

@Composable
internal fun theo() = personSample(
    "theo",
    R.string.chat_sample_theo,
    FaceShape.Cookie9,
    SoftColour.Mint,
    Presence.Focusing,
    R.string.chat_sample_job_theo
)

@Composable
internal fun dina() = agentSample("dina", R.string.chat_dina, FaceShape.Cookie7, SoftColour.Lilac)

@Composable
internal fun scout() = agentSample("scout", R.string.chat_sample_scout, FaceShape.Cookie6, SoftColour.Lime)

@Composable
private fun personSample(
    id: String,
    @StringRes name: Int,
    shape: FaceShape,
    colour: SoftColour,
    presence: Presence,
    @StringRes job: Int? = null
): ChatPerson {
    val called = stringResource(name)
    return ChatPerson(id, called, Face(called, FaceLook(shape, colour)), presence, job?.let { stringResource(it) })
}

@Composable
private fun agentSample(id: String, @StringRes name: Int, shape: FaceShape, colour: SoftColour): ChatPerson {
    val called = stringResource(name)
    val face = Face(called, FaceLook(shape, colour), icon = DesignR.drawable.design_ic_smart_toy)
    return ChatPerson(id, called, face)
}
