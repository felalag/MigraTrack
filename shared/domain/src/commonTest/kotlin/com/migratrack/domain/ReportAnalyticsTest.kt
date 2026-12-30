package com.migratrack.domain

import com.migratrack.domain.analytics.CycleComparison
import com.migratrack.domain.analytics.MenstrualCycles
import com.migratrack.domain.analytics.MonthlySummary
import com.migratrack.domain.analytics.SleepComparison
import com.migratrack.domain.analytics.SleepNights
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.Medication
import com.migratrack.domain.model.MedicationCatalog
import com.migratrack.domain.model.MedicationIntake
import com.migratrack.domain.model.MedicationRole
import com.migratrack.domain.model.SleepNight
import com.migratrack.domain.model.SleepPhase
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ReportAnalyticsTest {
    private val october = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 31)
    private val catalog = MedicationCatalog.defaults + Medication("custom", "Relief", "", MedicationRole.Acute, isCustom = true)

    @Test
    fun aMedicationDayCountsOnceAndOnlyMedicationsAgainstThePainCount() {
        val episodes = listOf(
            took(5, "sumatriptan-50", "sumatriptan-50", "ibuprofen-400"),
            took(6, "ubrogepant-100"),
            took(7, "custom"),
            took(8, "removed-from-the-catalog"),
            took(9, "electrolytes", "metoclopramide-10", "riboflavin-400"),
        )
        val month = summary(episodes).single()

        assertEquals(1, month.triptanDays)
        assertEquals(1, month.simpleAnalgesicDays)
        assertEquals(4, month.acuteMedicationDays)
        assertEquals(5, month.migraineDays)
        assertEquals(5.0, month.averageIntensity)
        assertFalse(month.isPartial)
    }

    @Test
    fun aDoseAfterMidnightCountsOnTheDayWhenTheUserTookIt() {
        val late = took(31, "sumatriptan-50").let { episode ->
            episode.copy(medications = episode.medications.map { it.copy(takenAt = episode.startedAt + 20.hours) })
        }
        val months = summary(listOf(late), october.start..LocalDate(2026, 11, 30))

        assertEquals(listOf(0, 1), months.map { it.triptanDays })
        assertEquals(listOf(1, 0), months.map { it.migraineDays })
    }

    @Test
    fun aMonthShowsOnlyTheDaysThatTheTrackingCovers() {
        val months = summary(emptyList(), LocalDate(2026, 8, 15)..LocalDate(2026, 10, 24), trackedSince = LocalDate(2026, 9, 20))

        assertEquals(listOf(LocalDate(2026, 9, 20)..LocalDate(2026, 9, 30), LocalDate(2026, 10, 1)..LocalDate(2026, 10, 24)), months.map { it.first..it.last })
        assertTrue(months.all { it.isPartial })
        assertNull(months.first().averageIntensity)
    }

    @Test
    fun aMonthReachesTheLimitOfItsClass() {
        val triptans = summary((1..10).map { took(it, "sumatriptan-50") }).single()
        assertTrue(triptans.reachesTriptanLimit)
        assertFalse(triptans.reachesAnalgesicLimit)

        assertFalse(summary((1..14).map { took(it, "ibuprofen-400") }).single().reachesAnalgesicLimit)
        assertTrue(summary((1..15).map { took(it, "ibuprofen-400") }).single().reachesAnalgesicLimit)
    }

    @Test
    fun cycleDaysHaveNoDayZeroAndEndWhenAPeriodIsMissing() {
        val start = LocalDate(2026, 10, 10)
        val cycles = MenstrualCycles((0..4).filter { it != 2 }.map { start.plus(DatePeriod(days = it)) }.toSet())

        assertEquals(listOf(start), cycles.starts)
        assertEquals(listOf(null, -2, -1, 1, 2, 3), (7..12).map { cycles.dayOf(LocalDate(2026, 10, it)) })
        assertEquals(35, cycles.dayOf(start.plus(DatePeriod(days = 34))))
        assertNull(cycles.dayOf(start.plus(DatePeriod(days = 35))))
    }

    @Test
    fun cycleComparisonCountsOnlyPeriodsWithCompleteData() {
        // The range starts on day 1 of the first period, so its days −2 and −1 are missing.
        val starts = listOf(LocalDate(2026, 7, 1), LocalDate(2026, 7, 29), LocalDate(2026, 8, 26), LocalDate(2026, 9, 23))
        val episodes = listOf(
            episodeOn(LocalDate(2026, 7, 27), intensity = 8).let { it.copy(endedAt = it.startedAt + 10.hours) },
            episodeOn(LocalDate(2026, 8, 28), intensity = 6).let { it.copy(endedAt = it.startedAt + 20.hours) },
            episodeOn(LocalDate(2026, 9, 10), intensity = 3),
        )
        val comparison = CycleComparison.of(MenstrualCycles(starts.toSet()), episodes, starts.first()..LocalDate(2026, 9, 30), UTC, LONG_AGO)

        assertEquals(3, comparison.completeCycles)
        assertTrue(comparison.isMeaningful)
        assertEquals(2, comparison.cyclesWithMigraine)
        assertEquals(15, comparison.window.days)
        // The second episode ends on August 29, day 4.
        assertEquals(2, comparison.window.migraineDays)
        assertEquals(7.0, comparison.window.averageIntensity)
        assertEquals(15.hours, comparison.window.averageDuration)
        assertEquals(2, comparison.otherDays.migraineDays)
        assertNull(comparison.otherDays.averageDuration)
    }

    @Test
    fun aNightTakesOneSourceAndANapDoesNotMoveTheWakingTime() {
        val day = LocalDate(2026, 10, 5)
        val phases = listOf(
            phase("watch", at(4, 23), at(5, 3)),
            phase("watch", at(5, 3), at(5, 4), asleep = false),
            phase("watch", at(5, 4), at(5, 7)),
            phase("watch", at(5, 12), at(5, 13)),
            phase("phone", at(4, 22), at(5, 5)),
            phase("watch", at(5, 15), at(5, 16)),
        )

        assertEquals(mapOf(day to SleepNight(8.hours, 1.hours, at(5, 7))), SleepNights.of(phases, UTC))
    }

    @Test
    fun aNightWithoutAwakePhasesHasNoAwakeTime() {
        assertNull(SleepNights.of(listOf(phase("phone", at(4, 23), at(5, 6))), UTC).values.single().awake)
    }

    @Test
    fun sleepComparisonLeavesOutANightThatEndsInAMigraine() {
        val nights = (1..20).associate { day ->
            LocalDate(2026, 10, day) to SleepNight(if (day <= 5) 6.hours else 8.hours, 30.minutes, at(day, 7))
        }
        val episodes = (1..5).map { episodeOn(LocalDate(2026, 10, it)) } + episodeAt(LocalDateTime(2026, 10, 10, 3, 0))
        val comparison = requireNotNull(SleepComparison.of(nights, episodes, LocalDate(2026, 10, 1)..LocalDate(2026, 10, 22), UTC, LONG_AGO))

        assertTrue(comparison.isMeaningful)
        assertEquals(5, comparison.beforeMigraine.nights)
        assertEquals(5, comparison.beforeMigraine.shortNights)
        assertEquals(6.hours, comparison.beforeMigraine.averageAsleep)
        assertEquals(14, comparison.beforePainFree.nights)
        assertEquals(0, comparison.beforePainFree.shortNights)
        assertEquals(8.hours, comparison.median)
        assertEquals(2, comparison.missingNights)
    }

    @Test
    fun sleepComparisonNeedsFiveNightsOfEachKind() {
        val nights = (1..20).associate { LocalDate(2026, 10, it) to SleepNight(7.hours, null, at(it, 7)) }
        fun comparison(attacks: Int) = SleepComparison.of(nights, (1..attacks).map { episodeOn(LocalDate(2026, 10, it)) }, october, UTC, LONG_AGO)

        assertFalse(requireNotNull(comparison(4)).isMeaningful)
        assertTrue(requireNotNull(comparison(5)).isMeaningful)
        assertNull(SleepComparison.of(emptyMap(), emptyList(), october, UTC, LONG_AGO))
    }

    private fun summary(episodes: List<Episode>, range: ClosedRange<LocalDate> = october, trackedSince: LocalDate = LONG_AGO) =
        MonthlySummary.of(episodes, catalog, range, UTC, trackedSince)

    private fun took(day: Int, vararg medications: String): Episode = episodeOn(LocalDate(2026, 10, day)).let { episode ->
        episode.copy(medications = medications.map { MedicationIntake(it, it, "", episode.startedAt) })
    }

    private fun phase(source: String, start: Instant, end: Instant, asleep: Boolean = true) = SleepPhase(source, start, end, asleep)

    private fun at(day: Int, hour: Int) = LocalDateTime(2026, 10, day, hour, 0).toInstant(UTC)
}
