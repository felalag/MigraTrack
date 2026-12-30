package com.migratrack.export.report

import com.migratrack.domain.analytics.CycleComparison
import com.migratrack.domain.analytics.MedicationDays
import com.migratrack.domain.analytics.MenstrualCycles
import com.migratrack.domain.analytics.MigraineDays
import com.migratrack.domain.analytics.MonthSummary
import com.migratrack.domain.analytics.MonthlySummary
import com.migratrack.domain.analytics.SleepComparison
import com.migratrack.domain.analytics.SleepNights
import com.migratrack.domain.analytics.TriggerCount
import com.migratrack.domain.analytics.TriggerFrequency
import com.migratrack.domain.model.BaselineProfile
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.ExportPreferences
import com.migratrack.domain.model.Medication
import com.migratrack.domain.model.SleepNight
import com.migratrack.domain.model.SleepPhase
import com.migratrack.domain.model.Trigger
import com.migratrack.domain.model.UserProfile
import com.migratrack.domain.model.trackedSince
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlin.time.Duration

/** Everything an export shows, already filtered by the export toggles and the date range. */
data class ClinicalReport(
    val patientName: String,
    val generatedOn: LocalDate,
    val from: LocalDate,
    val to: LocalDate,
    /** The first tracked day. It can be before [from]. */
    val trackedSince: LocalDate,
    val rangeTitle: String,
    val options: ExportPreferences,
    val stats: ReportStats,
    val baseline: ReportBaseline?,
    val episodes: List<ReportEpisode>,
    /** Possible triggers noted in the episodes of the range. */
    val triggers: TriggerFrequency,
    val days: List<ReportDay>,
    /** The months with a tracked day, oldest first. */
    val months: List<MonthSummary>,
    /** Null when the export toggle is off. */
    val cycle: ReportCycle?,
    val sleep: ReportSleep?,
)

/** One day of the range. A tracked day without a [peak] is pain-free. */
data class ReportDay(val date: LocalDate, val peak: Int?, val isTracked: Boolean, val hasAcuteMedication: Boolean = false)

/** [rows] is empty when Apple Health gives no menstruation for the range. */
data class ReportCycle(val rows: List<ReportCycleRow>, val comparison: CycleComparison)

/** One cycle of the calendar, from its day −2 to the last day that is known to belong to it. */
data class ReportCycleRow(val start: LocalDate, val days: List<LocalDate>)

/** [comparison] is null when Apple Health gives no sleep for the range. */
data class ReportSleep(val nights: List<Pair<LocalDate, SleepNight>>, val comparison: SleepComparison?)

/** What the export read from Apple Health. Null for a section that is switched off. */
class HealthData(val flowDays: Set<LocalDate>? = null, val sleepPhases: List<SleepPhase>? = null)

data class ReportStats(
    val episodes: Int,
    val migraineDays: Int,
    val painFreeDays: Int,
    /** Days of the range that are not tracked: neither migraine days nor pain-free days. */
    val untrackedDays: Int,
    val averageIntensity: Double?,
    val medicationIntakes: Int,
)

data class ReportBaseline(
    val diagnoses: List<String>,
    val frequency: String,
    val typicalDuration: String,
    val typicalIntensity: Int,
    val triggers: List<String>,
    val treatments: List<String>,
)

data class ReportEpisode(
    val startedAt: LocalDateTime,
    /** Null while the episode goes on, and for an episode the user never ended. */
    val endedAt: LocalDateTime?,
    val duration: Duration?,
    val intensity: Int,
    val region: String?,
    val symptoms: List<String>,
    val medications: List<ReportIntake>,
    val triggers: List<String>,
    val cycleDay: Int? = null,
    /** Of the night before the episode. Null when the episode starts before the user wakes. */
    val sleepBefore: Duration? = null,
)

/** [takenAt] is null when the user entered no time: the start of the attack in its place misleads the doctor. */
data class ReportIntake(val name: String, val dose: String, val takenAt: LocalDateTime? = null)

object ClinicalReportBuilder {

    fun build(
        episodes: List<Episode>,
        baseline: BaselineProfile?,
        triggers: List<Trigger>,
        medications: List<Medication>,
        user: UserProfile?,
        options: ExportPreferences,
        today: LocalDate,
        timeZone: TimeZone,
        names: CatalogNames,
        health: HealthData = HealthData(),
    ): ClinicalReport {
        val from = today.minus(DatePeriod(days = options.range.days - 1))
        val inRange = episodes
            .filter { it.startedAt.toLocalDateTime(timeZone).date in from..today }
            .sortedBy { it.startedAt }
        val trackedSince = user.trackedSince(today)
        val days = MigraineDays(episodes, timeZone, trackedSince)
        val migraineDays = days.migraineDaysIn(from..today)
        val trackedDays = days.trackedDaysIn(from..today)
        val medicationDays = MedicationDays(episodes, medications, timeZone)
        val cycles = health.flowDays?.let(::MenstrualCycles)
        val nights = health.sleepPhases?.let { SleepNights.of(it, timeZone) }

        return ClinicalReport(
            patientName = user?.name.orEmpty(),
            generatedOn = today,
            from = from,
            to = today,
            trackedSince = trackedSince,
            rangeTitle = names.range(options.range),
            options = options,
            stats = ReportStats(
                episodes = inRange.size,
                migraineDays = migraineDays,
                painFreeDays = trackedDays - migraineDays,
                untrackedDays = options.range.days - trackedDays,
                averageIntensity = inRange.takeIf { it.isNotEmpty() }
                    ?.let { list -> (list.sumOf { it.intensity.value }.toDouble() / list.size * 10).roundToInt() / 10.0 },
                medicationIntakes = inRange.sumOf { it.medications.size },
            ),
            baseline = baseline?.let { profile ->
                ReportBaseline(
                    diagnoses = profile.diagnoses.sortedBy { it.ordinal }.map(names::diagnosis),
                    frequency = names.frequency(profile.frequency),
                    typicalDuration = names.duration(profile.typicalDuration),
                    typicalIntensity = profile.typicalIntensity.value,
                    triggers = triggers.filter { it.id in profile.triggerIds }.map { names.trigger(it.id, it.name) },
                    treatments = medications.filter { it.id in profile.medicationIds }.map { medication ->
                        val intake = names.intake(medication.id, medication.name, medication.dose)
                        "${intake.name} ${intake.dose}".trim()
                    },
                )
            },
            episodes = inRange.map { episode ->
                ReportEpisode(
                    startedAt = episode.startedAt.toLocalDateTime(timeZone),
                    endedAt = episode.endedAt?.toLocalDateTime(timeZone),
                    duration = episode.endedAt?.let { it - episode.startedAt },
                    intensity = episode.intensity.value,
                    region = episode.region?.let(names::region),
                    symptoms = episode.symptoms.sortedBy { it.ordinal }.map(names::symptom),
                    medications = episode.medications.map {
                        names.intake(it.medicationId, it.name, it.dose).copy(takenAt = episode.enteredTime(it)?.toLocalDateTime(timeZone))
                    },
                    triggers = episode.triggers.map { names.trigger(it.triggerId, it.name) },
                    cycleDay = cycles?.dayOf(episode.startedAt.toLocalDateTime(timeZone).date),
                    sleepBefore = nights?.get(episode.startedAt.toLocalDateTime(timeZone).date)?.takeIf { episode.startedAt >= it.wokeAt }?.asleep,
                )
            },
            triggers = TriggerFrequency.of(inRange).named(names),
            days = generateSequence(from) { it.plus(DatePeriod(days = 1)) }
                .takeWhile { it <= today }
                .map { ReportDay(it, days.peak(it)?.value, days.isTracked(it), it in medicationDays.acute) }
                .toList(),
            months = MonthlySummary.of(episodes, medications, from..today, timeZone, trackedSince),
            cycle = cycles?.let { ReportCycle(it.rows(from..today), CycleComparison.of(it, episodes, from..today, timeZone, trackedSince)) },
            sleep = nights?.let { all ->
                ReportSleep(
                    nights = all.filterKeys { it in from..today }.toList().sortedBy { it.first },
                    comparison = SleepComparison.of(all, episodes, from..today, timeZone, trackedSince),
                )
            },
        )
    }

    private fun MenstrualCycles.rows(range: ClosedRange<LocalDate>): List<ReportCycleRow> =
        starts.filter { it in range }.map { start ->
            val next = starts.firstOrNull { it > start }
            val days = generateSequence(start.minus(DatePeriod(days = 2))) { it.plus(DatePeriod(days = 1)) }
                .takeWhile { it < start || (it <= range.endInclusive && dayOf(it).let { day -> day != null && day > 0 } && (next == null || it < next)) }
            ReportCycleRow(start, days.toList())
        }

    private fun CatalogNames.intake(id: String, name: String, dose: String) =
        ReportIntake(medicationName(id, name), medicationDose(id, dose))

    /** Shows the names in the language of the report, and orders equal counts by those names. */
    private fun TriggerFrequency.named(names: CatalogNames) = copy(
        counts = counts
            .map { it.copy(name = names.trigger(it.triggerId, it.name)) }
            .sortedWith(compareByDescending<TriggerCount> { it.episodes }.then { a, b -> names.compare(a.name, b.name) }),
    )
}
