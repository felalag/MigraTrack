package com.migratrack.sync

import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.repository.CatalogRepository
import com.migratrack.domain.repository.DocumentStore
import com.migratrack.domain.repository.EpisodeRepository
import com.migratrack.domain.repository.LocalDataEraser
import com.migratrack.domain.repository.ProfileRepository
import com.migratrack.domain.usecase.PresetProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

/** The phone side: builds the context for the watch and applies the batches the watch sends. */
class PhoneSync(
    private val episodes: EpisodeRepository,
    private val profiles: ProfileRepository,
    private val catalog: CatalogRepository,
    private val preset: PresetProvider,
    private val documents: DocumentStore,
    private val eraser: LocalDataEraser,
    private val clock: Clock,
) {
    private val receivedChanges = MutableStateFlow(0)
    private val sentAtLock = Mutex()

    /**
     * A new context after every change to the episodes, the preset, the tracking start, or the ids received from the watch.
     * Delete All Data changes the episodes and the preset, so its erase time goes out without a trigger of its own.
     */
    fun contexts(): Flow<String> =
        combine(episodes.observeAll(), profiles.observeBaseline(), profiles.observeUser(), catalog.observeMedications(), receivedChanges) { all, _, _, _, _ -> all }
            .map { all -> build(all) }
            .distinctUntilChanged()
            .map { encode(it, nextSentAt()) }

    suspend fun context(): String {
        // Taken before the read, so a context never claims to be newer than its data.
        val sentAt = nextSentAt()
        return encode(build(episodes.observeAll().first()), sentAt)
    }

    /**
     * Adds the episodes the phone does not have and deletes the ones an earlier watch build undid.
     * Batches can arrive twice and out of order with a delete, so both steps are idempotent.
     * An id the phone took in once is never added again: the user may have deleted that episode here since.
     * An edit from the watch replaces only the fields the watch edits, and each edit applies once,
     * so a batch that arrives again does not undo an edit made on the phone since.
     * Before onboarding the phone takes in nothing, and the watch keeps its episodes until a later batch.
     * Episodes that started before Delete All Data stay deleted, also from a batch that was on its way.
     * @return the number of episodes added.
     */
    suspend fun receive(batch: String): Int {
        if (profiles.baseline() == null) return 0
        val decoded = SyncJson.decodeFromString<WatchBatch>(batch)
        val received = readReceived()
        val known = episodes.observeAll().first().map { it.id }.toSet()
        val erasedAt = eraser.erasedAt()
        val fresh = decoded.episodes.mapNotNull { it.toDomain() }
            .filter { it.id !in known && it.id.value !in received && it.id.value !in decoded.deletedIds }
            .filter { erasedAt == null || it.startedAt >= erasedAt }
        fresh.forEach { episodes.add(it) }
        applyEdits(decoded.episodes.filter { EpisodeId(it.id) in known && it.id !in decoded.deletedIds })
        decoded.deletedIds.map(::EpisodeId).filter { it in known }.forEach { episodes.delete(it) }
        writeReceived(received + decoded.episodes.map { it.id } + decoded.deletedIds)
        receivedChanges.value++
        return fresh.size
    }

    private suspend fun applyEdits(edits: List<SyncEpisode>) {
        val applied = readAppliedEdits()
        val newer = edits.filter { edit -> edit.editedAt != null && edit.editedAt > (applied[edit.id] ?: Long.MIN_VALUE) }
        for (edit in newer) {
            val incoming = edit.toDomain() ?: continue
            val stored = episodes.find(incoming.id) ?: continue
            episodes.add(
                stored.copy(
                    region = incoming.region,
                    symptoms = incoming.symptoms,
                    medications = incoming.medications,
                    triggers = incoming.triggers,
                    endedAt = incoming.endedAt,
                ),
            )
        }
        if (newer.isNotEmpty()) {
            writeAppliedEdits(applied + newer.associate { it.id to requireNotNull(it.editedAt) })
        }
    }

    // The watch shows a 30-day ring and the current month; 60 days covers both with room to spare.
    private suspend fun build(all: List<Episode>): PhoneContext {
        val since = clock.now() - CONTEXT_DAYS.days
        return PhoneContext(
            preset = preset.preset().toSync(),
            episodes = all.filter { it.startedAt >= since }.map { it.toSync() },
            receivedIds = readReceived(),
            isSetUp = profiles.baseline() != null,
            erasedAt = eraser.erasedAt()?.toEpochMilliseconds(),
            trackedSince = profiles.user()?.memberSince?.toString(),
            triggers = baselineTriggers(),
        )
    }

    private fun encode(context: PhoneContext, sentAt: Long): String =
        SyncJson.encodeToString(PhoneContext.serializer(), context.copy(sentAt = sentAt))

    /** The time, but always after the last one, so that a clock set back does not make the watch ignore the phone. */
    private suspend fun nextSentAt(): Long = sentAtLock.withLock {
        val last = documents.read(SENT_AT)?.toLongOrNull() ?: Long.MIN_VALUE
        maxOf(clock.now().toEpochMilliseconds(), last + 1).also { documents.write(SENT_AT, it.toString()) }
    }

    private suspend fun baselineTriggers(): List<SyncTrigger> {
        val ids = profiles.baseline()?.triggerIds.orEmpty()
        return catalog.triggers().filter { it.id in ids }.map { SyncTrigger(it.id, it.name) }
    }

    private suspend fun readAppliedEdits(): Map<String, Long> =
        documents.read(APPLIED_EDITS)?.let { SyncJson.decodeFromString(EditTimes, it) }.orEmpty()

    // Only recent episodes can be edited on the watch, so the newest entries are the only ones that matter.
    private suspend fun writeAppliedEdits(times: Map<String, Long>) =
        documents.write(APPLIED_EDITS, SyncJson.encodeToString(EditTimes, times.entries.toList().takeLast(MAX_RECEIVED_IDS).associate { it.toPair() }))

    private suspend fun readReceived(): List<String> =
        documents.read(RECEIVED)?.let { SyncJson.decodeFromString(IdList, it) }.orEmpty()

    // The watch clears its outbox within a few batches, so the newest ids are the only ones that matter.
    private suspend fun writeReceived(ids: List<String>) =
        documents.write(RECEIVED, SyncJson.encodeToString(IdList, ids.distinct().takeLast(MAX_RECEIVED_IDS)))

    companion object {
        const val CONTEXT_DAYS = 60
        const val MAX_RECEIVED_IDS = 200
        private const val RECEIVED = "received-watch-episode-ids"
        private const val SENT_AT = "context-sent-at"
        private const val APPLIED_EDITS = "applied-watch-edits"
        private val IdList = ListSerializer(String.serializer())
        private val EditTimes = MapSerializer(String.serializer(), Long.serializer())
    }
}
