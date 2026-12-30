package com.migratrack.app.feature.summary

import com.migratrack.domain.model.SleepPhase
import com.migratrack.domain.model.SleepSummary
import com.migratrack.domain.platform.SleepAccess
import com.migratrack.domain.platform.SleepDataSource
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

class SleepCardTest {
    private val today = LocalDate(2026, 12, 25)
    private val yesterday = LocalDate(2026, 12, 24)
    private val afterMidnight = LocalDateTime(2026, 12, 25, 0, 37)
    private val afterNightEnd = LocalDateTime(2026, 12, 25, 14, 0)
    private val sevenHours = SleepSummary(deep = 1.hours, core = 5.hours, rem = 1.hours)
    private val sixHours = SleepSummary(deep = 1.hours, core = 4.hours, rem = 1.hours)

    @Test
    fun afterMidnightTheNightBeforeShowsUntilTodaysSleepArrives() = runTest {
        assertEquals(SleepCard.Loaded(sevenHours, earlierNight = yesterday), source(yesterday to sevenHours).card(afterMidnight))
        assertEquals(SleepCard.Loaded(sixHours), source(yesterday to sevenHours, today to sixHours).card(afterMidnight))
    }

    @Test
    fun aNightThatIsOverWithoutDataShowsNoOlderSleep() = runTest {
        assertEquals(SleepCard.Loaded(sleep = null), source(yesterday to sevenHours).card(afterNightEnd))
    }

    @Test
    fun onlyTheNightBeforeStandsInForToday() = runTest {
        assertEquals(SleepCard.Loaded(sleep = null), source(LocalDate(2026, 12, 23) to sevenHours).card(afterMidnight))
    }

    @Test
    fun hintShowsWhenTheAppCanReadNoSleepAtAll() = runTest {
        assertEquals(SleepCard.Loaded(sleep = null, showsHint = true), source().card(afterMidnight))
    }

    @Test
    fun connectCardShowsBeforeTheAppAsksForAccess() = runTest {
        assertEquals(SleepCard.NeedsAccess, source(access = SleepAccess.NotRequested).card(afterMidnight))
    }

    private fun source(vararg nights: Pair<LocalDate, SleepSummary>, access: SleepAccess = SleepAccess.Requested) = object : SleepDataSource {
        override suspend fun access() = access
        override suspend fun requestAccess() = true
        override suspend fun night(date: LocalDate) = nights.toMap()[date]
        override suspend fun phases(range: ClosedRange<LocalDate>) = emptyList<SleepPhase>()
        override suspend fun hasAnySleep() = nights.isNotEmpty()
    }
}
