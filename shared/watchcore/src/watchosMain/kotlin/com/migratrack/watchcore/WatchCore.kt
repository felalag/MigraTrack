package com.migratrack.watchcore

import com.migratrack.data.AppleDatabase
import com.migratrack.data.LocalStore
import com.migratrack.domain.analytics.SummaryCalculator
import com.migratrack.domain.model.CranialRegion
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.LogSource
import com.migratrack.domain.model.MedicationIntake
import com.migratrack.domain.model.Symptom
import com.migratrack.domain.usecase.LogEpisode
import com.migratrack.sync.WatchSync
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toNSDate
import kotlinx.datetime.todayIn
import platform.Foundation.NSBundle
import platform.Foundation.NSDate
import kotlin.time.Clock

/** What the watch app and the complication show. */
data class WatchStatus(
    val painFreeDays: Int,
    /** Tracked days of the 30-day window, fewer than 30 in the first month of tracking. */
    val trackedDays: Int,
    /** The intensity the logger starts at: the typical intensity from the phone. */
    val presetIntensity: Int,
    /** When the last episode started; null when none is logged. */
    val lastEpisodeStartedAt: NSDate?,
    /** False until a context arrives from a phone that finished onboarding; the watch does not log until then. */
    val isLinked: Boolean,
    /** The episode that goes on, and when it started; null when none does. */
    val ongoingEpisodeId: String? = null,
    val ongoingSince: NSDate? = null,
)

/** An episode the watch just saved, for the Episode logged screen and the Siri answer. */
data class WatchEpisode(
    val id: String,
    val intensity: Int,
    /** The medications saved with it, for example "Ibuprofen 400mg, Sumatriptan 50mg"; empty when none. */
    val medications: String,
)

/** One row of the Edit Episode list on the watch. */
data class WatchChoice(val id: String, val name: String, val isSelected: Boolean)

/**
 * What the watch can change on an episode. Medications and triggers offer the phone's preset and baseline plus
 * what the episode already has. [region] and [symptoms] hold enum names, which the watch names in its own catalog.
 */
data class WatchEpisodeDetails(
    val id: String,
    val medications: List<WatchChoice>,
    val region: String?,
    val symptoms: List<String>,
    val triggers: List<WatchChoice>,
)

/**
 * Swift entry point on the watch. The app and the complication extension both open
 * the database in the App Group container, so a log in the app shows in the complication.
 * The group id comes from the MigraTrackAppGroup key of Info.plist, which Config.xcconfig fills in.
 */
object WatchCore {
    private val clock = Clock.System
    private val store by lazy {
        val group = NSBundle.mainBundle.objectForInfoDictionaryKey("MigraTrackAppGroup") as? String
        LocalStore(AppleDatabase.driver(group?.let(AppleDatabase::appGroupDirectory)))
    }
    private val sync by lazy { WatchSync(store.episodes, store.outbox, store.documents) }
    private val logEpisode by lazy { LogEpisode(store.episodes, clock) }
    private var lastEnded: Episode? = null

    @Throws(Exception::class)
    suspend fun status(): WatchStatus {
        val zone = TimeZone.currentSystemDefault()
        val all = store.episodes.observeAll().first()
        val today = clock.todayIn(zone)
        val summary = SummaryCalculator.calculate(all, today, zone, trackedSince = sync.trackedSince() ?: today)
        val ongoing = all.firstOrNull { it.isOngoing(clock.now()) }
        return WatchStatus(
            painFreeDays = summary.painFreeDays,
            trackedDays = summary.trackedDays,
            lastEpisodeStartedAt = summary.lastEpisode?.startedAt?.toNSDate(),
            presetIntensity = sync.preset().intensity.value,
            isLinked = sync.isLinked(),
            ongoingEpisodeId = ongoing?.id?.value,
            ongoingSince = ongoing?.startedAt?.toNSDate(),
        )
    }

    /** Ends the episode now, as End Episode on the iPhone does, and queues the end for the phone. */
    @Throws(Exception::class)
    suspend fun endEpisode(id: String) {
        edit(id) { it.ended(clock.now()) }
        lastEnded = store.episodes.find(EpisodeId(id))
    }

    /** Undo for the last [endEpisode] of this app run. */
    @Throws(Exception::class)
    suspend fun undoEnd() {
        lastEnded?.let { sync.reopen(it, clock) }
        lastEnded = null
    }

    /** Saves an episode with [intensity] and queues it for the phone. [withMedications] adds the phone's preset medications. */
    @Throws(Exception::class)
    suspend fun log(intensity: Int, withMedications: Boolean): WatchEpisode {
        val episode = logEpisode(sync.draft(intensity, withMedications), LogSource.App)
        sync.queue(episode)
        return episode.toWatch()
    }

    /** The regions and the symptoms in the order of the iPhone form, as enum names. */
    val regions: List<String> = CranialRegion.entries.map { it.name }
    val symptoms: List<String> = Symptom.entries.map { it.name }

    /** Null when the episode is gone, for example after Delete All Data on the phone. */
    @Throws(Exception::class)
    suspend fun details(id: String): WatchEpisodeDetails? {
        val episode = store.episodes.find(EpisodeId(id)) ?: return null
        val taken = episode.medications.map { it.medicationId }.toSet()
        val medications = sync.medicationChoices(episode)
        val noted = episode.triggers.map { it.triggerId }.toSet()
        val triggers = (sync.baselineTriggers() + episode.triggers).distinctBy { it.triggerId }
        return WatchEpisodeDetails(
            id = id,
            medications = medications.map { (medicationId, name) -> WatchChoice(medicationId, name, medicationId in taken) },
            region = episode.region?.name,
            symptoms = episode.symptoms.sortedBy { it.ordinal }.map { it.name },
            triggers = triggers.map { WatchChoice(it.triggerId, it.name, it.triggerId in noted) },
        )
    }

    /** A medication the user took counts as taken at the start of the episode, as on the iPhone. */
    @Throws(Exception::class)
    suspend fun setMedication(id: String, medicationId: String, isTaken: Boolean) = edit(id) { episode ->
        val others = episode.medications.filter { it.medicationId != medicationId }
        val medication = sync.preset().medications.firstOrNull { it.id == medicationId }
        val intake = episode.medications.firstOrNull { it.medicationId == medicationId }
            ?: medication?.let { MedicationIntake(it.id, it.name, it.dose, episode.startedAt) }
        episode.copy(medications = if (isTaken && intake != null) others + intake else others)
    }

    /** Null clears the region. */
    @Throws(Exception::class)
    suspend fun setRegion(id: String, region: String?) = edit(id) { episode ->
        episode.copy(region = CranialRegion.entries.firstOrNull { it.name == region })
    }

    @Throws(Exception::class)
    suspend fun setSymptom(id: String, symptom: String, isOn: Boolean) = edit(id) { episode ->
        val value = Symptom.entries.firstOrNull { it.name == symptom } ?: return@edit episode
        episode.copy(symptoms = if (isOn) episode.symptoms + value else episode.symptoms - value)
    }

    @Throws(Exception::class)
    suspend fun setTrigger(id: String, triggerId: String, isNoted: Boolean) = edit(id) { episode ->
        val others = episode.triggers.filter { it.triggerId != triggerId }
        val trigger = (sync.baselineTriggers() + episode.triggers).firstOrNull { it.triggerId == triggerId }
        episode.copy(triggers = if (isNoted && trigger != null) others + trigger else others)
    }

    private suspend fun edit(id: String, change: suspend (Episode) -> Episode) {
        val episode = store.episodes.find(EpisodeId(id)) ?: return
        val changed = change(episode)
        if (changed != episode) sync.edit(changed, clock.now())
    }

    @Throws(Exception::class)
    suspend fun applyPhoneContext(json: String) = sync.applyContext(json)

    /** JSON to send over WatchConnectivity, or null when nothing waits. */
    @Throws(Exception::class)
    suspend fun pendingBatch(): String? = sync.pendingBatch()

    @Throws(Exception::class)
    suspend fun markDelivered(batch: String) = sync.markDelivered(batch)

    private fun Episode.toWatch() = WatchEpisode(id.value, intensity.value, medications.joinToString(", ") { it.displayName })
}
