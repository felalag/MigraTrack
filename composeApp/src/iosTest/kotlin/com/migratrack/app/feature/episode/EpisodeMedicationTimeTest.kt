package com.migratrack.app.feature.episode

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.migratrack.app.di.AppGraph
import com.migratrack.app.di.LocalAppGraph
import com.migratrack.app.platform.AppInfo
import com.migratrack.app.platform.DatePickerMode
import com.migratrack.app.platform.FileSharing
import com.migratrack.app.platform.PlatformServices
import com.migratrack.app.platform.SheetAction
import com.migratrack.app.platform.SystemDialogs
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.data.AppleDatabase
import com.migratrack.data.LocalStore
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.LogSource
import com.migratrack.domain.model.MedicationIntake
import com.migratrack.domain.model.MedicationRole
import com.migratrack.domain.model.PainIntensity
import com.migratrack.domain.platform.NoMenstruationDataSource
import com.migratrack.domain.platform.NoSleepDataSource
import com.migratrack.export.ExportFile
import com.migratrack.export.pdf.PdfRenderer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/** The form gives each dose its own time, and takes a second dose of a medication it already has. */
@OptIn(ExperimentalTestApi::class)
class EpisodeMedicationTimeTest {
    private val dialogs = ScriptedDialogs()
    private val graph = AppGraph(
        PlatformServices(
            store = LocalStore(AppleDatabase.driver(emptyDirectory()), Dispatchers.Unconfined),
            dialogs = dialogs,
            files = NoFiles,
            sleep = NoSleepDataSource,
            menstruation = NoMenstruationDataSource,
            pdfRenderer = PdfRenderer { _, _, _ -> ByteArray(0) },
            appInfo = AppInfo(version = "1.0", build = "1", isDebug = true),
        ),
    )
    private val id = EpisodeId("stored")
    private val startedAt = Instant.fromEpochSeconds((Clock.System.now() - 3.days).epochSeconds / 60 * 60)

    @Test
    fun aSecondDoseGetsTheTimeThatTheUserPicks() = runComposeUiTest {
        show(startedAt, endedAt = startedAt + 9.hours)
        dialogs.picked = startedAt + 6.hours

        onNodeWithText("Add Medication", substring = true).performScrollTo().performClick()
        waitUntil { count("Ibuprofen") == 2 && dialogs.initial != null }
        waitForIdle()
        onNodeWithText("Update Episode").performClick()

        waitUntil { stored().medications.size == 2 }
        assertEquals(startedAt, dialogs.initial)
        assertEquals(listOf("ibuprofen-400", "ibuprofen-400"), stored().medications.map { it.medicationId })
        assertEquals(listOf(null, startedAt + 6.hours), stored().medications.map(stored()::enteredTime))
    }

    @Test
    fun aMedicationAddedWhileTheEpisodeGoesOnIsTakenNow() = runComposeUiTest {
        val recent = Clock.System.now() - 2.hours
        show(recent, endedAt = null)

        onNodeWithText("Add Medication", substring = true).performScrollTo().performClick()
        waitUntil { count("Ibuprofen") == 2 }
        onNodeWithText("Update Episode").performClick()

        waitUntil { stored().medications.size == 2 }
        val sinceStart = stored().medications.last().takenAt - recent
        assertTrue(sinceStart in 2.hours..2.hours + 1.minutes, "$sinceStart after the start")
    }

    private fun ComposeUiTest.show(startedAt: Instant, endedAt: Instant?) {
        val taken = MedicationIntake("ibuprofen-400", "Ibuprofen", "400mg", startedAt)
        runBlocking {
            graph.episodes.add(Episode(id, startedAt, PainIntensity(6), null, emptySet(), listOf(taken), emptyList(), LogSource.App, endedAt))
            dialogs.choice = graph.catalog.medications().filter { it.role == MedicationRole.Acute }.indexOfFirst { it.id == "ibuprofen-400" }
        }
        val viewModels = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        setContent {
            MigraTrackTheme {
                CompositionLocalProvider(LocalAppGraph provides graph, LocalViewModelStoreOwner provides viewModels) {
                    Box(Modifier.requiredSize(393.dp, 800.dp)) { EpisodeEditorScreen(EpisodeTarget.Edit(id), onBack = {}, onDone = {}) }
                }
            }
        }
        waitUntil { count("Ibuprofen") == 1 }
    }

    private fun ComposeUiTest.count(text: String) = onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size

    private fun stored(): Episode = runBlocking { requireNotNull(graph.episodes.find(id)) }

    private class ScriptedDialogs : SystemDialogs {
        var choice = 0
        var picked: Instant? = null
        var initial: Instant? = null

        override suspend fun chooseAction(title: String?, message: String?, actions: List<SheetAction>) = choice
        override suspend fun pickDate(title: String, initial: Instant, latest: Instant, mode: DatePickerMode, earliest: Instant?): Instant? {
            this.initial = initial
            return picked
        }

        override suspend fun confirm(title: String, message: String?, confirmTitle: String, destructive: Boolean) = error("not used")
        override suspend fun alert(title: String, message: String?) = error("not used")
        override suspend fun prompt(title: String, message: String?, placeholder: String, initialValue: String, confirmTitle: String?) = error("not used")
    }

    private object NoFiles : FileSharing {
        override suspend fun preview(file: ExportFile) = error("not used")
        override suspend fun share(files: List<ExportFile>, text: String?) = error("not used")
    }

    private companion object {
        @OptIn(ExperimentalForeignApi::class)
        fun emptyDirectory(): String {
            val path = NSTemporaryDirectory() + NSUUID().UUIDString
            NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = true, attributes = null, error = null)
            return path
        }
    }
}
