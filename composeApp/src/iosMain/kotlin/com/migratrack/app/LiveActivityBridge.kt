package com.migratrack.app

import com.migratrack.domain.model.EpisodeId
import kotlin.math.roundToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.toNSDate
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970

/** The episode that a Live Activity shows. */
class OngoingEpisode(val id: String, val startedAt: NSDate) {
    /** An activity shows the start it was made with, so an edit to the start needs a new activity. */
    fun isShownBy(episodeId: String, startedAt: NSDate): Boolean =
        episodeId == id && startedAt.epochMilliseconds() == this.startedAt.epochMilliseconds()

    // ActivityKit gives back a decoded copy of the start, so compare at the precision of the episode store.
    private fun NSDate.epochMilliseconds(): Long = (timeIntervalSince1970 * 1000).roundToLong()
}

/** Swift entry point for the Live Activity of an ongoing episode. */
object LiveActivityBridge {
    private val scope = MainScope()

    /** Calls [onChange] on the main thread with the ongoing episode, or null, now and after every change to the episodes. */
    fun observeOngoing(onChange: (OngoingEpisode?) -> Unit) {
        scope.launch {
            appGraph.episodes.observeAll()
                .map { all -> all.firstOrNull { it.isOngoing(appGraph.clock.now()) } }
                .map { it?.id?.value to it?.startedAt }
                .distinctUntilChanged()
                .collect { (id, startedAt) -> onChange(if (id != null && startedAt != null) OngoingEpisode(id, startedAt.toNSDate()) else null) }
        }
    }

    /** Ends the episode now. The flow of [observeOngoing] then reports null, which ends the Live Activity. */
    @Throws(IllegalStateException::class, CancellationException::class)
    suspend fun end(id: String) {
        appGraph.endEpisode(EpisodeId(id))
    }
}
