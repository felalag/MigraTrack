package com.migratrack.app

import kotlinx.coroutines.flow.first
import kotlin.coroutines.cancellation.CancellationException

/**
 * Swift entry point for logging without the UI. App Intents use it now;
 * the watch complication and Control Center control will call the same use case.
 */
object QuickLogBridge {
    /** True while an episode goes on; Siri then asks the user to end it instead of logging a new one. */
    @Throws(IllegalStateException::class, CancellationException::class)
    suspend fun isEpisodeInProgress(): Boolean = appGraph.episodes.observeAll().first().any { it.isOngoing(appGraph.clock.now()) }

    /** Logs an episode with the typical intensity and returns that intensity, or null before onboarding. */
    @Throws(IllegalStateException::class, CancellationException::class)
    suspend fun logEpisode(): Int? = appGraph.quickLog()?.intensity?.value
}
