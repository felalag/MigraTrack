package com.migratrack.domain.analytics

import com.migratrack.domain.model.Episode
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration

/** The periods of the user. Day 1 is the first day of menstruation, and the day before it is day −1. */
class MenstrualCycles(flowDays: Set<LocalDate>) {
    /** The first day of each period. A day of flow within [SAME_PERIOD_DAYS] of the last one belongs to the same period. */
    val starts: List<LocalDate> = flowDays.sorted().let { days ->
        days.filterIndexed { index, day -> index == 0 || days[index - 1].daysUntil(day) > SAME_PERIOD_DAYS }
    }

    /** The days −2 and −1 of the next period, else the day of the running cycle. Null when no period is near enough. */
    fun dayOf(date: LocalDate): Int? {
        val untilNext = starts.firstOrNull { it > date }?.let(date::daysUntil)
        if (untilNext != null && untilNext <= -WINDOW.first) return -untilNext
        val sinceStart = starts.lastOrNull { it <= date }?.daysUntil(date) ?: return null
        return (sinceStart + 1).takeIf { it <= LONGEST_CYCLE }
    }

    companion object {
        /** The days of the ICHD-3 criterion for menstrual migraine. There is no day 0. */
        val WINDOW = -2..3

        const val SAME_PERIOD_DAYS = 10

        /** After this day a period is probably missing in the data, so the day of the cycle is unknown. */
        const val LONGEST_CYCLE = 35
    }
}

data class DayGroupStats(
    val days: Int,
    val migraineDays: Int,
    /** The averages are of the episodes that start on these days. */
    val averageIntensity: Double?,
    val averageDuration: Duration?,
    val intakesPerEpisode: Double?,
)

data class CycleComparison(
    /** The periods whose days −2 to 3 all lie in the range and are tracked. */
    val completeCycles: Int,
    val cyclesWithMigraine: Int,
    val window: DayGroupStats,
    val otherDays: DayGroupStats,
) {
    val isMeaningful: Boolean get() = completeCycles >= MIN_CYCLES

    companion object {
        const val MIN_CYCLES = 3

        fun of(cycles: MenstrualCycles, episodes: List<Episode>, range: ClosedRange<LocalDate>, timeZone: TimeZone, trackedSince: LocalDate): CycleComparison {
            val migraine = MigraineDays(episodes, timeZone, trackedSince)
            val windows = cycles.starts
                .map { start -> (start.minus(DatePeriod(days = 2))..start.plus(DatePeriod(days = 2))).days().toList() }
                .filter { days -> days.all { it in range && migraine.isTracked(it) } }
            val inWindow = windows.flatten().toSet()
            val others = range.days()
                .filter { migraine.isTracked(it) && cycles.dayOf(it)?.let { day -> day !in MenstrualCycles.WINDOW } == true }
                .toSet()

            fun stats(days: Set<LocalDate>): DayGroupStats {
                val started = episodes.filter { it.startedAt.toLocalDateTime(timeZone).date in days }
                val durations = started.mapNotNull { episode -> episode.endedAt?.minus(episode.startedAt) }
                return DayGroupStats(
                    days = days.size,
                    migraineDays = days.count(migraine::isMigraineDay),
                    averageIntensity = started.averageIntensity(),
                    averageDuration = durations.average(),
                    intakesPerEpisode = started.takeIf { it.isNotEmpty() }?.map { it.medications.size }?.average(),
                )
            }
            return CycleComparison(windows.size, windows.count { it.any(migraine::isMigraineDay) }, stats(inWindow), stats(others))
        }
    }
}

internal fun List<Duration>.average(): Duration? = if (isEmpty()) null else reduce(Duration::plus) / size
