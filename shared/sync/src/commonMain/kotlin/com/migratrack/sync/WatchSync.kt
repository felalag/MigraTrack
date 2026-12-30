package com.migratrack.sync

import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.MedicationIntake
import com.migratrack.domain.model.NotedTrigger
import com.migratrack.domain.model.PainIntensity
import com.migratrack.domain.repository.DocumentStore
import com.migratrack.domain.repository.EpisodeRepository
import com.migratrack.domain.repository.SyncOutbox
import com.migratrack.domain.usecase.EpisodeDraft
import com.migratrack.domain.usecase.PresetProvider
import com.migratrack.domain.usecase.ReopenEpisode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * The watch side. The watch keeps a mirror of the phone's recent episodes plus its own unconfirmed ones,
 * and it takes the logging preset from the phone.
 */
class WatchSync(
    private val episodes: EpisodeRepository,
    private val outbox: SyncOutbox,
    private val documents: DocumentStore,
) : PresetProvider {
    private val contextLock = Mutex()

    override suspend fun preset(): EpisodeDraft =
        storedContext()?.preset?.toDraft() ?: EpisodeDraft(PainIntensity.Default)

    /**
     * The preset with the intensity the user chose on the watch, kept within 1–10.
     * It has no medications: the user marks what they took, so the report lists no dose they did not take.
     * @throws IllegalStateException before the watch [isLinked], so that nothing is logged ahead of onboarding on the phone.
     */
    suspend fun draft(intensity: Int): EpisodeDraft {
        check(isLinked()) { "Finish setup in MigraTrack on iPhone first." }
        return preset().copy(
            intensity = PainIntensity(intensity.coerceIn(PainIntensity.RANGE)),
            medications = emptyList(),
        )
    }

    /** The first tracked day on the phone, or null before a context with it arrives. */
    suspend fun trackedSince(): LocalDate? =
        storedContext()?.trackedSince?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    /** True once a context arrived from a phone that finished onboarding. The watch logs only then. */
    suspend fun isLinked(): Boolean = storedContext()?.isSetUp == true

    /** The possible triggers of the phone's baseline, as names the phone stored. */
    suspend fun baselineTriggers(): List<NotedTrigger> =
        storedContext()?.triggers.orEmpty().map { NotedTrigger(it.triggerId, it.name) }

    /**
     * The medications Edit Episode offers for [episode], as id and name: the preset in its order, then the others
     * the episode has. A row keeps its place when the user turns it off, so the next tap does not hit another row.
     */
    suspend fun medicationChoices(episode: Episode): List<Pair<String, String>> =
        (preset().medications.map { (medication) -> medication.id to medication.displayName } + episode.medications.map { it.medicationId to it.displayName })
            .distinctBy { it.first }

    /**
     * [episode] after the user turns a medication on or off. The watch shows no time, so a new intake has none.
     * A medication that is already on keeps all its doses.
     */
    suspend fun withMedication(episode: Episode, medicationId: String, isTaken: Boolean): Episode {
        val taken = episode.medications.any { it.medicationId == medicationId }
        if (!isTaken) return episode.copy(medications = episode.medications.filter { it.medicationId != medicationId })
        val medication = preset().medications.firstOrNull { it.medication.id == medicationId }?.medication
        if (taken || medication == null) return episode
        val intake = MedicationIntake(medication.id, medication.name, medication.dose, episode.startedAt)
        return episode.copy(medications = episode.medications + intake)
    }

    /**
     * Mirrors the phone. An episode in the context, or its id in the received list, confirms that the phone
     * took it in, so it leaves the outbox. Episodes the context does not list go away, unless they still wait in the outbox.
     * Delete All Data on the phone also takes out the waiting episodes that started before it.
     * A context older than the last one changes nothing: the two channels can deliver out of order.
     */
    suspend fun applyContext(json: String) = contextLock.withLock {
        val context = SyncJson.decodeFromString(PhoneContext.serializer(), json)
        val lastSentAt = storedContext()?.sentAt
        if (context.sentAt != null && lastSentAt != null && context.sentAt < lastSentAt) return@withLock
        documents.write(CONTEXT, json)
        val incoming = context.episodes.mapNotNull { it.toDomain() }
        val incomingById = incoming.associateBy { it.id }
        val received = context.receivedIds.map(::EpisodeId).toSet()
        val local = episodes.observeAll().first().associateBy { it.id }
        val edited = readEdited()
        val erasedAt = context.erasedAt?.let(Instant::fromEpochMilliseconds)
        val erased = if (erasedAt == null) emptySet() else local.values.filter { it.startedAt < erasedAt }.map { it.id }.toSet()
        val confirmed = outbox.pending().filter { id ->
            val phoneCopy = incomingById[id]
            when {
                id in erased -> true
                // An edit waits until the phone's copy shows it, or until the phone deleted the episode.
                id.value in edited -> if (phoneCopy == null) id in received else phoneCopy.watchEdits() == local[id]?.watchEdits()
                else -> phoneCopy != null || id in received
            }
        }
        outbox.remove(confirmed)
        writeEdited(edited - confirmed.map { it.value }.toSet())
        val pending = outbox.pending().toSet()
        val keep = incomingById.keys + pending
        local.values.filter { it.id !in keep }.forEach { episodes.delete(it.id) }
        // A waiting edit stays on the watch until the phone confirms it.
        incoming.filter { it.id !in pending }.forEach { episodes.add(it) }
    }

    /** Remembers an episode logged on the watch until a phone context lists it. */
    suspend fun queue(episode: Episode) = outbox.enqueue(episode.id)

    /**
     * Saves an edit of [episode] and queues it for the phone. The edit carries [at] even while the first log still
     * waits, because the phone may already have that log without the watch knowing it.
     */
    suspend fun edit(episode: Episode, at: Instant) {
        episodes.add(episode)
        if (episode.id !in outbox.pending()) outbox.enqueue(episode.id)
        writeEdited(readEdited() + (episode.id.value to at.toEpochMilliseconds()))
    }

    /** Takes back the end of [ended] under the rules of [ReopenEpisode], and queues the change for the phone. */
    suspend fun reopen(ended: Episode, clock: Clock) {
        ReopenEpisode(episodes, clock)(ended)
        val stored = episodes.find(ended.id) ?: return
        if (stored.endedAt == null) edit(stored, clock.now())
    }

    /** JSON for WatchConnectivity, or null when nothing waits. */
    suspend fun pendingBatch(): String? {
        val pending = outbox.pending().toSet()
        val waiting = episodes.observeAll().first().filter { it.id in pending }
        // An id without its episode cannot be sent; dropping it keeps the outbox from growing.
        outbox.remove(pending - waiting.map { it.id }.toSet())
        // Only builds with Undo wrote delete requests. One still stored after an update must reach the phone.
        val deleted = readDeleted()
        if (waiting.isEmpty() && deleted.isEmpty()) return null
        val edited = readEdited()
        val sent = waiting.map { it.toSync().copy(editedAt = edited[it.id.value]) }
        return SyncJson.encodeToString(WatchBatch.serializer(), WatchBatch(sent, deleted))
    }

    /**
     * Call when WatchConnectivity confirms the transfer of [batch]. It clears the delete requests only:
     * a finished transfer does not prove that the phone app stored the episodes, so they wait for a context.
     */
    suspend fun markDelivered(batch: String) {
        val delivered = SyncJson.decodeFromString(WatchBatch.serializer(), batch)
        writeDeleted(readDeleted() - delivered.deletedIds.toSet())
    }

    private suspend fun storedContext(): PhoneContext? =
        documents.read(CONTEXT)?.let { SyncJson.decodeFromString(PhoneContext.serializer(), it) }

    private suspend fun readEdited(): Map<String, Long> =
        documents.read(EDITED)?.let { SyncJson.decodeFromString(EditTimes, it) }.orEmpty()

    private suspend fun writeEdited(times: Map<String, Long>) = documents.write(EDITED, SyncJson.encodeToString(EditTimes, times))

    private suspend fun readDeleted(): List<String> =
        documents.read(DELETED)?.let { SyncJson.decodeFromString(IdList, it) }.orEmpty()

    private suspend fun writeDeleted(ids: List<String>) =
        documents.write(DELETED, SyncJson.encodeToString(IdList, ids.distinct()))

    internal companion object {
        private const val CONTEXT = "phone-context"
        const val DELETED = "deleted-episode-ids"
        private const val EDITED = "edited-episode-times"
        private val IdList = ListSerializer(String.serializer())
        private val EditTimes = MapSerializer(String.serializer(), Long.serializer())
    }
}
