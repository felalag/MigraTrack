package com.migratrack.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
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
import com.migratrack.domain.model.PainIntensity
import com.migratrack.domain.platform.NoMenstruationDataSource
import com.migratrack.domain.platform.NoSleepDataSource
import com.migratrack.export.ExportFile
import com.migratrack.export.pdf.PdfRenderer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/** A slip on End Episode can be taken back, and no way out of the form drops the edits without a question. */
@OptIn(ExperimentalTestApi::class)
class EpisodeSafetyTest {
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

    @Test
    fun undoAfterEndEpisodeLetsTheEpisodeGoOn() = runComposeUiTest {
        show(endedAfterHours = null)

        click("End Episode")
        waitUntil { hasNode("Undo") }
        assertNotNull(stored()?.endedAt)
        click("Undo")

        waitUntil { hasNode("End Episode") }
        assertNull(stored()?.endedAt)
    }

    @Test
    fun backAsksBeforeItDropsAnEdit() = runComposeUiTest {
        openEditorWithAnEdit()

        dialogs.discard = false
        onNodeWithContentDescription("Back").performClick()
        waitForIdle()
        assertEquals(1, dialogs.confirms)
        onNodeWithText("Update Episode").assertExists()

        dialogs.discard = true
        onNodeWithContentDescription("Back").performClick()
        waitUntil { !hasNode("Update Episode") }
        assertEquals(emptySet(), stored()?.symptoms)
    }

    @Test
    fun aTabAsksBeforeItDropsAnEdit() = runComposeUiTest {
        openEditorWithAnEdit()

        dialogs.discard = false
        onNodeWithText("Export").performClick()
        waitForIdle()

        assertEquals(1, dialogs.confirms)
        onNodeWithText("Update Episode").assertExists()
    }

    @Test
    fun backWithoutAnEditDoesNotAsk() = runComposeUiTest {
        openEditor()

        onNodeWithContentDescription("Back").performClick()

        waitUntil { !hasNode("Update Episode") }
        assertEquals(0, dialogs.confirms)
    }

    @Test
    fun aSavedEditDoesNotAsk() = runComposeUiTest {
        openEditorWithAnEdit()

        onNodeWithText("Update Episode").performClick()

        waitUntil { !hasNode("Update Episode") }
        assertEquals(0, dialogs.confirms)
        assertEquals(1, stored()?.symptoms?.size)
    }

    private fun ComposeUiTest.openEditorWithAnEdit() {
        openEditor()
        onNodeWithText("Nausea").performScrollTo().performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.openEditor() {
        show(endedAfterHours = 1)
        onNodeWithText("6/10", substring = true).performScrollTo().performClick()
        waitUntil { hasNode("Update Episode") }
        waitForIdle()
        onAllNodesWithText("Update Episode").assertCountEquals(1)
    }

    private fun ComposeUiTest.show(endedAfterHours: Int?) {
        val startedAt = Clock.System.now() - 2.hours
        runBlocking {
            graph.episodes.add(
                Episode(id, startedAt, PainIntensity(6), null, emptySet(), emptyList(), emptyList(), LogSource.App, endedAt = endedAfterHours?.let { startedAt + it.hours }),
            )
        }
        val viewModels = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        setContent {
            MigraTrackTheme {
                CompositionLocalProvider(LocalAppGraph provides graph, LocalViewModelStoreOwner provides viewModels) {
                    Box(Modifier.requiredSize(393.dp, 800.dp)) { MainScaffold() }
                }
            }
        }
        waitUntil { hasNode("LAST 30 DAYS") || onAllNodes(hasContentDescription("Settings")).fetchSemanticsNodes().isNotEmpty() }
        waitForIdle()
    }

    private fun ComposeUiTest.click(text: String) {
        onNodeWithText(text).performClick()
    }

    private fun ComposeUiTest.hasNode(text: String): Boolean = onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()

    private fun stored(): Episode? = runBlocking { graph.episodes.find(id) }

    /** Chooses Edit Episode in the action sheet, and answers the question about the edits with [discard]. */
    private class ScriptedDialogs : SystemDialogs {
        var discard = true
        var confirms = 0

        override suspend fun confirm(title: String, message: String?, confirmTitle: String, destructive: Boolean): Boolean {
            confirms++
            return discard
        }

        override suspend fun chooseAction(title: String?, message: String?, actions: List<SheetAction>) = 0
        override suspend fun alert(title: String, message: String?) = error("not used")
        override suspend fun prompt(title: String, message: String?, placeholder: String, initialValue: String, confirmTitle: String?) = error("not used")
        override suspend fun pickDate(title: String, initial: Instant, latest: Instant, mode: DatePickerMode, earliest: Instant?) = error("not used")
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
