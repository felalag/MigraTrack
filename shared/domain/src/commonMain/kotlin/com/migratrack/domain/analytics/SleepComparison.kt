package com.migratrack.domain.analytics

import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.SleepNight
import com.migratrack.domain.model.SleepPhase
import com.migratrack.domain.platform.NightEnd
import com.migratrack.domain.platform.NightStart
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

object SleepNights {
    // A nap after the night must not move the time when the user woke.
    private val NAP_GAP = 2.hours

    /** Each night by the day when it ends. Of two sources, the one with more sleep counts; a sum counts the night twice. */
    fun of(phases: List<SleepPhase>, timeZone: TimeZone): Map<LocalDate, SleepNight> =
        phases.groupBy { it.night(timeZone) }.mapNotNull { (date, night) ->
            val best = night.groupBy { it.source }.values.maxBy { source -> source.asleep() }
            if (date == null || best.asleep() == Duration.ZERO) null else date to best.toNight()
        }.toMap()

    private fun SleepPhase.night(timeZone: TimeZone): LocalDate? {
        val from = start.toLocalDateTime(timeZone)
        val to = end.toLocalDateTime(timeZone)
        return when {
            from.time < NightEnd -> from.date
            from.time >= NightStart || to.date > from.date || to.time > NightStart -> from.date.plus(DatePeriod(days = 1))
            else -> null
        }
    }

    private fun List<SleepPhase>.asleep(): Duration = filter { it.isAsleep }.total()

    private fun List<SleepPhase>.total(): Duration = fold(Duration.ZERO) { sum, phase -> sum + (phase.end - phase.start) }

    private fun List<SleepPhase>.toNight(): SleepNight {
        val blocks = mutableListOf<MutableList<SleepPhase>>()
        for (phase in filter { it.isAsleep }.sortedBy { it.start }) {
            val last = blocks.lastOrNull()
            if (last != null && phase.start - last.maxOf { it.end } < NAP_GAP) last += phase else blocks += mutableListOf(phase)
        }
        return SleepNight(
            asleep = asleep(),
            awake = filterNot { it.isAsleep }.takeIf { it.isNotEmpty() }?.total(),
            wokeAt = blocks.maxBy { it.total() }.maxOf { it.end },
        )
    }
}

data class NightStats(val nights: Int, val averageAsleep: Duration?, val averageAwake: Duration?, val shortNights: Int)

data class SleepComparison(
    val beforeMigraine: NightStats,
    val beforePainFree: NightStats,
    val median: Duration,
    /** Tracked days of the range without a recorded night. */
    val missingNights: Int,
) {
    val isMeaningful: Boolean get() = beforeMigraine.nights >= MIN_NIGHTS && beforePainFree.nights >= MIN_NIGHTS

    companion object {
        /** An estimate: with fewer nights one unusual night decides the averages. It is not a medical value. */
        const val MIN_NIGHTS = 5

        /** A night this much below the median is short: the deviation tells more than the hours of sleep. */
        val SHORT_BY = 1.hours

        /** Null without a recorded night in [range]. */
        fun of(nights: Map<LocalDate, SleepNight>, episodes: List<Episode>, range: ClosedRange<LocalDate>, timeZone: TimeZone, trackedSince: LocalDate): SleepComparison? {
            val inRange = nights.filterKeys { it in range }
            if (inRange.isEmpty()) return null
            val migraine = MigraineDays(episodes, timeZone, trackedSince)
            val median = inRange.values.map { it.asleep }.median()

            fun stats(selected: List<SleepNight>) = NightStats(
                nights = selected.size,
                averageAsleep = selected.map { it.asleep }.average(),
                averageAwake = selected.mapNotNull { it.awake }.average(),
                shortNights = selected.count { it.asleep <= median - SHORT_BY },
            )
            // A migraine that runs through the night changes the sleep, so only a night before its start counts.
            val beforeMigraine = inRange.filter { (date, night) ->
                migraine.episodesOn(date).let { on -> on.isNotEmpty() && on.all { it.startedAt >= night.wokeAt } }
            }
            val beforePainFree = inRange.filterKeys { migraine.isTracked(it) && !migraine.isMigraineDay(it) }
            return SleepComparison(
                beforeMigraine = stats(beforeMigraine.values.toList()),
                beforePainFree = stats(beforePainFree.values.toList()),
                median = median,
                missingNights = range.days().count { migraine.isTracked(it) && it !in inRange },
            )
        }

        private fun List<Duration>.median(): Duration = sorted().let { (it[(size - 1) / 2] + it[size / 2]) / 2 }
    }
}
