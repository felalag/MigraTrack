package com.migratrack.export

import com.migratrack.domain.analytics.MenstrualCycles
import com.migratrack.domain.model.ExportPreferences
import com.migratrack.domain.platform.MenstruationDataSource
import com.migratrack.domain.platform.SleepDataSource
import com.migratrack.domain.repository.CatalogRepository
import com.migratrack.domain.repository.EpisodeRepository
import com.migratrack.domain.repository.ProfileRepository
import com.migratrack.export.format.DateFormats
import com.migratrack.export.format.NumberFormats
import com.migratrack.export.pdf.PdfRenderer
import com.migratrack.export.pdf.ReportPdf
import com.migratrack.export.report.CatalogNames
import com.migratrack.export.report.ClinicalReport
import com.migratrack.export.report.ClinicalReportBuilder
import com.migratrack.export.report.HealthData
import com.migratrack.export.report.ReportStrings
import com.migratrack.export.xlsx.ReportWorkbook
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class ExportFile(val fileName: String, val mimeType: String, val bytes: ByteArray)

/** Builds the export files from the current data and the saved export toggles. */
class ExportReport(
    private val episodes: EpisodeRepository,
    private val profiles: ProfileRepository,
    private val catalog: CatalogRepository,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
    private val pdfRenderer: PdfRenderer,
    private val sleep: SleepDataSource,
    private val menstruation: MenstruationDataSource,
    /** Loads the names in the language of the app; it runs before each export, so a language change applies. */
    private val names: suspend () -> CatalogNames,
    /** Loads the report texts in the language of the app, before each export like [names]. */
    private val strings: suspend () -> ReportStrings,
    private val dates: DateFormats,
    private val numbers: NumberFormats,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun report(): ClinicalReport {
        val zone = timeZone()
        val options = profiles.observeExportPreferences().first()
        val today = clock.todayIn(zone)
        return ClinicalReportBuilder.build(
            episodes = episodes.observeAll().first(),
            baseline = profiles.baseline(),
            triggers = catalog.triggers(),
            medications = catalog.medications(),
            user = profiles.user(),
            options = options,
            today = today,
            timeZone = zone,
            names = names(),
            health = healthData(options, today),
        )
    }

    private suspend fun healthData(options: ExportPreferences, today: LocalDate): HealthData {
        val from = today.minus(DatePeriod(days = options.range.days - 1))
        return HealthData(
            // Flow before the range tells whether its first day of flow starts a period.
            flowDays = if (options.includeCycle) menstruation.flowDays(from.minus(DatePeriod(days = MenstrualCycles.LONGEST_CYCLE))..today) else null,
            sleepPhases = if (options.includeSleep) sleep.phases(from..today) else null,
        )
    }

    suspend fun pdf(): ExportFile = withContext(dispatcher) {
        val report = report()
        ExportFile(fileName(report, "pdf"), "application/pdf", ReportPdf.render(report, pdfRenderer, strings(), dates, numbers))
    }

    suspend fun xlsx(): ExportFile = withContext(dispatcher) {
        val report = report()
        ExportFile(
            fileName(report, "xlsx"),
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            ReportWorkbook.write(report, strings()),
        )
    }

    private fun fileName(report: ClinicalReport, extension: String) =
        "MigraTrack-Report-${report.to}.$extension"
}
