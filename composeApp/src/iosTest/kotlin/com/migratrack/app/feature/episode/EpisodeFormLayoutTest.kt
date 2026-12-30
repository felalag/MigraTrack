package com.migratrack.app.feature.episode

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.migratrack.app.di.AppGraph
import com.migratrack.app.di.LocalAppGraph
import com.migratrack.app.feature.log.LogEpisodeScreen
import com.migratrack.app.platform.AppInfo
import com.migratrack.app.platform.DatePickerMode
import com.migratrack.app.platform.FileSharing
import com.migratrack.app.platform.PlatformServices
import com.migratrack.app.platform.SheetAction
import com.migratrack.app.platform.SystemDialogs
import com.migratrack.app.ui.components.HostWindow
import com.migratrack.app.ui.components.LocalBottomBarInset
import com.migratrack.app.ui.components.LocalHostWindow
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
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/** The frame is shorter than the form, as every iPhone display is. */
@OptIn(ExperimentalTestApi::class)
class EpisodeFormLayoutTest {
    private val graph = AppGraph(
        PlatformServices(
            store = LocalStore(AppleDatabase.driver(emptyDirectory()), Dispatchers.Unconfined),
            dialogs = NoDialogs,
            files = NoFiles,
            sleep = NoSleepDataSource,
            menstruation = NoMenstruationDataSource,
            pdfRenderer = PdfRenderer { _, _, _ -> ByteArray(0) },
            appInfo = AppInfo(version = "1.0", build = "1", isDebug = true),
        ),
    )

    @Test
    fun saveIsAboveTheTabBarBeforeAnyScroll() = runComposeUiTest {
        show { LogEpisodeScreen(onOpenSettings = {}, onSaved = {}, onEnded = {}) }

        val save = bounds("Save Episode")
        assertTrue(save.top >= 0.dp && save.bottom <= FrameHeight - TabBarInset, "Save Episode is at $save")
    }

    @Test
    fun theLastCardScrollsClearOfSave() = runComposeUiTest {
        show { LogEpisodeScreen(onOpenSettings = {}, onSaved = {}, onEnded = {}) }
        onNodeWithText(LastCard).performScrollTo()
        waitForIdle()

        assertTrue(bounds(LastCard).bottom <= bounds("Save Episode").top, "$LastCard is at ${bounds(LastCard)}, Save Episode at ${bounds("Save Episode")}")
    }

    @Test
    fun updateStaysInViewAndDeleteEndsTheForm() = runComposeUiTest {
        val id = EpisodeId("stored")
        runTest {
            graph.episodes.add(Episode(id, Instant.fromEpochMilliseconds(1_796_555_820_000), PainIntensity(6), null, emptySet(), emptyList(), emptyList(), LogSource.App))
        }
        show { EpisodeEditorScreen(EpisodeTarget.Edit(id), onBack = {}, onDone = {}) }

        val update = bounds("Update Episode")
        assertTrue(update.top >= 0.dp && update.bottom <= FrameHeight - TabBarInset, "Update Episode is at $update")

        onNodeWithText("Delete Episode").performScrollTo()
        waitForIdle()
        assertTrue(bounds("Delete Episode").bottom <= bounds("Update Episode").top, "Delete Episode is at ${bounds("Delete Episode")}")
    }

    @Test
    fun inAWidePageSaveStandsUnderTheDetails() = runComposeUiTest {
        // The inner display of iPhone Duo in landscape.
        show(width = 951.dp, window = HostWindow(regularWidth = true)) { LogEpisodeScreen(onOpenSettings = {}, onSaved = {}, onEnded = {}) }

        val save = bounds("Save Episode")
        val details = bounds(LastCard)
        assertTrue(save.bottom <= FrameHeight - TabBarInset, "Save Episode is at $save")
        assertEquals(details.left to details.right, save.left to save.right)
    }

    @Test
    fun clearShowsOnlyWhenThereIsSomethingToClear() = runComposeUiTest {
        show { LogEpisodeScreen(onOpenSettings = {}, onSaved = {}, onEnded = {}) }
        val before = onAllNodesWithText("Clear").fetchSemanticsNodes().size

        onNodeWithText("Nausea").performScrollTo().performClick()
        waitForIdle()

        assertEquals(0, before)
        assertEquals(1, onAllNodesWithText("Clear").fetchSemanticsNodes().size)
    }

    @Test
    fun largeTextGrowsPastTheStandardSizesAndPutsTheRegionsInOneColumn() = runComposeUiTest {
        show(fontScale = 3f) { LogEpisodeScreen(onOpenSettings = {}, onSaved = {}, onEnded = {}) }

        val left = bounds("Left Temple")
        val right = bounds("Right Temple")
        assertEquals(left.left, right.left)
        assertTrue(right.top >= left.bottom, "Left Temple is at $left, Right Temple at $right")
    }

    private fun ComposeUiTest.show(
        width: Dp = 393.dp,
        window: HostWindow = HostWindow(),
        fontScale: Float = 1f,
        screen: @Composable () -> Unit,
    ) {
        val viewModels = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                MigraTrackTheme {
                    CompositionLocalProvider(
                        LocalAppGraph provides graph,
                        LocalViewModelStoreOwner provides viewModels,
                        LocalBottomBarInset provides TabBarInset,
                        LocalHostWindow provides window,
                    ) {
                        Box(Modifier.requiredSize(width, FrameHeight).testTag(FRAME)) { screen() }
                    }
                }
            }
        }
        waitUntil { onAllNodesWithText(LastCard).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Where the node with [text] is in the frame. `getBoundsInRoot` gives an empty rectangle for a node that the scroll clips. */
    private fun ComposeUiTest.bounds(text: String): DpRect {
        val frame = onNodeWithTag(FRAME).fetchSemanticsNode().positionInRoot
        val node = onNodeWithText(text).fetchSemanticsNode()
        val origin = node.positionInRoot - frame
        return with(density) {
            DpRect(origin.x.toDp(), origin.y.toDp(), (origin.x + node.size.width).toDp(), (origin.y + node.size.height).toDp())
        }
    }

    private object NoDialogs : SystemDialogs {
        override suspend fun confirm(title: String, message: String?, confirmTitle: String, destructive: Boolean) = error("not used")
        override suspend fun alert(title: String, message: String?) = error("not used")
        override suspend fun prompt(title: String, message: String?, placeholder: String, initialValue: String, confirmTitle: String?) = error("not used")
        override suspend fun chooseAction(title: String?, message: String?, actions: List<SheetAction>) = error("not used")
        override suspend fun pickDate(title: String, initial: Instant, latest: Instant, mode: DatePickerMode, earliest: Instant?) = error("not used")
    }

    private object NoFiles : FileSharing {
        override suspend fun preview(file: ExportFile) = error("not used")
        override suspend fun share(files: List<ExportFile>, text: String?) = error("not used")
    }

    private companion object {
        const val FRAME = "frame"
        const val LastCard = "Episode End"
        val FrameHeight = 600.dp
        val TabBarInset = 94.dp

        @OptIn(ExperimentalForeignApi::class)
        fun emptyDirectory(): String {
            val path = NSTemporaryDirectory() + NSUUID().UUIDString
            NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = true, attributes = null, error = null)
            return path
        }
    }
}
