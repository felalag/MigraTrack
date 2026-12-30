package com.migratrack.domain.analytics

import com.migratrack.domain.model.DrugClass
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.Medication
import com.migratrack.domain.model.MedicationRole
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** The days with an intake of each class. A day counts once, whatever the number of doses. */
class MedicationDays(episodes: List<Episode>, medications: List<Medication>, timeZone: TimeZone) {
    private val byId = medications.associateBy { it.id }
    private val intakes = episodes.flatMap { it.medications }
        .map { it.takenAt.toLocalDateTime(timeZone).date to byId[it.medicationId] }

    val triptan: Set<LocalDate> = daysWith { it?.drugClass == DrugClass.Triptan }
    val simpleAnalgesic: Set<LocalDate> = daysWith { it?.drugClass == DrugClass.SimpleAnalgesic }

    /** Any medication against the pain. A medication that is no longer in the catalog counts here. */
    val acute: Set<LocalDate> = daysWith { it?.role != MedicationRole.Preventive && it?.drugClass != DrugClass.NotForPain }

    private fun daysWith(matches: (Medication?) -> Boolean): Set<LocalDate> =
        intakes.filter { matches(it.second) }.map { it.first }.toSet()
}
