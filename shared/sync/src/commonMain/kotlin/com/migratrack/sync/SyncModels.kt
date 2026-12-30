package com.migratrack.sync

import com.migratrack.domain.model.CranialRegion
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.LogSource
import com.migratrack.domain.model.Medication
import com.migratrack.domain.model.MedicationIntake
import com.migratrack.domain.model.MedicationRole
import com.migratrack.domain.model.NotedTrigger
import com.migratrack.domain.model.PainIntensity
import com.migratrack.domain.model.Symptom
import com.migratrack.domain.usecase.DraftIntake
import com.migratrack.domain.usecase.EpisodeDraft
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant

// Fields only grow, with defaults, so an older app on the other device can still read new payloads.

@Serializable
data class SyncEpisode(
    val id: String,
    val startedAt: Long,
    val intensity: Int,
    val region: String? = null,
    val symptoms: List<String> = emptyList(),
    val medications: List<SyncIntake> = emptyList(),
    val source: String = LogSource.QuickLog.name,
    val triggers: List<SyncTrigger> = emptyList(),
    /** When the watch last edited the episode after the phone had it, in epoch milliseconds; null for a new log. */
    val editedAt: Long? = null,
    /** When the episode ended, in epoch milliseconds; null while it goes on. */
    val endedAt: Long? = null,
)

@Serializable
data class SyncIntake(val medicationId: String, val name: String, val dose: String, val takenAt: Long)

@Serializable
data class SyncTrigger(val triggerId: String, val name: String)

@Serializable
data class SyncMedication(val id: String, val name: String, val dose: String)

@Serializable
data class SyncPreset(val intensity: Int, val medications: List<SyncMedication> = emptyList())

/**
 * What the phone sends to the watch. The newest one replaces the one before.
 * [receivedIds] lists the newest ids the phone took in from the watch; it confirms an episode the user deleted on the phone.
 * [isSetUp] is false while the phone shows onboarding. [erasedAt] is when the user last deleted all data, in epoch milliseconds.
 * [trackedSince] is the first tracked day as an ISO date, for example 2026-10-14.
 * [sentAt] orders the contexts, because two channels carry them. It is null from a phone build without it.
 */
@Serializable
data class PhoneContext(
    val preset: SyncPreset,
    val episodes: List<SyncEpisode> = emptyList(),
    val receivedIds: List<String> = emptyList(),
    val isSetUp: Boolean = true,
    val erasedAt: Long? = null,
    val trackedSince: String? = null,
    /** The possible triggers of the baseline, which the watch offers when the user edits an episode. */
    val triggers: List<SyncTrigger> = emptyList(),
    val sentAt: Long? = null,
)

/** What the watch sends to the phone: new episodes, and delete requests from earlier builds that had Undo. */
@Serializable
data class WatchBatch(val episodes: List<SyncEpisode> = emptyList(), val deletedIds: List<String> = emptyList())

internal val SyncJson = Json { ignoreUnknownKeys = true }

internal fun Episode.toSync() = SyncEpisode(
    id = id.value,
    startedAt = startedAt.toEpochMilliseconds(),
    intensity = intensity.value,
    region = region?.name,
    symptoms = symptoms.map { it.name },
    medications = medications.map { SyncIntake(it.medicationId, it.name, it.dose, it.takenAt.toEpochMilliseconds()) },
    source = source.name,
    triggers = triggers.map { SyncTrigger(it.triggerId, it.name) },
    endedAt = endedAt?.toEpochMilliseconds(),
)

/** Null when the payload holds an intensity outside 1–10. */
internal fun SyncEpisode.toDomain(): Episode? {
    if (intensity !in PainIntensity.RANGE) return null
    return Episode(
        id = EpisodeId(id),
        startedAt = Instant.fromEpochMilliseconds(startedAt),
        intensity = PainIntensity(intensity),
        region = CranialRegion.entries.firstOrNull { it.name == region },
        symptoms = symptoms.mapNotNull { name -> Symptom.entries.firstOrNull { it.name == name } }.toSet(),
        medications = medications.map { MedicationIntake(it.medicationId, it.name, it.dose, Instant.fromEpochMilliseconds(it.takenAt)) },
        triggers = triggers.map { NotedTrigger(it.triggerId, it.name) },
        source = LogSource.entries.firstOrNull { it.name == source } ?: LogSource.QuickLog,
        endedAt = endedAt?.let(Instant::fromEpochMilliseconds),
    )
}

/** The fields the watch can edit, in an order that does not depend on how a database stored the lists. */
internal fun Episode.watchEdits() = listOf(
    region,
    symptoms,
    medications.map { it.medicationId }.sorted(),
    triggers.map { it.triggerId }.sorted(),
    endedAt,
)

internal fun EpisodeDraft.toSync() = SyncPreset(
    intensity = intensity.value,
    medications = medications.map { (medication) -> SyncMedication(medication.id, medication.name, medication.dose) },
)

internal fun SyncPreset.toDraft() = EpisodeDraft(
    intensity = PainIntensity(intensity.coerceIn(PainIntensity.RANGE)),
    medications = medications.map { DraftIntake(Medication(it.id, it.name, it.dose, MedicationRole.Acute)) },
)
