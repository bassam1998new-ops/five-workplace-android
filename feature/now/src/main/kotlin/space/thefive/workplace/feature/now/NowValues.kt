package space.thefive.workplace.feature.now

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import space.thefive.workplace.core.design.Face
import space.thefive.workplace.core.design.Presence
import space.thefive.workplace.core.design.WorkplaceEvent

/** Who uses the app, for the bar. It is there also while the page loads. */
@Immutable
data class NowPerson(val face: Face, val presence: Presence)

/**
 * What Now shows.
 *
 * @param decisions what waits for the person, the most urgent one first.
 * @param tasks the person's own open tasks of today.
 * @param events the rest of today, in order.
 * @param firstDay is there until the person has done their first steps, and then takes the place of all else.
 */
@Immutable
data class NowValues(
    val live: LiveMeeting? = null,
    val decisions: List<Decision> = emptyList(),
    val tasks: List<NowTask> = emptyList(),
    val events: List<WorkplaceEvent> = emptyList(),
    val firstDay: FirstDay? = null
) {
    /** What the page counts in its heading and the tab of Now shows in its badge. */
    val waiting: Int get() = if (firstDay == null) decisions.size else 0
}

@Immutable
data class LiveMeeting(val id: String, val title: String, val people: List<Face>, val minutes: Int)

@Immutable
sealed interface Decision {
    val id: String

    /** An agent finished something. [preview] holds its first words, one entry for each language it is in. */
    data class Ready(
        override val id: String,
        val title: String,
        val agent: Face,
        val version: Int,
        val preview: List<String> = emptyList(),
        val size: String? = null
    ) : Decision

    /** An agent asks, or cannot go on without an answer. */
    data class Question(
        override val id: String,
        val question: String,
        val task: String,
        val agent: Face,
        val answers: List<String>,
        val stuck: Boolean = false
    ) : Decision

    /** A task of someone else is late. [nextDay] is the day it can move to. */
    data class Late(
        override val id: String,
        val title: String,
        val project: String,
        val person: Face,
        val days: Int,
        val nextDay: DayOfWeek
    ) : Decision

    data class Hours(override val id: String, val days: List<DayHours>, val sendBefore: DayOfWeek) : Decision
}

@Immutable
data class DayHours(val day: DayOfWeek, val minutes: Int)

@Immutable
data class NowTask(val id: String, val title: String, val project: String?, val timerRuns: Boolean = false)

@Immutable
data class FirstDay(val name: String, val company: String, val done: Set<FirstStep> = emptySet())

enum class FirstStep { SayHello, LookAround }

/** What the person did on Now. The page itself changes nothing. */
sealed interface NowAction {
    data object Refresh : NowAction

    data object OpenAccount : NowAction

    data object AskDina : NowAction

    data object OpenNotifications : NowAction

    data class WalkOver(val meeting: String) : NowAction

    data class OpenDecision(val id: String) : NowAction

    data class PutOff(val id: String) : NowAction

    data class Approve(val id: String) : NowAction

    data class SendBack(val id: String) : NowAction

    data class Answer(val id: String, val answer: Int) : NowAction

    data class MoveLate(val id: String, val to: DayOfWeek) : NowAction

    data class AskLate(val id: String) : NowAction

    data class SendHours(val id: String) : NowAction

    data class OpenTask(val id: String) : NowAction

    data class FinishTask(val id: String) : NowAction

    data class RunTimer(val task: String, val run: Boolean) : NowAction

    data class OpenEvent(val id: String) : NowAction

    data class AnswerInvite(val event: String, val going: Boolean) : NowAction

    data class TakeFirstStep(val step: FirstStep) : NowAction
}
