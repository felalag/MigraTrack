package com.migratrack.app.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSDate
import platform.Foundation.NSPredicate
import platform.Foundation.NSSortDescriptor
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeIntervalSince1970
import platform.HealthKit.HKCategorySample
import platform.HealthKit.HKCategoryType
import platform.HealthKit.HKHealthStore
import platform.HealthKit.HKObjectQueryNoLimit
import platform.HealthKit.HKSampleQuery
import platform.HealthKit.HKSampleSortIdentifierStartDate
import kotlin.coroutines.resume
import kotlin.time.Instant

/** The samples of [type], oldest first. Empty also when the user denied access: HealthKit does not tell. */
internal suspend fun HKHealthStore.samples(type: HKCategoryType, predicate: NSPredicate?, limit: ULong = HKObjectQueryNoLimit): List<HKCategorySample> =
    suspendCancellableCoroutine { continuation ->
        val query = HKSampleQuery(
            sampleType = type,
            predicate = predicate,
            limit = limit,
            sortDescriptors = listOf(NSSortDescriptor(HKSampleSortIdentifierStartDate, ascending = true)),
        ) { _, results, _ ->
            continuation.resume(results.orEmpty().filterIsInstance<HKCategorySample>())
        }
        continuation.invokeOnCancellation { stopQuery(query) }
        executeQuery(query)
    }

internal fun Instant.toNSDate(): NSDate = NSDate.dateWithTimeIntervalSince1970(toEpochMilliseconds() / 1000.0)

internal fun NSDate.toInstant(): Instant = Instant.fromEpochMilliseconds((timeIntervalSince1970 * 1000).toLong())
