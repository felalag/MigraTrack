package com.migratrack.app.platform

import com.migratrack.domain.platform.MenstruationDataSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import platform.HealthKit.HKCategoryTypeIdentifierMenstrualFlow
import platform.HealthKit.HKHealthStore
import platform.HealthKit.HKObjectType
import platform.HealthKit.HKQuery
import platform.HealthKit.HKQueryOptionNone
import platform.HealthKit.predicateForSamplesWithStartDate
import kotlin.coroutines.resume

class HealthKitMenstruationDataSource : MenstruationDataSource {
    private val store = HKHealthStore()
    private val flowType = requireNotNull(HKObjectType.categoryTypeForIdentifier(HKCategoryTypeIdentifierMenstrualFlow))

    override suspend fun requestAccess(): Boolean {
        if (!HKHealthStore.isHealthDataAvailable()) return false
        return suspendCancellableCoroutine { continuation ->
            store.requestAuthorizationToShareTypes(null, setOf(flowType)) { success, _ -> continuation.resume(success) }
        }
    }

    override suspend fun flowDays(range: ClosedRange<LocalDate>): Set<LocalDate> {
        if (!HKHealthStore.isHealthDataAvailable()) return emptySet()
        val zone = TimeZone.currentSystemDefault()
        val from = range.start.atStartOfDayIn(zone)
        val until = range.endInclusive.plus(DatePeriod(days = 1)).atStartOfDayIn(zone)
        return store.samples(flowType, HKQuery.predicateForSamplesWithStartDate(from.toNSDate(), until.toNSDate(), HKQueryOptionNone))
            .filter { it.value != NO_FLOW }
            .map { it.startDate.toInstant().toLocalDateTime(zone).date }
            .filter { it in range }
            .toSet()
    }

    private companion object {
        // HKCategoryValueVaginalBleeding.none: the user noted that there was no flow.
        const val NO_FLOW = 5L
    }
}
