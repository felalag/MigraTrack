package com.migratrack.domain.usecase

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
import com.migratrack.domain.model.Trigger
import com.migratrack.domain.model.TriggerCategory
import com.migratrack.domain.repository.CatalogRepository
import com.migratrack.domain.repository.EpisodeRepository
import com.migratrack.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** One dose in the form. A second dose of the same medication is a second entry. */
data class DraftIntake(
    val medication: Medication,
    /** Null until the user enters a time; the dose then counts from the start of the episode. */
    val takenAt: Instant? = null,
)

/** The editable state of the Log Episode and Edit Episode forms. */
data class EpisodeDraft(
    val intensity: PainIntensity,
    val region: CranialRegion? = null,
    val symptoms: Set<Symptom> = emptySet(),
    val medications: List<DraftIntake> = emptyList(),
    /** Possible triggers the user noted. The preset has none: it holds what is usual, and a trigger is a fact of one episode. */
    val triggers: List<Trigger> = emptyList(),
    /** Null means "now": a new episode starts at the moment the user saves it. */
    val startedAt: Instant? = null,
    /** Null while the episode goes on. */
    val endedAt: Instant? = null,
) {
    /** As [Episode.isOngoing]. A draft without a start starts at the save, so it goes on. */
    fun isOngoing(now: Instant): Boolean = endedAt == null && (startedAt == null || now - startedAt < Episode.ONGOING_WINDOW)
}

/** A new episode cannot start while [episode] goes on; the user ends it first. */
class EpisodeInProgress(val episode: Episode) : IllegalStateException("Episode ${episode.id.value} is in progress")

/**
 * Saves a new episode. A start in the future becomes now; medications without a time count as taken at the start.
 * @throws EpisodeInProgress while another episode goes on.
 */
class LogEpisode(
    private val episodes: EpisodeRepository,
    private val clock: Clock,
    private val newId: () -> String = { Uuid.random().toString() },
) {
    suspend operator fun invoke(draft: EpisodeDraft, source: LogSource = LogSource.App): Episode {
        val now = clock.now()
        episodes.observeAll().first().firstOrNull { it.isOngoing(now) }?.let { throw EpisodeInProgress(it) }
        val startedAt = minOf(draft.startedAt ?: now, now)
        val episode = Episode(
            id = EpisodeId(newId()),
            startedAt = startedAt,
            intensity = draft.intensity,
            region = draft.region,
            symptoms = draft.symptoms,
            medications = draft.medications.map { it.toIntake(startedAt, now) },
            triggers = draft.triggers.map { NotedTrigger(it.id, it.name) },
            source = source,
            endedAt = draft.endedAt?.let { endBetween(it, startedAt, now) },
        )
        episodes.add(episode)
        return episode
    }
}

private fun DraftIntake.toIntake(startedAt: Instant, now: Instant) =
    MedicationIntake(medication.id, medication.name, medication.dose, takenAt?.let { minOf(it, now) } ?: startedAt)

/** An end before the start would make a negative duration, and an end after now has not happened yet. */
private fun endBetween(end: Instant, start: Instant, now: Instant): Instant = maxOf(minOf(end, now), start)

/** Ends an ongoing episode now, as [Episode.ended] describes. */
class EndEpisode(
    private val episodes: EpisodeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: EpisodeId): Episode? {
        val episode = episodes.find(id) ?: return null
        return episode.ended(clock.now()).also { if (it != episode) episodes.add(it) }
    }
}

/** Takes back [EndEpisode], unless the end changed since or another episode goes on. */
class ReopenEpisode(
    private val episodes: EpisodeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(ended: Episode) {
        val stored = episodes.find(ended.id) ?: return
        // The store keeps milliseconds, and the clock is finer.
        if (stored.endedAt?.toEpochMilliseconds() != ended.endedAt?.toEpochMilliseconds()) return
        val now = clock.now()
        if (episodes.observeAll().first().none { it.isOngoing(now) }) episodes.add(stored.copy(endedAt = null))
    }
}

/**
 * Saves the edited form over an episode. The id and the source stay, so the watch copy and the export follow the edit.
 * A medication with a time keeps it when the start moves; one without a time follows the start.
 */
class UpdateEpisode(
    private val episodes: EpisodeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(original: Episode, draft: EpisodeDraft): Episode {
        val now = clock.now()
        val startedAt = minOf(draft.startedAt ?: original.startedAt, now)
        val updated = original.copy(
            startedAt = startedAt,
            intensity = draft.intensity,
            region = draft.region,
            symptoms = draft.symptoms,
            medications = draft.medications.map { it.toIntake(startedAt, now) },
            triggers = draft.triggers.map { NotedTrigger(it.id, it.name) },
            endedAt = draft.endedAt?.let { endBetween(it, startedAt, now) },
        )
        episodes.add(updated)
        return updated
    }
}

/**
 * The form state for editing this episode. Medications and triggers keep the names they were logged with;
 * the catalog adds the other details when it still has the entry.
 */
fun Episode.toDraft(catalog: List<Medication>, triggerCatalog: List<Trigger>): EpisodeDraft {
    val byId = catalog.associateBy { it.id }
    val triggersById = triggerCatalog.associateBy { it.id }
    return EpisodeDraft(
        intensity = intensity,
        region = region,
        symptoms = symptoms,
        medications = medications.map { intake ->
            val known = byId[intake.medicationId]
            DraftIntake(
                medication = Medication(
                    id = intake.medicationId,
                    name = intake.name,
                    dose = intake.dose,
                    role = known?.role ?: MedicationRole.Acute,
                    isCustom = known?.isCustom ?: false,
                    catalogDose = known?.catalogDose,
                ),
                takenAt = enteredTime(intake),
            )
        },
        triggers = triggers.map { noted ->
            triggersById[noted.triggerId]?.copy(name = noted.name)
                ?: Trigger(noted.triggerId, noted.name, category = TriggerCategory.Custom, isCustom = true)
        },
        startedAt = startedAt,
        endedAt = endedAt,
    )
}

/** The usual intensity and acute medications. The phone builds the draft; the watch receives a copy. */
fun interface PresetProvider {
    suspend fun preset(): EpisodeDraft
}

/**
 * Builds the draft that pre-fills the Log Episode form: the typical intensity and the acute medications
 * of the treatment blueprint.
 */
class GetLoggingPreset(
    private val profiles: ProfileRepository,
    private val catalog: CatalogRepository,
) : PresetProvider {
    suspend operator fun invoke(): EpisodeDraft = preset()

    override suspend fun preset(): EpisodeDraft {
        val baseline = profiles.baseline() ?: return EpisodeDraft(PainIntensity.Default)
        val acute = catalog.medications().filter {
            it.role == MedicationRole.Acute && it.id in baseline.medicationIds
        }
        return EpisodeDraft(intensity = baseline.typicalIntensity, medications = acute.map(::DraftIntake))
    }
}

/** One-tap logging for the iPhone App Shortcut. It saves no medications: the user did not confirm that they took them. */
class QuickLogEpisode(
    private val profiles: ProfileRepository,
    private val preset: PresetProvider,
    private val logEpisode: LogEpisode,
) {
    /** @return null before onboarding, when there is no preset to log and the app still shows the welcome screen. */
    suspend operator fun invoke(): Episode? {
        if (profiles.baseline() == null) return null
        return logEpisode(preset.preset().copy(medications = emptyList()), LogSource.QuickLog)
    }
}
