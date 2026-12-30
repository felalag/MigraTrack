package com.migratrack.domain.model

import kotlin.time.Duration
import kotlin.time.Instant

/** Last night's sleep as the platform health store reports it. */
data class SleepSummary(
    val deep: Duration,
    val core: Duration,
    val rem: Duration,
) {
    val asleep: Duration get() = deep + core + rem
}

/** One recorded phase of a night. [source] is the app that recorded it: two apps can record the same night. */
data class SleepPhase(val source: String, val start: Instant, val end: Instant, val isAsleep: Boolean)

/** [awake] is null when the source records no awake time. */
data class SleepNight(val asleep: Duration, val awake: Duration?, val wokeAt: Instant)
