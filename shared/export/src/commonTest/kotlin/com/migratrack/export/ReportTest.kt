package com.migratrack.export

import com.migratrack.domain.model.ExportPreferences
import com.migratrack.domain.model.ExportRange
import com.migratrack.domain.model.NotedTrigger
import com.migratrack.domain.model.SleepPhase
import com.migratrack.export.format.DateFormats
import com.migratrack.export.format.NumberFormats
import com.migratrack.export.pdf.PdfRenderer
import com.migratrack.export.pdf.ReportCanvas
import com.migratrack.export.pdf.ReportPdf
import com.migratrack.export.pdf.TextStyle
import com.migratrack.export.report.ClinicalReport
import com.migratrack.export.report.HealthData
import com.migratrack.export.report.ReportStrings
import com.migratrack.export.xlsx.Cell
import com.migratrack.export.xlsx.ReportWorkbook
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toInstant

class ReportTest {

    @Test
    fun reportKeepsOnlyEpisodesInsideTheRange() {
        val episodes = listOf(episode(24), episode(1), episode(25, month = 7))
        val report = report(episodes, ExportPreferences(range = ExportRange.Last30Days))

        assertEquals(2, report.stats.episodes)
        assertEquals(28, report.stats.painFreeDays)
        assertEquals(30, report.days.size)
        assertEquals(listOf("Ibuprofen 400mg", "Riboflavin 400mg"), report.baseline?.treatments)
    }

    @Test
    fun anEpisodeThatStartedBeforeTheRangeStillMarksItsDaysInTheRange() {
        val before = episode(24, month = 9)
        val report = report(listOf(before.copy(endedAt = before.startedAt + 48.hours)), ExportPreferences(range = ExportRange.Last30Days))

        assertEquals(LocalDate(2026, 9, 25), report.from)
        assertEquals(0, report.stats.episodes)
        assertEquals(2, report.stats.migraineDays)
    }

    @Test
    fun freshInstallReportHasOnePainFreeDayNotNinety() {
        val report = report(emptyList(), trackedSince = TODAY)

        assertEquals(1, report.stats.painFreeDays)
    }

    @Test
    fun reportCountsPainFreeDaysOnlyFromTheTrackingStart() {
        // Tracking started on Oct 20. The user also logged an earlier attack on Oct 10.
        val report = report(listOf(episode(22), episode(10)), trackedSince = LocalDate(2026, 10, 20))

        assertEquals(2, report.stats.migraineDays)
        assertEquals(4, report.stats.painFreeDays)
        assertEquals(84, report.stats.untrackedDays)
        assertEquals(listOf(false, true), report.days.filter { it.date in LocalDate(2026, 10, 9)..LocalDate(2026, 10, 10) }.map { it.isTracked })

        val daily = ReportWorkbook.sheets(report, EnglishReportStrings).single { it.name == "Daily Pain" }.rows
        assertEquals(84, daily.count { it.last() == Cell.Text("Not Tracked") })
        assertEquals(4, daily.count { it.last() == Cell.Text("Pain-Free") })

        val canvas = RecordingRenderer()
        ReportPdf.render(report, canvas, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats)
        assertTrue(canvas.texts.any { it.startsWith("Tracking started on Oct 20, 2026. 84 earlier days") })
        assertTrue("Not tracked" in canvas.texts)
    }

    @Test
    fun reportOfAFullyTrackedRangeHasNoTrackingNote() {
        val canvas = RecordingRenderer()
        ReportPdf.render(report(listOf(episode(20))), canvas, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats)

        assertFalse(canvas.texts.any { it.startsWith("Tracking started") || it == "Not tracked" })
    }

    @Test
    fun workbookDropsSheetsAndColumnsThatTheTogglesExclude() {
        val all = ReportWorkbook.sheets(report(listOf(episode(20))), EnglishReportStrings)
        assertEquals(listOf("Episodes", "Monthly Summary", "Medications", "Daily Pain", "Profile"), all.map { it.name })
        assertEquals("Possible Triggers", all.first().columns.last().title)
        assertEquals(8, all.first().columns.size)

        val bare = ReportWorkbook.sheets(
            report(
                listOf(episode(20)),
                ExportPreferences(includeMedications = false, includeSymptoms = false, includePainCharts = false, includeTriggers = false),
            ),
            EnglishReportStrings,
        )
        assertEquals(listOf("Episodes", "Monthly Summary", "Profile"), bare.map { it.name })
        assertEquals(4, bare[1].columns.size)
        assertEquals(5, bare.first().columns.size)
    }

    @Test
    fun longEpisodeLogBreaksOntoNewPagesInsideTheMargins() {
        val episodes = (1..24).map { episode(it) } + (1..30).map { episode(it, month = 9) }
        val canvas = RecordingRenderer()
        ReportPdf.render(report(episodes), canvas, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats)

        assertTrue(canvas.pages >= 2, "expected several pages, got ${canvas.pages}")
        assertTrue(canvas.maxContentBottom <= ReportPdf.PAGE_HEIGHT - 40f, "content ran into the bottom margin")
        assertTrue(canvas.texts.any { it == "Аня Морозова" || it.contains("Аня Морозова") })
    }

    @Test
    fun disclaimerNeverFillsTheLastPageAlone() {
        val days = (0 until 80).map { TODAY.minus(it, DateTimeUnit.DAY) }
        for (count in 1..days.size) {
            val canvas = RecordingRenderer()
            ReportPdf.render(report(days.take(count).map { episode(it.day, it.month.number) }), canvas, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats)

            val lastPage = canvas.pageTexts.last().filterNot { it.startsWith("MigraTrack · Page") }
            assertTrue(lastPage.size > 1, "$count episodes: the last page has only $lastPage")
            assertTrue(canvas.maxContentBottom <= ReportPdf.PAGE_HEIGHT - 40f, "$count episodes: content ran into the footer")
        }
    }

    @Test
    fun pdfLeavesOutTheChartWhenItIsSwitchedOff() {
        val canvas = RecordingRenderer()
        ReportPdf.render(report(listOf(episode(20)), ExportPreferences(includePainCharts = false)), canvas, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats)
        assertFalse(canvas.texts.any { it.startsWith("Pain Intensity Timeline") })
    }

    @Test
    fun reportCountsTheEpisodesThatNotedEachTrigger() {
        val episodes = listOf(episode(20), episode(21, triggers = listOf("caffeine", "poor-sleep")), episode(22, triggers = emptyList()))
        val report = report(episodes)

        assertEquals(listOf("Caffeine Withdrawal / Excess" to 2, "Poor / Irregular Sleep" to 1), report.triggers.counts.map { it.name to it.episodes })
        assertEquals(1, report.triggers.withoutTriggers)
        assertEquals(listOf("Caffeine Withdrawal / Excess", "Poor / Irregular Sleep"), report.episodes[1].triggers)
    }

    @Test
    fun pdfLeavesAGapBetweenAKeyAndItsValue() {
        val canvas = RecordingRenderer().also { ReportPdf.render(report(listOf(episode(20))), it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        val index = canvas.texts.indexOf("Monthly frequency")
        val (keyX, keyWidth) = canvas.boxes.getValue(canvas.texts[index])
        val (valueX, _) = canvas.boxes.getValue(canvas.texts[index + 1])
        assertTrue(keyX + keyWidth < valueX, "The key box ends at ${keyX + keyWidth}, the value starts at $valueX.")
    }

    @Test
    fun pdfShowsTriggerFrequencyAsAShareOfEpisodesOnlyWhenSwitchedOn() {
        val episodes = listOf(episode(20), episode(21, triggers = emptyList()))
        val on = RecordingRenderer().also { ReportPdf.render(report(episodes), it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        assertTrue("Possible Triggers Noted" in on.texts)
        assertTrue("1 of 2 episodes (50%)" in on.texts)
        assertTrue(on.texts.any { it.contains("do not show a cause") && it.contains("1 of 2 episodes has no triggers noted") })
        assertTrue("TRIGGERS" in on.texts)

        val off = RecordingRenderer().also { ReportPdf.render(report(episodes, ExportPreferences(includeTriggers = false)), it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        assertFalse("Possible Triggers Noted" in off.texts)
        assertFalse("TRIGGERS" in off.texts)
    }

    @Test
    fun reportShowsTheMedicationTimeThatTheUserEntered() {
        val logged = episode(20)
        val first = logged.medications.single()
        val doses = listOf(first.copy(takenAt = first.takenAt + 2.hours), first.copy(takenAt = first.takenAt + 20.hours))
        val report = report(listOf(logged.copy(medications = doses)))

        val canvas = RecordingRenderer().also { ReportPdf.render(report, it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        val times = report.episodes.single().medications.map { requireNotNull(it.takenAt) }
        assertTrue(
            "Ibuprofen 400mg\n${EnglishDateFormats.time(times[0])}\nIbuprofen 400mg\nOct 21 ${EnglishDateFormats.time(times[1])}" in canvas.texts,
            canvas.texts.toString(),
        )
        assertTrue("2 intakes" in canvas.texts)

        val medications = ReportWorkbook.sheets(report, EnglishReportStrings).single { it.name == "Medications" }
        assertEquals("Date & Time", medications.columns[3].title)
        assertEquals(times.map(Cell::DateTime), medications.rows.map { it[3] })
    }

    @Test
    fun reportShowsNoTimeForAMedicationWithoutOne() {
        val report = report(listOf(episode(20)))

        val canvas = RecordingRenderer().also { ReportPdf.render(report, it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        assertTrue("Ibuprofen 400mg" in canvas.texts)
        assertFalse(canvas.texts.any { it.contains(" at ") && it.startsWith("Ibuprofen") })

        val medications = ReportWorkbook.sheets(report, EnglishReportStrings).single { it.name == "Medications" }
        assertEquals("Episode Started", medications.columns.first().title)
        assertEquals(Cell.Empty, medications.rows.single()[3])
        assertEquals(Cell.DateTime(LocalDateTime(2026, 10, 20, 9, 30)), medications.rows.single().first())
    }

    @Test
    fun reportShowsTheEndAndTheDurationOfAnEndedEpisode() {
        val ended = episode(20).let { it.copy(endedAt = it.startedAt + 3.hours + 20.minutes) }
        val report = report(listOf(ended, episode(21)))

        val canvas = RecordingRenderer().also { ReportPdf.render(report, it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        assertTrue("DURATION" in canvas.texts)
        assertTrue("3 h 20 min" in canvas.texts)

        val episodes = ReportWorkbook.sheets(report, EnglishReportStrings).first()
        assertEquals(listOf("Started", "Ended", "Duration (min)"), episodes.columns.take(3).map { it.title })
        assertEquals(listOf(Cell.DateTime(LocalDateTime(2026, 10, 20, 12, 50)), Cell.Number(200.0)), episodes.rows[0].subList(1, 3))
        assertEquals(listOf(Cell.Empty, Cell.Empty), episodes.rows[1].subList(1, 3))
    }

    @Test
    fun pdfWritesDatesAndNumbersInTheFormatsOfTheRegion() {
        val dayFirst = object : DateFormats by EnglishDateFormats {
            override fun fullDate(date: LocalDate) = "${date.day} ${shortMonth(date.month)} ${date.year}"
        }
        val decimalComma = object : NumberFormats by EnglishNumberFormats {
            override fun decimal(value: Double) = EnglishNumberFormats.decimal(value).replace('.', ',')
        }
        val episodes = listOf(episode(20, intensity = 5), episode(21, intensity = 6))
        val canvas = RecordingRenderer().also { ReportPdf.render(report(episodes), it, EnglishReportStrings, dayFirst, decimalComma) }

        assertTrue("5,5" in canvas.texts)
        assertTrue(canvas.texts.any { it.contains("Generated 24 Oct 2026") })
        assertTrue(canvas.texts.any { it.startsWith("20 Oct 2026\n") })
    }

    @Test
    fun pdfColorsThePainColumnByItsIdAlsoWhenTheTitleIsTranslated() {
        val polishTitle = object : ReportStrings by EnglishReportStrings {
            override val columnPain = "Ból"
        }
        val canvas = RecordingRenderer().also {
            ReportPdf.render(report(listOf(episode(20, intensity = 9))), it, polishTitle, EnglishDateFormats, EnglishNumberFormats)
        }

        val painCell = canvas.styles.getValue("9/10")
        assertEquals(TextStyle.Weight.Bold, painCell.weight)
        assertTrue("BÓL" in canvas.texts)
    }

    @Test
    fun triggerNoteEndsWithTheEpisodesThatHaveNoTriggers() {
        val canvas = RecordingRenderer().also {
            ReportPdf.render(report(listOf(episode(20), episode(21, triggers = emptyList()), episode(22, triggers = emptyList()))), it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats)
        }
        assertTrue(canvas.texts.any { it.endsWith("They do not show a cause. 2 of 3 episodes have no triggers noted.") })
    }

    @Test
    fun listsUseTheSeparatorOfTheLanguage() {
        val japanese = object : ReportStrings by EnglishReportStrings {
            override val listSeparator = "、"
        }
        val report = report(listOf(episode(20)))
        val symptoms = report.episodes.single().symptoms.joinToString("、")
        val treatments = report.baseline!!.treatments.joinToString("、")
        assertTrue(symptoms.contains("、") && treatments.contains("、"))

        val pdf = RecordingRenderer().also { ReportPdf.render(report, it, japanese, EnglishDateFormats, EnglishNumberFormats) }
        assertTrue(symptoms in pdf.texts, pdf.texts.toString())
        assertTrue(treatments in pdf.texts, pdf.texts.toString())
        val cells = ReportWorkbook.sheets(report, japanese).flatMap { it.rows.flatten() }
        assertTrue(Cell.Text(symptoms) in cells)
        assertTrue(Cell.Text(treatments) in cells)
    }

    @Test
    fun rightToLeftPdfMirrorsTheLayoutButNotTheText() {
        val arabic = object : ReportStrings by EnglishReportStrings {
            override val rightToLeft = true
        }
        val episodes = listOf(episode(20, intensity = 9))
        val ltr = RecordingRenderer().also { ReportPdf.render(report(episodes), it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }
        val rtl = RecordingRenderer().also { ReportPdf.render(report(episodes), it, arabic, EnglishDateFormats, EnglishNumberFormats) }

        assertEquals(ltr.texts, rtl.texts)
        val tile = ltr.boxes.getValue("Episodes recorded")
        val mirrored = rtl.boxes.getValue("Episodes recorded")
        assertEquals(ReportPdf.PAGE_WIDTH - tile.first - tile.second, mirrored.first)
        assertTrue(mirrored.first > ReportPdf.PAGE_WIDTH / 2)
        assertTrue(rtl.styles.values.all { it.rightToLeft })
        assertFalse(ltr.styles.values.any { it.rightToLeft })
    }

    @Test
    fun rightToLeftPdfKeepsTheMinusBeforeTheCycleDay() {
        val arabic = object : ReportStrings by EnglishReportStrings {
            override val rightToLeft = true
        }
        val report = report(emptyList(), health = HealthData(flowDays = setOf(LocalDate(2026, 10, 1))))
        val canvas = RecordingRenderer().also { ReportPdf.render(report, it, arabic, EnglishDateFormats, EnglishNumberFormats) }

        assertTrue("\u200E−2" in canvas.texts)
        assertFalse("−2" in canvas.texts)
    }

    @Test
    fun painChartStaysOnThePageOfItsTitle() {
        for (range in ExportRange.entries) {
            val canvas = pdf(report(listOf(episode(20)), ExportPreferences(range = range)))
            val page = canvas.pageTexts.single { "Pain Intensity Timeline (1–10)" in it }
            assertTrue("Mild 1–3" in page, range.name)
        }
    }

    @Test
    fun episodeTableStartsOnThePageOfItsTitle() {
        for (triggers in 0..20) {
            val episode = episode(20).copy(triggers = List(triggers) { NotedTrigger("custom-$it", "Trigger $it") })
            val canvas = pdf(report(listOf(episode)))
            val page = canvas.pageTexts.single { "Episodes" in it }
            assertTrue(page.any { it.startsWith("Oct 20, 2026") }, "$triggers triggers")
        }
    }

    @Test
    fun tableHeadersUseTheUpperCaseOfTheLanguage() {
        val turkish = object : ReportStrings by EnglishReportStrings {
            override val columnSymptoms = "Belirtiler"
            override fun uppercase(text: String) = text.replace('i', 'İ').uppercase()
        }
        val canvas = RecordingRenderer().also {
            ReportPdf.render(report(listOf(episode(20))), it, turkish, EnglishDateFormats, EnglishNumberFormats)
        }
        assertTrue("BELİRTİLER" in canvas.texts)
    }

    @Test
    fun pdfAndWorkbookGiveTheNumbersOfEachMonth() {
        val report = report((1..15).map { episode(it) } + episode(30, month = 9), ExportPreferences(range = ExportRange.Last30Days))
        val canvas = pdf(report)

        assertTrue("MONTHLY SUMMARY" !in canvas.texts && "Monthly Summary" in canvas.texts)
        assertTrue("Sep 2026\nSep 25 – Sep 30" in canvas.texts)
        assertTrue("15 *" in canvas.texts)
        assertTrue(canvas.texts.any { it.startsWith("* Reaches a limit of the ICHD-3") })
        assertTrue("Oct 2026" in canvas.texts)

        val sheet = ReportWorkbook.sheets(report, EnglishReportStrings).single { it.name == "Monthly Summary" }
        assertEquals(
            listOf("2026-10", "2026-10-01 to 2026-10-24").map(Cell::Text) + listOf(15.0, 6.0, 0.0, 15.0, 15.0).map(Cell::Number),
            sheet.rows.last(),
        )
    }

    @Test
    fun pdfOfAYearHasTheMonthTableButNoCalendars() {
        val canvas = pdf(report(listOf(episode(20)), ExportPreferences(range = ExportRange.Last365Days)))

        assertTrue("Oct 2026\nOct 1 – Oct 24" in canvas.texts)
        assertFalse("Oct 2026" in canvas.texts)
    }

    @Test
    fun monthlySummaryKeepsOnlyThePainWithoutMedications() {
        val canvas = pdf(report((1..15).map { episode(it) }, ExportPreferences(includeMedications = false)))

        assertTrue("Monthly Summary" in canvas.texts)
        assertFalse(canvas.texts.any { it.contains("analgesic", ignoreCase = true) || it.contains("acute", ignoreCase = true) })
    }

    @Test
    fun cycleSectionComparesTheWindowWithOtherDays() {
        val starts = listOf(LocalDate(2026, 8, 5), LocalDate(2026, 9, 2), LocalDate(2026, 9, 30))
        val report = report(listOf(episode(5, month = 8), episode(1, month = 9), episode(20)), health = HealthData(flowDays = starts.toSet()))
        val canvas = pdf(report)

        assertTrue("2/3 (67%)" in canvas.texts)
        assertTrue("2/15 (13%)" in canvas.texts)
        assertTrue("DAYS −2 TO 3" in canvas.texts)
        assertTrue(canvas.texts.any { it.endsWith("\nCycle day −1") })
        assertTrue(canvas.texts.any { it.contains("does not show a cause") && it.contains("There is no day 0") })
        assertEquals(30, report.cycle!!.rows.first().days.size + 2)
    }

    @Test
    fun healthSectionsSayWhenTheyHaveNoOrTooLittleData() {
        val none = pdf(report(listOf(episode(20)), health = HealthData(emptySet(), emptyList())))
        assertEquals(2, none.texts.count { it == "Apple Health gives no data for this range." })

        val little = pdf(report(listOf(episode(20)), health = HealthData(setOf(LocalDate(2026, 10, 1)), listOf(night(19)))))
        assertTrue("Periods with complete data that the comparison needs: 3." in little.texts)
        assertTrue("Nights of each kind that the comparison needs: 5." in little.texts)

        val off = pdf(report(listOf(episode(20))))
        assertFalse("Sleep" in off.texts || "Menstrual Cycle" in off.texts)
    }

    @Test
    fun sleepSectionComparesTheNightsAndTheWorkbookListsThem() {
        val report = report((11..15).map { episode(it) }, health = HealthData(sleepPhases = (1..24).map { night(it, hours = if (it in 11..15) 5 else 8) }))
        val canvas = pdf(report)

        assertTrue("5/5 (100%)" in canvas.texts)
        assertTrue("0/19 (0%)" in canvas.texts)
        assertTrue(canvas.texts.any { it.contains("(8 h 0 min)") })
        assertTrue("Nights with no data: 66" in canvas.texts)
        assertTrue(canvas.texts.any { it.endsWith("\nSleep 5 h 0 min") })

        val sheet = ReportWorkbook.sheets(report, EnglishReportStrings).single { it.name == "Sleep" }
        assertEquals(24, sheet.rows.size)
        assertEquals(listOf(Cell.Text("2026-10-11"), Cell.Number(300.0), Cell.Empty), sheet.rows[10])
    }

    /** Ends at 07:00 UTC on [day] of October. */
    private fun night(day: Int, hours: Int = 8): SleepPhase {
        val end = LocalDateTime(2026, 10, day, 7, 0).toInstant(TimeZone.UTC)
        return SleepPhase("watch", end - hours.hours, end, isAsleep = true)
    }

    private fun pdf(report: ClinicalReport) =
        RecordingRenderer().also { ReportPdf.render(report, it, EnglishReportStrings, EnglishDateFormats, EnglishNumberFormats) }

    /** Records draw calls. Text wraps at half the font size per character, 1.2 × font size per line. */
    private class RecordingRenderer : PdfRenderer, ReportCanvas {
        override val pageWidth = ReportPdf.PAGE_WIDTH
        override val pageHeight = ReportPdf.PAGE_HEIGHT
        var pages = 0
        var maxContentBottom = 0f
        val texts = mutableListOf<String>()
        val styles = mutableMapOf<String, TextStyle>()
        /** The x and the width of the box of each text. */
        val boxes = mutableMapOf<String, Pair<Float, Float>>()
        val pageTexts = mutableListOf<MutableList<String>>()

        override fun render(pageWidth: Float, pageHeight: Float, draw: (ReportCanvas) -> Unit): ByteArray {
            draw(this)
            return ByteArray(0)
        }

        override fun beginPage() {
            pages++
            pageTexts += mutableListOf<String>()
        }

        override fun measureHeight(text: String, style: TextStyle, maxWidth: Float): Float {
            val charsPerLine = (maxWidth / (style.size * 0.5f)).toInt().coerceAtLeast(1)
            return ((text.length + charsPerLine - 1) / charsPerLine).coerceAtLeast(1) * style.size * 1.2f
        }

        override fun drawText(text: String, style: TextStyle, x: Float, y: Float, maxWidth: Float) {
            texts += text
            styles[text] = style
            boxes[text] = x to maxWidth
            pageTexts.last() += text
            // The footer sits in the bottom margin on purpose.
            if (!text.startsWith("MigraTrack · Page")) {
                maxContentBottom = maxOf(maxContentBottom, y + measureHeight(text, style, maxWidth))
            }
        }

        override fun fillRect(x: Float, y: Float, width: Float, height: Float, color: Long, cornerRadius: Float) {
            if (y > 6f) maxContentBottom = maxOf(maxContentBottom, y + height)
        }

        override fun strokeLine(x1: Float, y1: Float, x2: Float, y2: Float, color: Long, width: Float) = Unit
    }
}
