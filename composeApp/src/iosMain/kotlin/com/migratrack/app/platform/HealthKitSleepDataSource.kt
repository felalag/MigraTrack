package com.migratrack.app.platform

import com.migratrack.domain.model.SleepPhase
import com.migratrack.domain.model.SleepSummary
import com.migratrack.domain.platform.NightEnd
import com.migratrack.domain.platform.NightStart
import com.migratrack.domain.platform.SleepAccess
import com.migratrack.domain.platform.SleepDataSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.toInstant
import platform.Foundation.timeIntervalSince1970
import platform.HealthKit.HKAuthorizationRequestStatusShouldRequest
import platform.HealthKit.HKAuthorizationRequestStatusUnnecessary
import platform.HealthKit.HKCategorySample
import platform.HealthKit.HKCategoryTypeIdentifierSleepAnalysis
import platform.HealthKit.HKHealthStore
import platform.HealthKit.HKObjectType
import platform.HealthKit.HKQuery
import platform.HealthKit.HKQueryOptionNone
import platform.HealthKit.predicateForSamplesWithStartDate
import kotlin.coroutines.resume
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Reads the sleep stages of a night from HealthKit. MigraTrack only reads; it never writes to Health. */
class HealthKitSleepDataSource : SleepDataSource {
    private val store = HKHealthStore()
    private val sleepType = requireNotNull(HKObjectType.categoryTypeForIdentifier(HKCategoryTypeIdentifierSleepAnalysis))

    override suspend fun access(): SleepAccess {
        if (!HKHealthStore.isHealthDataAvailable()) return SleepAccess.Unavailable
        return suspendCancellableCoroutine { continuation ->
            store.getRequestStatusForAuthorizationToShareTypes(emptySet<Any>(), setOf(sleepType)) { status, _ ->
                continuation.resume(
                    when (status) {
                        HKAuthorizationRequestStatusShouldRequest -> SleepAccess.NotRequested
                        HKAuthorizationRequestStatusUnnecessary -> SleepAccess.Requested
                        else -> SleepAccess.Unavailable
                    },
                )
            }
        }
    }

    override suspend fun requestAccess(): Boolean {
        if (!HKHealthStore.isHealthDataAvailable()) return false
        return suspendCancellableCoroutine { continuation ->
            store.requestAuthorizationToShareTypes(null, setOf(sleepType)) { success, _ -> continuation.resume(success) }
        }
    }

    override suspend fun night(date: LocalDate): SleepSummary? {
        if (!HKHealthStore.isHealthDataAvailable()) return null
        val zone = TimeZone.currentSystemDefault()
        val from = date.minus(DatePeriod(days = 1)).atTime(NightStart).toInstant(zone)
        val until = date.atTime(NightEnd).toInstant(zone)
        val samples = store.samples(sleepType, HKQuery.predicateForSamplesWithStartDate(from.toNSDate(), until.toNSDate(), HKQueryOptionNone))
        if (samples.isEmpty()) return null

        // iPhone, Apple Watch and third-party apps record the same night; summing them would double count it.
        return samples
            .groupBy { it.sourceRevision.source.bundleIdentifier }
            .values
            .map(::summarize)
            .maxByOrNull { it.asleep }
            ?.takeIf { it.asleep > Duration.ZERO }
    }

    override suspend fun phases(range: ClosedRange<LocalDate>): List<SleepPhase> {
        if (!HKHealthStore.isHealthDataAvailable()) return emptyList()
        val zone = TimeZone.currentSystemDefault()
        val from = range.start.minus(DatePeriod(days = 1)).atTime(NightStart).toInstant(zone)
        val until = range.endInclusive.atTime(NightEnd).toInstant(zone)
        return store.samples(sleepType, HKQuery.predicateForSamplesWithStartDate(from.toNSDate(), until.toNSDate(), HKQueryOptionNone)).mapNotNull { sample ->
            // HKCategoryValueSleepAnalysis: 0 in bed, 2 awake, the others are asleep.
            if (sample.value == 0L) return@mapNotNull null
            SleepPhase(sample.sourceRevision.source.bundleIdentifier, sample.startDate.toInstant(), sample.endDate.toInstant(), isAsleep = sample.value != 2L)
        }
    }

    override suspend fun hasAnySleep(): Boolean =
        HKHealthStore.isHealthDataAvailable() && store.samples(sleepType, predicate = null, limit = 1u).isNotEmpty()

    private fun summarize(samples: List<HKCategorySample>): SleepSummary {
        var deep = Duration.ZERO
        var core = Duration.ZERO
        var rem = Duration.ZERO
        for (sample in samples) {
            val length = (sample.endDate.timeIntervalSince1970 - sample.startDate.timeIntervalSince1970).seconds
            // HKCategoryValueSleepAnalysis: 1 asleep without stage data, 3 core, 4 deep, 5 REM.
            when (sample.value) {
                1L, 3L -> core += length
                4L -> deep += length
                5L -> rem += length
            }
        }
        return SleepSummary(deep = deep, core = core, rem = rem)
    }
}
