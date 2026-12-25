package com.migratrack.app.feature.summary

import com.migratrack.domain.model.SleepSummary
import com.migratrack.domain.platform.SleepAccess
import com.migratrack.domain.platform.SleepDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

class SleepCardTest {
    private val night = SleepSummary(deep = 1.hours, core = 5.hours, rem = 1.hours)

    @Test
    fun hintShowsWhenTheAppCanReadNoSleepAtAll() = runTest {
        assertEquals(SleepCard.Loaded(sleep = null, showsHint = true), source(lastNight = null, hasAny = false).card())
    }

    @Test
    fun noHintAfterANightWithoutDataWhenEarlierSleepIsReadable() = runTest {
        assertEquals(SleepCard.Loaded(sleep = null, showsHint = false), source(lastNight = null, hasAny = true).card())
    }

    @Test
    fun noHintWithLastNightsSleep() = runTest {
        assertEquals(SleepCard.Loaded(night, showsHint = false), source(night, hasAny = true).card())
    }

    @Test
    fun connectCardShowsBeforeTheAppAsksForAccess() = runTest {
        assertEquals(SleepCard.NeedsAccess, source(lastNight = null, hasAny = false, SleepAccess.NotRequested).card())
    }

    private fun source(lastNight: SleepSummary?, hasAny: Boolean, access: SleepAccess = SleepAccess.Requested) = object : SleepDataSource {
        override suspend fun access() = access
        override suspend fun requestAccess() = true
        override suspend fun lastNight() = lastNight
        override suspend fun hasAnySleep() = hasAny
    }
}
