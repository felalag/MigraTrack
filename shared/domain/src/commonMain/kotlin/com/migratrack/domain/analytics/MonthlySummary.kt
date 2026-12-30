package com.migratrack.domain.analytics

import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.Medication
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.yearMonth

/** One calendar month of the report, from [first] to [last] as far as the range and the tracking cover it. */
data class MonthSummary(
    val month: YearMonth,
    val first: LocalDate,
    val last: LocalDate,
    val migraineDays: Int,
    /** Of the episodes that start in the month. */
    val averageIntensity: Double?,
    val triptanDays: Int,
    val simpleAnalgesicDays: Int,
    val acuteMedicationDays: Int,
) {
    val isPartial: Boolean get() = first != month.firstDay || last != month.lastDay
    val reachesTriptanLimit: Boolean get() = triptanDays >= OveruseLimits.TRIPTAN_DAYS
    val reachesAnalgesicLimit: Boolean get() = simpleAnalgesicDays >= OveruseLimits.SIMPLE_ANALGESIC_DAYS
}

/** ICHD-3, 8.2 Medication-overuse headache: days per month, for more than [MONTHS] months. */
object OveruseLimits {
    const val TRIPTAN_DAYS = 10
    const val SIMPLE_ANALGESIC_DAYS = 15
    const val MONTHS = 3
}

object MonthlySummary {
    /** The months of [range] that have a tracked day, oldest first. */
    fun of(
        episodes: List<Episode>,
        medications: List<Medication>,
        range: ClosedRange<LocalDate>,
        timeZone: TimeZone,
        trackedSince: LocalDate,
    ): List<MonthSummary> {
        val migraine = MigraineDays(episodes, timeZone, trackedSince)
        val medication = MedicationDays(episodes, medications, timeZone)
        return range.days().groupBy { it.yearMonth }.mapNotNull { (month, days) ->
            val tracked = days.filter(migraine::isTracked)
            if (tracked.isEmpty()) return@mapNotNull null
            MonthSummary(
                month = month,
                first = tracked.first(),
                last = tracked.last(),
                migraineDays = days.count(migraine::isMigraineDay),
                averageIntensity = episodes.filter { it.startedAt.toLocalDateTime(timeZone).date in days }.averageIntensity(),
                triptanDays = days.count(medication.triptan::contains),
                simpleAnalgesicDays = days.count(medication.simpleAnalgesic::contains),
                acuteMedicationDays = days.count(medication.acute::contains),
            )
        }
    }
}

fun List<Episode>.averageIntensity(): Double? = if (isEmpty()) null else map { it.intensity.value }.average()
