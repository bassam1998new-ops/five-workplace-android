package space.thefive.workplace.feature.chat.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import space.thefive.workplace.core.design.R as DesignR
import space.thefive.workplace.core.design.SoftColour
import space.thefive.workplace.core.design.WorkplaceDelivery
import space.thefive.workplace.core.design.WorkplaceQuote
import space.thefive.workplace.core.design.background
import space.thefive.workplace.feature.chat.AgentWork
import space.thefive.workplace.feature.chat.ChatKind
import space.thefive.workplace.feature.chat.ChatPicture
import space.thefive.workplace.feature.chat.ConversationValues
import space.thefive.workplace.feature.chat.Message
import space.thefive.workplace.feature.chat.MessageFile
import space.thefive.workplace.feature.chat.MessageReaction
import space.thefive.workplace.feature.chat.MustRead
import space.thefive.workplace.feature.chat.Playing
import space.thefive.workplace.feature.chat.R
import space.thefive.workplace.feature.chat.Replies
import space.thefive.workplace.feature.chat.RepliesValues
import space.thefive.workplace.feature.chat.VoiceNote
import space.thefive.workplace.feature.chat.Writing

internal val waveSample: List<Float> = List(26) { 0.25f + (it * 7 % 10) / 14f }

@Composable
internal fun writingSample(): Writing =
    Writing(mentionable = listOf(dina(), sam(), lee(), rana(), theo()), dina = dina())

/** A channel with one of everything a message can hold. */
@Composable
internal fun channelChatSample(): ConversationValues = ConversationValues(
    name = stringResource(R.string.chat_sample_channel_one),
    kind = ChatKind.Channel,
    picture = ChatPicture.Mark(DesignR.drawable.design_ic_tag, SoftColour.Lime),
    today = sampleToday,
    peopleCount = 25,
    members = listOf(sam(), lee(), rana(), theo()),
    pinned = true,
    mayCatchUp = true,
    writing = writingSample(),
    messages = listOf(
        Message(
            id = "tables",
            from = theo(),
            sentAt = sampleToday.minusDays(1).atTime(16, 40),
            text = stringResource(R.string.chat_sample_tables),
            reactions = listOf(MessageReaction("\uD83D\uDC4D", 2, mine = true), MessageReaction("\uD83D\uDE80", 1))
        ),
        Message(
            id = "plan",
            from = sam(),
            sentAt = sampleToday.atTime(9, 12),
            text = stringResource(R.string.chat_sample_plan),
            file = MessageFile(
                stringResource(R.string.chat_sample_file),
                stringResource(R.string.chat_sample_file_size)
            ),
            replies = Replies(3, listOf(lee().face, rana().face, theo().face))
        ),
        Message(
            id = "voice",
            from = sam(),
            sentAt = sampleToday.atTime(9, 14),
            voice = VoiceNote(14, waveSample)
        ),
        mustReadSample(),
        Message(
            id = "decided",
            from = sam(),
            sentAt = sampleToday.atTime(10, 24),
            text = stringResource(R.string.chat_sample_decided),
            decisionSaved = false
        )
    )
)

@Composable
internal fun mustReadSample(): Message = Message(
    id = "rule",
    from = rana(),
    sentAt = sampleToday.atTime(10, 20),
    text = stringResource(R.string.chat_sample_rule),
    mustRead = MustRead(confirmed = 18, people = 25)
)

/** The states a message goes through, and what only the person sees. */
@Composable
internal fun busyChannelSample(): ConversationValues {
    val usual = channelChatSample()
    val answer = Message(
        id = "answer",
        from = nour(),
        sentAt = sampleToday.atTime(10, 30),
        own = true,
        text = stringResource(R.string.chat_sample_ask_dina),
        mentions = listOf("@" + dina().shortName),
        answers = WorkplaceQuote(sam().shortName, stringResource(R.string.chat_sample_decided))
    )
    return usual.copy(
        mayCatchUp = false,
        typing = theo(),
        playing = Playing("voice", 0.4f),
        messages = usual.messages.map { message ->
            when (message.id) {
                "voice" -> message.copy(
                    voice = VoiceNote(14, waveSample, words = stringResource(R.string.chat_sample_voice_words))
                )

                "rule" -> message.copy(mustRead = MustRead(confirmed = 25, people = 25, byMe = true))

                "decided" -> message.copy(decisionSaved = true)

                else -> message
            }
        } + listOf(
            answer,
            Message(
                id = "summary",
                from = dina(),
                sentAt = sampleToday.atTime(10, 31),
                text = stringResource(R.string.chat_sample_summary),
                onlyForMe = true
            ),
            answer.copy(id = "own voice", text = null, answers = null, voice = VoiceNote(6, waveSample.take(18))),
            answer.copy(
                id = "waits",
                text = stringResource(R.string.chat_sample_thanks),
                answers = null,
                delivery = WorkplaceDelivery.Sending
            ),
            answer.copy(
                id = "failed",
                text = stringResource(R.string.chat_sample_look),
                answers = null,
                delivery = WorkplaceDelivery.NotSent
            )
        )
    )
}

@Composable
internal fun directChatSample(): ConversationValues = ConversationValues(
    name = sam().face.name,
    kind = ChatKind.Direct,
    picture = ChatPicture.Someone(sam().face, sam().presence),
    today = sampleToday,
    about = stringResource(R.string.chat_sample_about),
    firstNew = "look",
    writing = writingSample(),
    messages = listOf(
        Message(
            id = "question",
            from = nour(),
            sentAt = sampleToday.atTime(10, 50),
            own = true,
            text = stringResource(R.string.chat_sample_question)
        ),
        Message(
            id = "photo",
            from = sam(),
            sentAt = sampleToday.atTime(10, 55),
            text = stringResource(R.string.chat_sample_photo_words),
            photo = photoSample()
        ),
        Message(
            id = "look",
            from = sam(),
            sentAt = sampleToday.atTime(10, 58),
            text = stringResource(R.string.chat_sample_look)
        )
    )
)

@Composable
internal fun agentChatSample(): ConversationValues = ConversationValues(
    name = scout().shortName,
    kind = ChatKind.Agent,
    picture = ChatPicture.Someone(scout().face),
    today = sampleToday,
    about = stringResource(R.string.chat_sample_agent_job),
    writing = writingSample(),
    messages = listOf(
        Message(
            id = "started",
            from = scout(),
            sentAt = sampleToday.atTime(9, 5),
            text = stringResource(R.string.chat_sample_working),
            work = AgentWork("tents", ready = false)
        ),
        Message(
            id = "ready",
            from = scout(),
            sentAt = sampleToday.atTime(9, 40),
            text = stringResource(R.string.chat_sample_suppliers),
            work = AgentWork("suppliers", ready = true)
        ),
        Message(id = "own photo", from = nour(), sentAt = sampleToday.atTime(9, 44), own = true, photo = photoSample())
    )
)

@Composable
internal fun roomChatSample(): ConversationValues = channelChatSample().copy(
    name = stringResource(R.string.chat_sample_room),
    kind = ChatKind.Room,
    picture = ChatPicture.Mark(DesignR.drawable.design_ic_groups, SoftColour.Butter),
    messages = emptyList(),
    mayCatchUp = false
)

@Composable
internal fun repliesSample(): RepliesValues = RepliesValues(
    chat = stringResource(R.string.chat_sample_channel_one),
    today = sampleToday,
    message = channelChatSample().messages.first { it.id == "plan" },
    writing = writingSample(),
    replies = listOf(
        Message("one", lee(), sampleToday.atTime(9, 20), text = stringResource(R.string.chat_sample_reply_one)),
        Message("two", rana(), sampleToday.atTime(9, 31), text = stringResource(R.string.chat_sample_reply_two)),
        Message(
            id = "three",
            from = nour(),
            sentAt = sampleToday.atTime(9, 35),
            own = true,
            text = stringResource(R.string.chat_sample_thanks)
        )
    )
)

@Composable
private fun photoSample(): Painter =
    BrushPainter(Brush.linearGradient(listOf(SoftColour.Sky.background, SoftColour.Mint.background)))
