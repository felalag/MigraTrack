package com.migratrack.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.jvm.JvmInline
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Instant

@JvmInline
value class EpisodeId(val value: String)

/** One logged migraine attack. */
data class Episode(
    val id: EpisodeId,
    val startedAt: Instant,
    val intensity: PainIntensity,
    val region: CranialRegion?,
    val symptoms: Set<Symptom>,
    val medications: List<MedicationIntake>,
    /** Possible triggers the user noted. Quick logs have none until the user edits the episode. */
    val triggers: List<NotedTrigger>,
    val source: LogSource,
    /** Null while the episode goes on. Episodes logged before the end time existed have none either. */
    val endedAt: Instant? = null,
) {
    /**
     * True for an episode without an end that started within [ONGOING_WINDOW]. Older ones count as ended at an
     * unknown time, so an episode the user never ended does not stay open for days.
     */
    fun isOngoing(now: Instant): Boolean = endedAt == null && now >= startedAt && now - startedAt < ONGOING_WINDOW

    /**
     * The episode with its end at [now], or at its start if the clock is behind it. An ended episode, and one past
     * [ONGOING_WINDOW], stay as they are: a screen that still offers End after the window must not add a day to the episode.
     */
    fun ended(now: Instant): Episode =
        if (endedAt != null || now - startedAt >= ONGOING_WINDOW) this else copy(endedAt = maxOf(now, startedAt))

    /** Each day from the start to the end. An end at midnight does not reach the next day. Without an end, only the first day. */
    fun days(timeZone: TimeZone): ClosedRange<LocalDate> {
        val last = endedAt?.minus(1.nanoseconds)?.takeIf { it > startedAt } ?: startedAt
        return startedAt.toLocalDateTime(timeZone).date..last.toLocalDateTime(timeZone).date
    }

    /** When the user took [intake], or null when they entered no time: such an intake is stored at the start. */
    fun enteredTime(intake: MedicationIntake): Instant? = intake.takenAt.takeIf { it != startedAt }

    companion object {
        val ONGOING_WINDOW = 24.hours
    }
}

/** Where the log came from. Quick logs use the baseline preset and skip the form. */
enum class LogSource { App, QuickLog }

/**
 * A medication taken during an episode.
 * Name and dose are copied from the catalog, so history stays readable after the user edits the catalog.
 * The UI shows a built-in medication by its ID instead; the copy is the fallback.
 */
data class MedicationIntake(
    val medicationId: String,
    val name: String,
    val dose: String,
    val takenAt: Instant,
) {
    val displayName: String get() = medicationDisplayName(name, dose)
}

/** A trigger noted for an episode. The name is a copy, like the name of a [MedicationIntake]. */
data class NotedTrigger(val triggerId: String, val name: String)

enum class CranialRegion { LeftTemple, RightTemple, FrontalBrow, RetroOrbital, OccipitalNeck }

enum class Symptom { ScintillatingScotoma, NeckStiffness, Photophobia, Nausea, Phonophobia, Aphasia, Paresthesia }
