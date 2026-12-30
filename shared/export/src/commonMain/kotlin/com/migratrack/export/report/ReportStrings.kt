package com.migratrack.export.report

/**
 * Every text of the PDF and the XLSX, in the language of the app.
 * Counts come in as numbers, and the implementation formats them and picks the plural form;
 * dates come in already formatted. The examples are the English texts.
 */
interface ReportStrings {
    // Language

    /** Whether the language reads from right to left. The PDF then mirrors its layout, and the XLSX its sheets. */
    val rightToLeft: Boolean

    /** [text] in upper case by the rules of the language: Turkish "i" becomes "İ". */
    fun uppercase(text: String): String

    // PDF: header and footer

    /** "Migraine Diary Report" */
    val title: String

    /** "MigraTrack · Page 2" */
    fun page(number: Int): String

    /** "Patient: Alex Morgan" */
    fun patient(name: String): String

    /** "Jul 20 – Oct 17 (Last 90 Days)" */
    fun rangeWithTitle(range: String, title: String): String

    /** "Generated Oct 17, 2026" */
    fun generated(date: String): String

    /** "Self-reported data logged in MigraTrack. …" */
    val disclaimer: String

    // PDF: stat tiles

    /** "Episodes recorded" */
    val statEpisodes: String

    /** "Migraine days" */
    val statMigraineDays: String

    /** "Pain-free days" */
    val statPainFreeDays: String

    /** "Average intensity /10" */
    val statAverageIntensity: String

    /** "Tracking started on Oct 20, 2026. 84 earlier days of this range have no records …" */
    fun untrackedNote(trackedSince: String, days: Int): String

    // PDF: sections

    /** "Monthly Summary" */
    val monthlyTitle: String

    /** "Month" */
    val columnMonth: String

    /** "Triptan days" */
    val columnTriptanDays: String

    /** "Simple analgesic days" */
    val columnAnalgesicDays: String

    /** "Acute medication days" */
    val columnAcuteDays: String

    /** "* Reaches a limit of the ICHD-3 for medication overuse: 10 triptan days or 15 simple analgesic days in a month, …" */
    fun overuseNote(triptanDays: Int, analgesicDays: Int, months: Int): String

    /** "Average duration" */
    val averageDuration: String

    /** "Medication intakes per episode" */
    val intakesPerEpisode: String

    /** "Apple Health gives no data for this range." */
    val noHealthData: String

    /** "Menstrual Cycle" */
    val cycleTitle: String

    /** "Days −2 to 3" */
    fun cycleWindow(from: String, to: String): String

    /** "Other days" */
    val cycleOtherDays: String

    /** "Cycles with a migraine on these days" */
    val cycleShare: String

    /** "Day 1 is the first day of menstruation. There is no day 0. The comparison does not show a cause." */
    val cycleNote: String

    /** "Periods with complete data that the comparison needs: 3." */
    fun cycleTooFew(cycles: Int): String

    /** "Cycle day 3", under the date of an episode */
    fun cycleDay(day: String): String

    /** "Sleep", also the name of the XLSX sheet */
    val sleepTitle: String

    /** "Before migraine days" */
    val sleepBeforeMigraine: String

    /** "Before pain-free days" */
    val sleepBeforePainFree: String

    /** "Average sleep" */
    val sleepAverage: String

    /** "Average time awake" */
    val sleepAwake: String

    /** "Short nights" */
    val sleepShort: String

    /** "A short night is at least 1 hour below the median sleep of the patient (7 h 10 min). …" */
    fun sleepNote(median: String): String

    /** "Nights with no data: 4" */
    fun sleepMissing(nights: Int): String

    /** "Nights of each kind that the comparison needs: 5." */
    fun sleepTooFew(nights: Int): String

    /** "Sleep 6 h 20 min", under the date of an episode */
    fun sleepBefore(duration: String): String

    /** "Baseline Profile" */
    val baselineTitle: String

    /** "Diagnoses" */
    val baselineDiagnoses: String

    /** "Monthly frequency" */
    val baselineFrequency: String

    /** "Typical duration" */
    val baselineDuration: String

    /** "Typical intensity" */
    val baselineIntensity: String

    /** "Known triggers" */
    val baselineTriggers: String

    /** "Treatment blueprint" */
    val baselineTreatments: String

    /** "Pain Intensity Timeline (1–10)" */
    val painChartTitle: String

    /** "Mild 1–3" */
    fun legendMild(from: Int, to: Int): String

    /** "Moderate 4–7" */
    fun legendModerate(from: Int, to: Int): String

    /** "Severe 8–10" */
    fun legendSevere(from: Int, to: Int): String

    /** "Not tracked" */
    val legendNotTracked: String

    /** "Medication Use" */
    val medicationTitle: String

    /** "No medication intakes logged in this range." */
    val noMedications: String

    /** "8 intakes" */
    fun intakes(count: Int): String

    /** "Aura & Warning Symptoms" */
    val symptomsTitle: String

    /** "No aura or sensory symptoms logged in this range." */
    val noSymptoms: String

    /** "3 of 11 episodes (27%)" */
    fun shareOfEpisodes(count: Int, episodes: Int, percent: Int): String

    /** "Possible Triggers Noted" */
    val triggersTitle: String

    /** "No triggers noted in this range." */
    val noTriggers: String

    /** "Counts show how often the patient noted a trigger with an episode. They do not show a cause." */
    val triggersNote: String

    /** "1 of 3 episodes has no triggers noted." */
    fun withoutTriggers(withoutTriggers: Int, episodes: Int): String

    /** "Episodes" */
    val episodesTitle: String

    /** "No episodes recorded in this range." */
    val noEpisodes: String

    // PDF: episode table, shown in upper case

    /** "Date & Time" */
    val columnDateTime: String

    /** "Pain" */
    val columnPain: String

    /** "Location" */
    val columnEpicenter: String

    /** "Symptoms" */
    val columnSymptoms: String

    /** "Medications" */
    val columnMedications: String

    /** "Triggers" */
    val columnTriggers: String

    /** "Duration" */
    val columnDuration: String

    /** "3 h 20 min", or "45 min" under an hour */
    fun duration(hours: Int, minutes: Int): String

    // PDF and XLSX

    /** "6/10" */
    fun intensityOfTen(intensity: Int): String

    /** "Not set", for an empty name or an empty diagnosis list */
    val notSet: String

    /** "None", for an empty list of triggers or treatments */
    val none: String

    /** ", " between the items of a list: medications, triggers, symptoms and diagnoses */
    val listSeparator: String

    // XLSX: sheet names

    /** "Episodes" */
    val sheetEpisodes: String

    /** "Medications" */
    val sheetMedications: String

    /** "Daily Pain" */
    val sheetDailyPain: String

    /** "Profile" */
    val sheetProfile: String

    // XLSX: column headers

    /** "Started" */
    val headerStarted: String

    /** "Ended" */
    val headerEnded: String

    /** "Duration (min)" */
    val headerDuration: String

    /** "Pain Intensity (1–10)" */
    val headerPainIntensity: String

    /** "Pain Location" */
    val headerEpicenter: String

    /** "Aura & Sensory Symptoms" */
    val headerSymptoms: String

    /** "Medications" */
    val headerMedications: String

    /** "Possible Triggers" */
    val headerTriggers: String

    /** "Episode Started" */
    val headerEpisodeStarted: String

    /** "Medication" */
    val headerMedication: String

    /** "Dose" */
    val headerDose: String

    /** "Date" */
    val headerDate: String

    /** "Sleep (min)" */
    val headerSleep: String

    /** "Awake (min)" */
    val headerAwake: String

    /** "Peak Pain Intensity (1–10, 0 = pain-free)" */
    val headerPeakPain: String

    /** "Day" */
    val headerDay: String

    /** "Field" */
    val headerField: String

    /** "Value" */
    val headerValue: String

    // XLSX: values

    /** "Migraine" */
    val dayMigraine: String

    /** "Pain-Free" */
    val dayPainFree: String

    /** "Not Tracked" */
    val dayNotTracked: String

    /** "Patient" */
    val profilePatient: String

    /** "Report Range" */
    val profileRange: String

    /** "Tracked Since" */
    val profileTrackedSince: String

    /** "Diagnoses" */
    val profileDiagnoses: String

    /** "Monthly Frequency" */
    val profileFrequency: String

    /** "Typical Duration" */
    val profileDuration: String

    /** "Typical Intensity" */
    val profileIntensity: String

    /** "Known Triggers" */
    val profileTriggers: String

    /** "Treatment Blueprint" */
    val profileTreatments: String

    /** "2026-07-20 to 2026-10-17" */
    fun isoRange(from: String, to: String): String
}
