package com.migratrack.domain

import com.migratrack.domain.analytics.CalendarBuilder
import com.migratrack.domain.analytics.MigraineDays
import com.migratrack.domain.model.CranialRegion
import com.migratrack.domain.model.LogSource
import com.migratrack.domain.model.MedicationCatalog
import com.migratrack.domain.model.TriggerCatalog
import com.migratrack.domain.model.MedicationIntake
import com.migratrack.domain.model.PainIntensity
import com.migratrack.domain.model.Symptom
import com.migratrack.domain.usecase.DraftIntake
import com.migratrack.domain.usecase.EpisodeDraft
import com.migratrack.domain.usecase.LogEpisode
import com.migratrack.domain.usecase.UpdateEpisode
import com.migratrack.domain.usecase.toDraft
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class CalendarAndEditingTest {
    private val today = LocalDate(2026, 10, 22)
    private val now = LocalDateTime(2026, 10, 22, 14, 5).toInstant(UTC)
    private val ibuprofen = MedicationCatalog.defaults.first { it.id == "ibuprofen-400" }
    private val sumatriptan = MedicationCatalog.defaults.first { it.id == "sumatriptan-50" }

    @Test
    fun calendarStartsOnMondayWithTheTailOfThePreviousMonth() {
        // Oct 1, 2026 is a Thursday.
        val calendar = CalendarBuilder.month(emptyList(), YearMonth(2026, 10), today, UTC, LONG_AGO, MONDAY)

        assertEquals(LocalDate(2026, 9, 28), calendar.days.first().date)
        assertEquals(3, calendar.days.count { !it.inMonth })
        assertEquals(31, calendar.days.count { it.inMonth })
        assertTrue(calendar.days.single { it.date == today }.isToday)
        assertEquals(9, calendar.days.count { it.isFuture })
        assertEquals(DayOfWeek.entries, calendar.weekdays)
    }

    @Test
    fun calendarStartsOnSundayWhereTheRegionDoes() {
        val calendar = CalendarBuilder.month(emptyList(), YearMonth(2026, 10), today, UTC, LONG_AGO, SUNDAY)

        assertEquals(LocalDate(2026, 9, 27), calendar.days.first().date)
        assertEquals(4, calendar.days.count { !it.inMonth })
        assertEquals(listOf(SUNDAY) + DayOfWeek.entries.dropLast(1), calendar.weekdays)
        assertTrue(calendar.days.chunked(7).all { week -> week.first().date.dayOfWeek == SUNDAY })
    }

    @Test
    fun calendarMarksTheAttackDays() {
        val episodes = listOf(
            episodeOn(LocalDate(2026, 9, 29), intensity = 4),
            episodeOn(LocalDate(2026, 10, 4), intensity = 6),
            episodeOn(LocalDate(2026, 10, 18), intensity = 3, hour = 8),
            episodeOn(LocalDate(2026, 10, 18), intensity = 8, hour = 19),
        )
        val calendar = CalendarBuilder.month(episodes, YearMonth(2026, 10), today, UTC, LONG_AGO, MONDAY)

        assertEquals(
            listOf(LocalDate(2026, 10, 4), LocalDate(2026, 10, 18)),
            calendar.days.filter { it.inMonth && it.isMigraineDay }.map { it.date },
        )
        val eighteenth = calendar.days.single { it.date == LocalDate(2026, 10, 18) }
        assertEquals(2, eighteenth.attacks)
        assertEquals(PainIntensity(8), eighteenth.peak)
        // A leading day keeps its data.
        assertTrue(calendar.days.first { it.date == LocalDate(2026, 9, 29) }.isMigraineDay)
    }

    @Test
    fun anEpisodeCountsOnEachDayFromItsStartToItsEnd() {
        val first = LocalDate(2026, 10, 5)
        val long = episodeOn(first, intensity = 7, hour = 20).copy(endedAt = at(LocalDate(2026, 10, 7), 10, 0))
        val calendar = CalendarBuilder.month(listOf(long), YearMonth(2026, 10), today, UTC, LONG_AGO, MONDAY)

        val marked = calendar.days.filter { it.isMigraineDay }
        assertEquals(listOf(5, 6, 7), marked.map { it.date.day })
        assertTrue(marked.all { it.attacks == 1 && it.peak == PainIntensity(7) })
        assertEquals(listOf(long), CalendarBuilder.day(listOf(long), LocalDate(2026, 10, 6), UTC).episodes)

        val days = MigraineDays(listOf(long), UTC, LONG_AGO)
        assertEquals(3, days.migraineDaysIn(first..LocalDate(2026, 10, 31)))
        assertEquals(1, days.attacksIn(first..LocalDate(2026, 10, 31)))
    }

    @Test
    fun anEpisodeWithoutAnEndOrWithAnEndAtMidnightCountsOnOneDay() {
        val date = LocalDate(2026, 10, 5)
        val open = episodeOn(date, hour = 20)

        assertEquals(date..date, open.days(UTC))
        assertEquals(date..date, open.copy(endedAt = open.startedAt).days(UTC))
        assertEquals(date..date, open.copy(endedAt = at(LocalDate(2026, 10, 6), 0, 0)).days(UTC))
    }

    @Test
    fun calendarMarksDaysBeforeTheTrackingStartAsNotTracked() {
        val calendar = CalendarBuilder.month(listOf(episodeOn(LocalDate(2026, 10, 4))), YearMonth(2026, 10), today, UTC, LocalDate(2026, 10, 15), MONDAY)
        val tracked = calendar.days.filter { it.isTracked && !it.isFuture }.map { it.date.day }

        // The logged Oct 4 is tracked; the other days before Oct 15 are unknown.
        assertEquals(listOf(4) + (15..22), tracked)
    }

    @Test
    fun calendarOfAMonthStartingOnTheFirstDayOfTheWeekHasNoLeadingDays() {
        val june = CalendarBuilder.month(emptyList(), YearMonth(2026, 6), today, UTC, LONG_AGO, MONDAY)
        assertEquals(LocalDate(2026, 6, 1), june.days.first().date)
        assertTrue(june.days.all { it.inMonth && !it.isFuture })

        // Nov 1, 2026 is a Sunday.
        val november = CalendarBuilder.month(emptyList(), YearMonth(2026, 11), today, UTC, LONG_AGO, SUNDAY)
        assertEquals(LocalDate(2026, 11, 1), november.days.first().date)
        assertEquals(30, november.days.size)
    }

    @Test
    fun dayPreviewTakesThePeakAndEachMedicationOnce() {
        val day = LocalDate(2026, 10, 18)
        val morning = episodeOn(day, intensity = 5, hour = 8).copy(
            medications = listOf(MedicationIntake(ibuprofen.id, ibuprofen.name, ibuprofen.dose, at(day, 8, 30))),
        )
        val evening = episodeOn(day, intensity = 7, hour = 19).copy(
            medications = listOf(
                MedicationIntake(sumatriptan.id, sumatriptan.name, sumatriptan.dose, at(day, 19, 10)),
                MedicationIntake(ibuprofen.id, ibuprofen.name, ibuprofen.dose, at(day, 19, 20)),
            ),
        )
        val preview = CalendarBuilder.day(listOf(evening, episodeOn(LocalDate(2026, 10, 19)), morning), day, UTC)

        assertEquals(listOf(morning, evening), preview.episodes)
        assertEquals(PainIntensity(7), preview.peak)
        assertEquals(listOf("Ibuprofen 400mg", "Sumatriptan 50mg"), preview.medications.map { it.displayName })
    }

    @Test
    fun logEpisodeUsesThePickedStartAndClampsTheFuture() = runTest {
        val episodes = InMemoryEpisodes()
        val log = LogEpisode(episodes, FixedClock(now)) { "id-${episodes.state.value.size}" }
        val lastWeek = now - (7 * 24).hours

        val past = log(EpisodeDraft(PainIntensity(6), medications = listOf(DraftIntake(ibuprofen)), startedAt = lastWeek))
        val future = log(EpisodeDraft(PainIntensity(6), startedAt = now + 2.hours))

        assertEquals(lastWeek, past.startedAt)
        assertEquals(lastWeek, past.medications.single().takenAt)
        assertEquals(now, future.startedAt)
    }

    @Test
    fun updateKeepsIdentityAndTheEnteredMedicationTimeWhenTheStartMoves() = runTest {
        val episodes = InMemoryEpisodes()
        val day = LocalDate(2026, 10, 18)
        val original = episodeOn(day, intensity = 5, hour = 8).copy(
            source = LogSource.QuickLog,
            medications = listOf(MedicationIntake(ibuprofen.id, "Ibuprofen", "400mg", at(day, 8, 40))),
        )
        episodes.add(original)
        val draft = original.toDraft(MedicationCatalog.defaults, TriggerCatalog.defaults).copy(
            intensity = PainIntensity(8),
            region = CranialRegion.RightTemple,
            symptoms = setOf(Symptom.Nausea),
            medications = original.toDraft(MedicationCatalog.defaults, TriggerCatalog.defaults).medications + DraftIntake(sumatriptan),
            startedAt = at(day, 6, 0),
        )

        val updated = UpdateEpisode(episodes, FixedClock(now))(original, draft)

        assertEquals(original.id, updated.id)
        assertEquals(LogSource.QuickLog, updated.source)
        assertEquals(at(day, 6, 0), updated.startedAt)
        assertEquals(PainIntensity(8), updated.intensity)
        assertEquals(CranialRegion.RightTemple, updated.region)
        assertEquals(listOf(at(day, 8, 40), at(day, 6, 0)), updated.medications.map { it.takenAt })
        assertEquals(listOf(updated), episodes.state.value)
    }

    @Test
    fun draftOfAnEpisodeKeepsTheLoggedNameAndAddsTheCatalogDose() {
        val episode = episodeOn(LocalDate(2026, 10, 18)).copy(
            medications = listOf(
                MedicationIntake(ibuprofen.id, "Ibuprofen", "200mg", now),
                MedicationIntake("custom-medication-gone", "Eletriptan 40mg", "", now),
            ),
        )
        val draft = episode.toDraft(MedicationCatalog.defaults, TriggerCatalog.defaults)

        assertEquals(episode.startedAt, draft.startedAt)
        assertEquals(listOf("Ibuprofen 200mg", "Eletriptan 40mg"), draft.medications.map { it.medication.displayName })
        assertEquals(listOf(ibuprofen.catalogDose, null), draft.medications.map { it.medication.catalogDose })
        assertFalse(draft.medications.first().medication.isCustom)
    }

    @Test
    fun aMedicationWithoutATimeFollowsTheStart() = runTest {
        val episodes = InMemoryEpisodes()
        val day = LocalDate(2026, 10, 18)
        val original = LogEpisode(episodes, FixedClock(now))(
            EpisodeDraft(PainIntensity(6), medications = listOf(DraftIntake(ibuprofen)), startedAt = at(day, 8, 0)),
        )
        val draft = original.toDraft(MedicationCatalog.defaults, TriggerCatalog.defaults)
        assertNull(draft.medications.single().takenAt)

        val updated = UpdateEpisode(episodes, FixedClock(now))(original, draft.copy(startedAt = at(day, 6, 0)))

        assertEquals(at(day, 6, 0), updated.medications.single().takenAt)
        assertNull(updated.enteredTime(updated.medications.single()))
    }

    @Test
    fun aSecondDoseOfTheSameMedicationKeepsItsOwnTime() = runTest {
        val episodes = InMemoryEpisodes()
        val day = LocalDate(2026, 10, 18)
        val first = DraftIntake(ibuprofen, takenAt = at(day, 8, 30))
        val second = DraftIntake(ibuprofen, takenAt = at(day, 14, 0))

        val logged = LogEpisode(episodes, FixedClock(now))(
            EpisodeDraft(PainIntensity(6), medications = listOf(first, second), startedAt = at(day, 8, 0)),
        )
        val draft = logged.toDraft(MedicationCatalog.defaults, TriggerCatalog.defaults)
        val updated = UpdateEpisode(episodes, FixedClock(now))(logged, draft)

        assertEquals(listOf(first.takenAt, second.takenAt), logged.medications.map { it.takenAt })
        assertEquals(logged, updated)
    }

    @Test
    fun aMedicationTimeInTheFutureBecomesNow() = runTest {
        val logged = LogEpisode(InMemoryEpisodes(), FixedClock(now))(
            EpisodeDraft(PainIntensity(6), medications = listOf(DraftIntake(ibuprofen, takenAt = now + 1.hours)), startedAt = now - 2.hours),
        )

        assertEquals(now, logged.medications.single().takenAt)
    }

    private fun at(date: LocalDate, hour: Int, minute: Int) =
        LocalDateTime(date.year, date.month, date.day, hour, 0).toInstant(UTC) + minute.minutes
}
