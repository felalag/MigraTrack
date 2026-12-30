package com.migratrack.domain.platform

import kotlinx.datetime.LocalDate

interface MenstruationDataSource {
    /** Shows the system permission sheet. Returns false if the store is unavailable. */
    suspend fun requestAccess(): Boolean

    /** The days of [range] with menstrual flow. Empty also when the user denied access: the store does not tell. */
    suspend fun flowDays(range: ClosedRange<LocalDate>): Set<LocalDate>
}

object NoMenstruationDataSource : MenstruationDataSource {
    override suspend fun requestAccess(): Boolean = false
    override suspend fun flowDays(range: ClosedRange<LocalDate>): Set<LocalDate> = emptySet()
}
