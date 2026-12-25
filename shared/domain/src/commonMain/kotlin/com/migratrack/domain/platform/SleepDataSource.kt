package com.migratrack.domain.platform

import com.migratrack.domain.model.SleepSummary
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** A night counts sleep until this time. Before it, the sleep of today can still arrive. */
val NightEnd = LocalTime(14, 0)

/** Reads sleep from the platform health store: HealthKit on iOS, Health Connect on Android later. */
interface SleepDataSource {
    suspend fun access(): SleepAccess

    /** Shows the system permission sheet. Returns false if the store is unavailable. */
    suspend fun requestAccess(): Boolean

    /** Sleep of the night that ends on the morning of [date], or null when the store has no samples. */
    suspend fun night(date: LocalDate): SleepSummary?

    /** True when the app can read sleep of any night, which proves that the user granted access. */
    suspend fun hasAnySleep(): Boolean
}

enum class SleepAccess {
    Unavailable,
    NotRequested,

    /**
     * The user saw the permission sheet. Health stores do not reveal whether read access was granted,
     * so a denial looks like a store without data.
     */
    Requested,
}

object NoSleepDataSource : SleepDataSource {
    override suspend fun access(): SleepAccess = SleepAccess.Unavailable
    override suspend fun requestAccess(): Boolean = false
    override suspend fun night(date: LocalDate): SleepSummary? = null
    override suspend fun hasAnySleep(): Boolean = false
}
