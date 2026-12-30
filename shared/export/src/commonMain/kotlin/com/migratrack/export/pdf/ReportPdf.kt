package com.migratrack.export.pdf

import com.migratrack.domain.analytics.CycleComparison
import com.migratrack.domain.analytics.MenstrualCycles
import com.migratrack.domain.analytics.OveruseLimits
import com.migratrack.domain.analytics.SleepComparison
import com.migratrack.domain.model.ExportRange
import com.migratrack.export.format.DateFormats
import com.migratrack.export.format.NumberFormats
import com.migratrack.export.pdf.TextStyle.Align
import com.migratrack.export.pdf.TextStyle.Weight
import com.migratrack.export.report.ClinicalReport
import com.migratrack.export.report.ReportCycle
import com.migratrack.export.report.ReportCycleRow
import com.migratrack.export.report.ReportDay
import com.migratrack.export.report.ReportEpisode
import com.migratrack.export.report.ReportIntake
import com.migratrack.export.report.ReportSleep
import com.migratrack.export.report.ReportStrings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.isoDayNumber
import kotlin.math.roundToInt
import kotlin.time.Duration

/** Lays out the clinical report on A4 pages, light theme, for printing and sharing with a clinician. */
object ReportPdf {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    fun render(report: ClinicalReport, renderer: PdfRenderer, strings: ReportStrings, dates: DateFormats, numbers: NumberFormats): ByteArray =
        renderer.render(PAGE_WIDTH, PAGE_HEIGHT) { platformCanvas ->
            val canvas = if (strings.rightToLeft) MirroredCanvas(platformCanvas) else platformCanvas
            val page = PageCursor(canvas, strings, dates, numbers)
            page.newPage()
            page.header(report)
            page.statTiles(report)
            page.monthlySummary(report)
            report.baseline?.let { page.baseline(report) }
            if (report.options.includePainCharts) page.painChart(report)
            if (report.options.includeMedications) page.medicationUse(report)
            if (report.options.includeSymptoms) page.symptomFrequency(report)
            if (report.options.includeTriggers) page.triggerFrequency(report)
            report.cycle?.let { page.cycle(report, it) }
            report.sleep?.let { page.sleep(it) }
            page.episodeLog(report)
            page.disclaimer()
        }
}

private object Palette {
    const val PINK = 0xFFFF2D55
    const val GREEN = 0xFF30D158
    const val ORANGE = 0xFFFF9F0A
    const val CYAN = 0xFF00B8C4 // darker than the app cyan, which is unreadable on white
    const val TEXT = 0xFF1C1C1E
    const val SECONDARY = 0xFF6E6E73
    const val PURPLE = 0xFFAF52DE // the iOS light-mode purple; the app's violet is too pale on white
    const val TILE = 0xFFF2F2F7
    const val DIVIDER = 0xFFE5E5EA
    const val WINDOW = 0xFFE9D7F7
    const val FADED = 0xFFC7C7CC
    const val WHITE = 0xFFFFFFFF
}

private const val MARGIN = 40f
private const val CALENDARS_PER_ROW = 4
private const val FOOTER_SPACE = 28f

private class PageCursor(
    private val canvas: ReportCanvas,
    private val strings: ReportStrings,
    private val dates: DateFormats,
    private val numbers: NumberFormats,
) {
    var y = 0f
    private var pageNumber = 0
    private val left = MARGIN
    private val width = canvas.pageWidth - 2 * MARGIN
    private val bottom = canvas.pageHeight - MARGIN - FOOTER_SPACE

    fun newPage() {
        canvas.beginPage()
        pageNumber++
        y = MARGIN
        canvas.drawText(
            strings.page(pageNumber),
            TextStyle(8f, color = Palette.SECONDARY, align = Align.Center),
            left, canvas.pageHeight - MARGIN, width,
        )
    }

    private fun ensure(height: Float) {
        if (y + height > bottom) newPage()
    }

    private fun text(value: String, style: TextStyle, x: Float = left, maxWidth: Float = width): Float {
        val height = canvas.measureHeight(value, style, maxWidth)
        canvas.drawText(value, style, x, y, maxWidth)
        return height
    }

    fun header(report: ClinicalReport) {
        canvas.fillRect(0f, 0f, canvas.pageWidth, 6f, Palette.PINK)
        // The brand name stays the same in every language.
        y += text("MIGRATRACK", TextStyle(9f, Weight.Bold, Palette.PINK)) + 4f
        y += text(strings.title, TextStyle(22f, Weight.Bold)) + 6f
        val details = buildList {
            if (report.patientName.isNotBlank()) add(strings.patient(report.patientName))
            add(strings.rangeWithTitle(dates.range(report.from, report.to), report.rangeTitle))
            add(strings.generated(dates.fullDate(report.generatedOn)))
        }.joinToString("  ·  ")
        y += text(details, TextStyle(10f, color = Palette.SECONDARY)) + 18f
    }

    fun statTiles(report: ClinicalReport) {
        val stats = report.stats
        val tiles = listOf(
            Triple(numbers.integer(stats.episodes), strings.statEpisodes, Palette.PINK),
            Triple(numbers.integer(stats.migraineDays), strings.statMigraineDays, Palette.PINK),
            Triple(numbers.integer(stats.painFreeDays), strings.statPainFreeDays, Palette.GREEN),
            Triple(stats.averageIntensity?.let(numbers::decimal) ?: "–", strings.statAverageIntensity, Palette.ORANGE),
        )
        val gap = 10f
        val tileWidth = (width - gap * (tiles.size - 1)) / tiles.size
        val tileHeight = 58f
        ensure(tileHeight)
        tiles.forEachIndexed { index, (value, label, color) ->
            val x = left + index * (tileWidth + gap)
            canvas.fillRect(x, y, tileWidth, tileHeight, Palette.TILE, cornerRadius = 10f)
            canvas.drawText(value, TextStyle(20f, Weight.Bold, color), x + 12f, y + 10f, tileWidth - 24f)
            canvas.drawText(label, TextStyle(8.5f, color = Palette.SECONDARY), x + 12f, y + 38f, tileWidth - 24f)
        }
        y += tileHeight
        if (stats.untrackedDays > 0) {
            val note = strings.untrackedNote(dates.fullDate(report.trackedSince), stats.untrackedDays)
            y += 14f + text(note, TextStyle(9.5f, color = Palette.SECONDARY))
        }
        y += 22f
    }

    private fun sectionTitle(title: String, accent: Long, contentHeight: Float = 14f) {
        ensure(26f + contentHeight)
        canvas.fillRect(left, y + 2f, 3f, 14f, accent, cornerRadius = 1.5f)
        y += text(title, TextStyle(13f, Weight.Bold), x = left + 10f, maxWidth = width - 10f) + 10f
    }

    fun monthlySummary(report: ClinicalReport) {
        if (report.months.isEmpty()) return
        val withMedication = report.options.includeMedications
        sectionTitle(strings.monthlyTitle, Palette.PINK)
        val titles = buildList {
            add(strings.columnMonth)
            add(strings.statMigraineDays)
            add(strings.statAverageIntensity.replace("/", "/\u2060"))
            if (withMedication) {
                add(strings.columnTriptanDays)
                add(strings.columnAnalgesicDays)
                add(strings.columnAcuteDays)
            }
        }
        val rows = report.months.map { month ->
            buildList {
                val name = dates.shortMonthYear(month.month)
                add(if (month.isPartial) "$name\n${dates.range(month.first, month.last)}" else name)
                add(numbers.integer(month.migraineDays))
                add(month.averageIntensity?.let(numbers::decimal) ?: "–")
                if (withMedication) {
                    add(numbers.integer(month.triptanDays) + if (month.reachesTriptanLimit) " *" else "")
                    add(numbers.integer(month.simpleAnalgesicDays) + if (month.reachesAnalgesicLimit) " *" else "")
                    add(numbers.integer(month.acuteMedicationDays))
                }
            }
        }
        table(titles, firstWidth = 84f, rows)
        if (withMedication && report.months.any { it.reachesTriptanLimit || it.reachesAnalgesicLimit }) {
            note(strings.overuseNote(OveruseLimits.TRIPTAN_DAYS, OveruseLimits.SIMPLE_ANALGESIC_DAYS, OveruseLimits.MONTHS))
        }
        // Twelve small calendars fill a page of their own, and the table already gives the numbers.
        if (report.options.range != ExportRange.Last365Days) monthCalendars(report)
        y += 14f
    }

    private fun monthCalendars(report: ClinicalReport) {
        val gap = 14f
        val calendarWidth = (width - gap * (CALENDARS_PER_ROW - 1)) / CALENDARS_PER_ROW
        val cell = calendarWidth / 7
        val rowHeight = 14f
        val titleHeight = 14f
        val byDate = report.days.associateBy { it.date }
        y += 4f
        for (row in report.months.map { it.month }.chunked(CALENDARS_PER_ROW)) {
            val weeks = row.maxOf { month -> (month.leadingDays() + month.numberOfDays + 6) / 7 }
            ensure(titleHeight + weeks * rowHeight + 8f)
            row.forEachIndexed { index, month ->
                val calendarLeft = left + index * (calendarWidth + gap)
                canvas.drawText(dates.shortMonthYear(month), TextStyle(8.5f, Weight.Bold, Palette.SECONDARY), calendarLeft, y, calendarWidth)
                for (number in 1..month.numberOfDays) {
                    val slot = month.leadingDays() + number - 1
                    val x = calendarLeft + slot % 7 * cell
                    val top = y + titleHeight + slot / 7 * rowHeight
                    dayCell(byDate[LocalDate(month.year, month.month, number)], number, x, top, cell, rowHeight, report.options.includeMedications)
                }
            }
            y += titleHeight + weeks * rowHeight + 8f
        }
        legend(
            buildList {
                add(strings.dayMigraine to Palette.PINK)
                if (report.options.includeMedications) add(strings.columnAcuteDays to Palette.GREEN)
            },
            itemWidth = 160f,
            indent = 0f,
        )
    }

    private fun dayCell(day: ReportDay?, number: Int, x: Float, top: Float, cellWidth: Float, cellHeight: Float, withMedication: Boolean) {
        val migraine = day?.peak != null
        if (migraine) canvas.fillRect(x + 1f, top, cellWidth - 2f, cellHeight - 2f, Palette.PINK, cornerRadius = 3f)
        val color = when {
            migraine -> Palette.WHITE
            day?.isTracked == true -> Palette.TEXT
            else -> Palette.FADED
        }
        canvas.drawText(numbers.integer(number), TextStyle(7f, color = color, align = Align.Center), x, top + 1.5f, cellWidth)
        if (withMedication && day?.hasAcuteMedication == true) {
            canvas.fillRect(x + cellWidth - 6f, top - 1f, 5f, 5f, Palette.WHITE, cornerRadius = 2.5f)
            canvas.fillRect(x + cellWidth - 5.5f, top - 0.5f, 4f, 4f, Palette.GREEN, cornerRadius = 2f)
        }
    }

    private fun YearMonth.leadingDays(): Int = (firstDay.dayOfWeek.isoDayNumber - dates.firstDayOfWeek.isoDayNumber).mod(7)

    fun cycle(report: ClinicalReport, cycle: ReportCycle) {
        sectionTitle(strings.cycleTitle, Palette.PURPLE)
        if (cycle.rows.isEmpty()) {
            y += text(strings.noHealthData, TextStyle(10f, color = Palette.SECONDARY)) + 16f
            return
        }
        cycleCalendar(report, cycle.rows)
        val comparison = cycle.comparison
        if (comparison.isMeaningful) {
            val (window, other) = comparison.window to comparison.otherDays
            val rows = buildList {
                add(listOf(strings.cycleShare, share(comparison.cyclesWithMigraine, comparison.completeCycles), ""))
                add(listOf(strings.statMigraineDays, share(window.migraineDays, window.days), share(other.migraineDays, other.days)))
                add(listOf(strings.statAverageIntensity) + listOf(window, other).map { it.averageIntensity?.let(numbers::decimal) ?: "–" })
                add(listOf(strings.averageDuration) + listOf(window, other).map { durationText(it.averageDuration) })
                if (report.options.includeMedications) {
                    add(listOf(strings.intakesPerEpisode) + listOf(window, other).map { it.intakesPerEpisode?.let(numbers::decimal) ?: "–" })
                }
            }
            table(listOf("", strings.cycleWindow(cycleDayText(MenstrualCycles.WINDOW.first), cycleDayText(MenstrualCycles.WINDOW.last)), strings.cycleOtherDays), firstWidth = 215f, rows)
        } else {
            note(strings.cycleTooFew(CycleComparison.MIN_CYCLES))
        }
        note(strings.cycleNote)
        y += 14f
    }

    private fun cycleCalendar(report: ClinicalReport, rows: List<ReportCycleRow>) {
        val labelWidth = 74f
        val rowHeight = 13f
        val byDate = report.days.associateBy { it.date }
        val columns = rows.maxOf { it.days.size }
        val cell = minOf(12f, (width - labelWidth) / columns)
        val windowLength = MenstrualCycles.WINDOW.count { it != 0 }

        fun columnTitles() {
            ensure(14f + 2 * rowHeight)
            for (column in 0 until columns) {
                val day = if (column < 2) column - 2 else column - 1
                if (day != -2 && day != 1 && day % 5 != 0) continue
                canvas.drawText(cycleDayText(day), TextStyle(7f, color = Palette.SECONDARY, align = Align.Center), left + labelWidth + column * cell - 4f, y, cell + 8f)
            }
            y += 11f
        }
        columnTitles()
        for (row in rows) {
            if (y + rowHeight > bottom) {
                newPage()
                columnTitles()
            }
            canvas.drawText(dates.monthDay(row.start), TextStyle(8.5f, color = Palette.SECONDARY), left, y + 1f, labelWidth - 6f)
            row.days.forEachIndexed { column, date ->
                val day = byDate[date]
                val color = when {
                    day?.peak != null -> Palette.PINK
                    day?.isTracked == true -> if (column < windowLength) Palette.WINDOW else Palette.DIVIDER
                    else -> return@forEachIndexed
                }
                canvas.fillRect(left + labelWidth + column * cell + 1f, y + 1.5f, cell - 2f, rowHeight - 3f, color, cornerRadius = 2f)
            }
            y += rowHeight
        }
        y += 6f
        legend(
            listOf(
                strings.dayMigraine to Palette.PINK,
                strings.cycleWindow(cycleDayText(MenstrualCycles.WINDOW.first), cycleDayText(MenstrualCycles.WINDOW.last)) to Palette.WINDOW,
            ),
            itemWidth = 160f,
            indent = 0f,
        )
        y += 8f
    }

    private fun cycleDayText(day: Int): String {
        if (day >= 0) return numbers.integer(day)
        // Without the left-to-right mark, right-to-left text puts the minus after the number.
        val mark = if (strings.rightToLeft) "\u200E" else ""
        return "$mark−${numbers.integer(-day)}"
    }

    fun sleep(sleep: ReportSleep) {
        sectionTitle(strings.sleepTitle, Palette.CYAN)
        val comparison = sleep.comparison
        if (comparison == null) {
            y += text(strings.noHealthData, TextStyle(10f, color = Palette.SECONDARY)) + 16f
            return
        }
        if (comparison.isMeaningful) {
            val groups = listOf(comparison.beforeMigraine, comparison.beforePainFree)
            table(
                listOf("", strings.sleepBeforeMigraine, strings.sleepBeforePainFree),
                firstWidth = 215f,
                listOf(
                    listOf(strings.sleepAverage) + groups.map { durationText(it.averageAsleep) },
                    listOf(strings.sleepAwake) + groups.map { durationText(it.averageAwake) },
                    listOf(strings.sleepShort) + groups.map { share(it.shortNights, it.nights) },
                ),
            )
            note(strings.sleepNote(durationText(comparison.median)))
        } else {
            note(strings.sleepTooFew(SleepComparison.MIN_NIGHTS))
        }
        if (comparison.missingNights > 0) note(strings.sleepMissing(comparison.missingNights))
        y += 14f
    }

    private fun share(count: Int, total: Int): String =
        if (total == 0) "–" else "${numbers.integer(count)}/${numbers.integer(total)} (${numbers.percent((count * 100f / total).roundToInt())})"

    private fun durationText(duration: Duration?): String =
        duration?.let { strings.duration(it.inWholeHours.toInt(), (it.inWholeMinutes % 60).toInt()) } ?: "–"

    private fun note(value: String) {
        val style = TextStyle(8.5f, color = Palette.SECONDARY)
        ensure(canvas.measureHeight(value, style, width) + 6f)
        y += text(value, style) + 6f
    }

    /** The first column has [firstWidth]; the others share the rest. */
    private fun table(titles: List<String>, firstWidth: Float, rows: List<List<String>>) {
        val widths = titles.indices.map { if (it == 0) firstWidth else (width - firstWidth) / (titles.size - 1) }
        tableHeader(titles, widths, size = 7.5f)
        val style = TextStyle(9.5f)
        for ((index, row) in rows.withIndex()) {
            val height = row.indices.maxOf { canvas.measureHeight(row[it], style, widths[it] - 8f) } + 8f
            if (y + height > bottom) {
                newPage()
                tableHeader(titles, widths, size = 7.5f)
            }
            if (index % 2 == 1) canvas.fillRect(left, y, width, height, Palette.TILE)
            var x = left
            row.forEachIndexed { column, value ->
                if (value.isNotEmpty()) canvas.drawText(value, style, x + 4f, y + 4f, widths[column] - 8f)
                x += widths[column]
            }
            y += height
        }
        y += 8f
    }

    fun baseline(report: ClinicalReport) {
        val baseline = report.baseline ?: return
        sectionTitle(strings.baselineTitle, Palette.CYAN)
        val rows = listOf(
            strings.baselineDiagnoses to baseline.diagnoses.joinToString(strings.listSeparator).ifBlank { strings.notSet },
            strings.baselineFrequency to baseline.frequency,
            strings.baselineDuration to baseline.typicalDuration,
            strings.baselineIntensity to strings.intensityOfTen(baseline.typicalIntensity),
            strings.baselineTriggers to baseline.triggers.joinToString(strings.listSeparator).ifBlank { strings.none },
            strings.baselineTreatments to baseline.treatments.joinToString(strings.listSeparator).ifBlank { strings.none },
        )
        keyValueRows(rows)
        y += 14f
    }

    private fun keyValueRows(rows: List<Pair<String, String>>) {
        val keyWidth = 130f
        // A key that fills its column touched the value, for example "Покалывание / парестезии" in Russian.
        val keyTextWidth = keyWidth - 8f
        val keyStyle = TextStyle(9.5f, color = Palette.SECONDARY)
        val valueStyle = TextStyle(10f)
        for ((key, value) in rows) {
            val height = maxOf(
                canvas.measureHeight(key, keyStyle, keyTextWidth),
                canvas.measureHeight(value, valueStyle, width - keyWidth),
            )
            ensure(height + 6f)
            canvas.drawText(key, keyStyle, left, y, keyTextWidth)
            canvas.drawText(value, valueStyle, left + keyWidth, y, width - keyWidth)
            y += height + 6f
        }
    }

    fun painChart(report: ClinicalReport) {
        val chartHeight = 120f
        val axisWidth = 22f
        sectionTitle(strings.painChartTitle, Palette.PINK, contentHeight = chartHeight + 44f)
        val chartLeft = left + axisWidth
        val chartWidth = width - axisWidth
        val axisStyle = TextStyle(7.5f, color = Palette.SECONDARY)
        val days = report.days
        val slot = chartWidth / days.size.coerceAtLeast(1)
        // One rect per run of untracked days: a rect per day leaves hairline seams between the slots.
        var index = 0
        while (index < days.size) {
            if (days[index].isTracked) {
                index++
                continue
            }
            val start = index
            while (index < days.size && !days[index].isTracked) index++
            canvas.fillRect(chartLeft + start * slot, y, (index - start) * slot, chartHeight, Palette.TILE)
        }
        for (level in listOf(0, 5, 10)) {
            val lineY = y + chartHeight - chartHeight * level / 10f
            canvas.strokeLine(chartLeft, lineY, chartLeft + chartWidth, lineY, Palette.DIVIDER, 0.5f)
            canvas.drawText(numbers.integer(level), axisStyle.copy(align = Align.End), left, lineY - 5f, axisWidth - 6f)
        }
        val barWidth = (slot * 0.7f).coerceIn(1f, 10f)
        days.forEachIndexed { index, day ->
            val peak = day.peak ?: return@forEachIndexed
            val barHeight = chartHeight * peak / 10f
            val x = chartLeft + index * slot + (slot - barWidth) / 2
            canvas.fillRect(x, y + chartHeight - barHeight, barWidth, barHeight, severityColor(peak), cornerRadius = barWidth / 2)
        }
        y += chartHeight + 4f
        if (days.isNotEmpty()) {
            val labelWidth = 70f
            canvas.drawText(dates.monthDay(days.first().date), axisStyle, chartLeft, y, labelWidth)
            canvas.drawText(dates.monthDay(days[days.size / 2].date), axisStyle.copy(align = Align.Center), chartLeft + chartWidth / 2 - labelWidth / 2, y, labelWidth)
            canvas.drawText(dates.monthDay(days.last().date), axisStyle.copy(align = Align.End), chartLeft + chartWidth - labelWidth, y, labelWidth)
        }
        y += 16f
        legend(
            buildList {
                add(strings.legendMild(1, 3) to Palette.GREEN)
                add(strings.legendModerate(4, 7) to Palette.ORANGE)
                add(strings.legendSevere(8, 10) to Palette.PINK)
                if (days.any { !it.isTracked }) add(strings.legendNotTracked to Palette.DIVIDER)
            },
        )
        y += 20f
    }

    private fun legend(items: List<Pair<String, Long>>, itemWidth: Float = 100f, indent: Float = 22f) {
        var x = left + indent
        val style = TextStyle(8.5f, color = Palette.SECONDARY)
        for ((label, color) in items) {
            canvas.fillRect(x, y + 2.5f, 7f, 7f, color, cornerRadius = 3.5f)
            canvas.drawText(label, style, x + 11f, y, itemWidth - 10f)
            x += itemWidth
        }
        y += 12f
    }

    fun medicationUse(report: ClinicalReport) {
        val counts = report.episodes
            .flatMap { it.medications }
            .groupingBy { (it.name + " " + it.dose).trim() }
            .eachCount()
            .entries.sortedByDescending { it.value }
        sectionTitle(strings.medicationTitle, Palette.GREEN)
        if (counts.isEmpty()) {
            y += text(strings.noMedications, TextStyle(10f, color = Palette.SECONDARY)) + 16f
            return
        }
        keyValueRows(counts.map { (name, count) -> name to strings.intakes(count) })
        y += 14f
    }

    fun symptomFrequency(report: ClinicalReport) {
        val total = report.episodes.size
        val counts = report.episodes
            .flatMap { it.symptoms }
            .groupingBy { it }
            .eachCount()
            .entries.sortedByDescending { it.value }
        sectionTitle(strings.symptomsTitle, Palette.CYAN)
        if (counts.isEmpty()) {
            y += text(strings.noSymptoms, TextStyle(10f, color = Palette.SECONDARY)) + 16f
            return
        }
        keyValueRows(counts.map { (symptom, count) ->
            symptom to strings.shareOfEpisodes(count, total, (count * 100f / total).roundToInt())
        })
        y += 14f
    }

    fun triggerFrequency(report: ClinicalReport) {
        val frequency = report.triggers
        sectionTitle(strings.triggersTitle, Palette.PURPLE)
        if (frequency.counts.isEmpty()) {
            y += text(strings.noTriggers, TextStyle(10f, color = Palette.SECONDARY)) + 16f
            return
        }
        keyValueRows(frequency.counts.map { count ->
            count.name to strings.shareOfEpisodes(count.episodes, frequency.episodes, (count.episodes * 100f / frequency.episodes).roundToInt())
        })
        val note = buildString {
            append(strings.triggersNote)
            if (frequency.withoutTriggers > 0) append(" ").append(strings.withoutTriggers(frequency.withoutTriggers, frequency.episodes))
        }
        ensure(24f)
        y += text(note, TextStyle(8.5f, color = Palette.SECONDARY)) + 18f
    }

    fun episodeLog(report: ClinicalReport) {
        if (report.episodes.isEmpty()) {
            sectionTitle(strings.episodesTitle, Palette.ORANGE)
            y += text(strings.noEpisodes, TextStyle(10f, color = Palette.SECONDARY)) + 16f
            return
        }
        val columns = tableColumns(report)
        val titles = columns.map { it.title }
        val widths = columns.map { it.width }
        val cellStyle = TextStyle(9f)
        fun rowHeight(values: List<String>) = values.indices.maxOf { canvas.measureHeight(values[it], cellStyle, widths[it] - 8f) } + 10f
        val firstRowHeight = rowHeight(columns.map { it.value(report.episodes.first()) })
        sectionTitle(strings.episodesTitle, Palette.ORANGE, contentHeight = headerHeight(titles, widths) + firstRowHeight)
        tableHeader(titles, widths)
        for ((index, episode) in report.episodes.withIndex()) {
            val values = columns.map { it.value(episode) }
            val rowHeight = rowHeight(values)
            if (y + rowHeight > bottom) {
                newPage()
                tableHeader(titles, widths)
            }
            if (index % 2 == 1) canvas.fillRect(left, y, width, rowHeight, Palette.TILE)
            var x = left
            columns.zip(values).forEach { (column, value) ->
                val style = if (column.id == ColumnId.Pain) cellStyle.copy(weight = Weight.Bold, color = severityColor(episode.intensity)) else cellStyle
                canvas.drawText(value, style, x + 4f, y + 5f, column.width - 8f)
                x += column.width
            }
            y += rowHeight
        }
        canvas.strokeLine(left, y, left + width, y, Palette.DIVIDER, 0.5f)
        y += 18f
    }

    private enum class ColumnId { DateTime, Duration, Pain, Epicenter, Symptoms, Medications, Triggers }

    private class TableColumn(val id: ColumnId, val title: String, val width: Float, val value: (ReportEpisode) -> String)

    private fun tableColumns(report: ClinicalReport): List<TableColumn> {
        val fixed = listOf(
            TableColumn(ColumnId.DateTime, strings.columnDateTime, 92f) { episode ->
                listOfNotNull(
                    dates.fullDate(episode.startedAt.date),
                    dates.time(episode.startedAt),
                    episode.cycleDay?.let { strings.cycleDay(cycleDayText(it)) },
                    episode.sleepBefore?.let { strings.sleepBefore(durationText(it)) },
                ).joinToString("\n")
            },
            TableColumn(ColumnId.Duration, strings.columnDuration, 60f) { durationText(it.duration) },
            TableColumn(ColumnId.Pain, strings.columnPain, 36f) { strings.intensityOfTen(it.intensity) },
            TableColumn(ColumnId.Epicenter, strings.columnEpicenter, 96f) { it.region ?: "–" },
        )
        val flexible = buildList {
            if (report.options.includeSymptoms) add(Triple(ColumnId.Symptoms, strings.columnSymptoms) { e: ReportEpisode -> e.symptoms.joinToString(strings.listSeparator).ifBlank { "–" } })
            if (report.options.includeMedications) add(Triple(ColumnId.Medications, strings.columnMedications) { e: ReportEpisode ->
                e.medications.joinToString("\n") { intakeText(it, e) }.ifBlank { "–" }
            })
            if (report.options.includeTriggers) add(Triple(ColumnId.Triggers, strings.columnTriggers) { e: ReportEpisode -> e.triggers.joinToString(strings.listSeparator).ifBlank { "–" } })
        }
        val remaining = width - fixed.sumOf { it.width.toDouble() }.toFloat()
        val fixedColumns = if (flexible.isEmpty()) {
            fixed.last().let { last -> fixed.dropLast(1) + TableColumn(last.id, last.title, last.width + remaining, last.value) }
        } else fixed
        return fixedColumns + flexible.map { (id, title, value) -> TableColumn(id, title, remaining / flexible.size, value) }
    }

    private fun intakeText(intake: ReportIntake, episode: ReportEpisode): String {
        val name = "${intake.name} ${intake.dose}".trim()
        val takenAt = intake.takenAt ?: return name
        val time = dates.time(takenAt)
        return if (takenAt.date == episode.startedAt.date) "$name\n$time" else "$name\n${dates.monthDay(takenAt.date)} $time"
    }

    private fun headerStyle(size: Float) = TextStyle(size, Weight.Bold, Palette.SECONDARY)

    /** A title of a narrow column can wrap in a long language, and must not run into the first row. */
    private fun headerHeight(titles: List<String>, widths: List<Float>, size: Float = 8.5f): Float =
        maxOf(20f, titles.indices.maxOf { canvas.measureHeight(strings.uppercase(titles[it]), headerStyle(size), widths[it] - 8f) } + 11f)

    private fun tableHeader(titles: List<String>, widths: List<Float>, size: Float = 8.5f) {
        val style = headerStyle(size)
        val height = headerHeight(titles, widths, size)
        ensure(height + 24f)
        canvas.fillRect(left, y, width, height, Palette.DIVIDER, cornerRadius = 4f)
        var x = left
        titles.zip(widths).forEach { (title, columnWidth) ->
            if (title.isNotEmpty()) canvas.drawText(strings.uppercase(title), style, x + 4f, y + 5.5f, columnWidth - 8f)
            x += columnWidth
        }
        y += height
    }

    fun disclaimer() {
        val style = TextStyle(8f, color = Palette.SECONDARY)
        val height = canvas.measureHeight(strings.disclaimer, style, width)
        // The line may go into the footer space above the page number, so it never fills a page alone.
        y = minOf(y, bottom + FOOTER_SPACE - height - 6f)
        text(strings.disclaimer, style)
    }
}

private fun severityColor(intensity: Int): Long = when (intensity) {
    in 1..3 -> Palette.GREEN
    in 4..7 -> Palette.ORANGE
    else -> Palette.PINK
}
