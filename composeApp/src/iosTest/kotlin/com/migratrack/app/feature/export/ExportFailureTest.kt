package com.migratrack.app.feature.export

import com.migratrack.app.di.AppGraph
import com.migratrack.app.platform.AppInfo
import com.migratrack.app.platform.DatePickerMode
import com.migratrack.app.platform.FileSharing
import com.migratrack.app.platform.PlatformServices
import com.migratrack.app.platform.SheetAction
import com.migratrack.app.platform.SystemDialogs
import com.migratrack.data.AppleDatabase
import com.migratrack.data.LocalStore
import com.migratrack.domain.platform.NoMenstruationDataSource
import com.migratrack.domain.platform.NoSleepDataSource
import com.migratrack.export.ExportFile
import com.migratrack.export.pdf.PdfRenderer
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalForeignApi::class)
class ExportFailureTest {
    private val directory = NSTemporaryDirectory() + NSUUID().UUIDString
    private val dialogs = AlertRecorder()

    @BeforeTest
    fun setUp() {
        NSFileManager.defaultManager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun aFailedExportShowsNoTechnicalText() = runTest {
        val graph = AppGraph(
            PlatformServices(
                store = LocalStore(AppleDatabase.driver(directory), Dispatchers.Unconfined),
                dialogs = dialogs,
                files = BrokenFiles,
                sleep = NoSleepDataSource,
                menstruation = NoMenstruationDataSource,
                pdfRenderer = PdfRenderer { _, _, _ -> ByteArray(1) },
                appInfo = AppInfo(version = "1.0", build = "1", isDebug = true),
            ),
        )

        ExportViewModel(graph).exportPdf()

        assertEquals("Export Failed" to "The report could not be created.", dialogs.alert.await())
    }

    private class AlertRecorder : SystemDialogs {
        val alert = CompletableDeferred<Pair<String, String?>>()

        override suspend fun alert(title: String, message: String?) {
            alert.complete(title to message)
        }

        override suspend fun confirm(title: String, message: String?, confirmTitle: String, destructive: Boolean) = error("not used")
        override suspend fun chooseAction(title: String?, message: String?, actions: List<SheetAction>) = error("not used")
        override suspend fun prompt(title: String, message: String?, placeholder: String, initialValue: String, confirmTitle: String?) = error("not used")
        override suspend fun pickDate(title: String, initial: Instant, latest: Instant, mode: DatePickerMode, earliest: Instant?) = error("not used")
    }

    private object BrokenFiles : FileSharing {
        override suspend fun preview(file: ExportFile) = error("NSCocoaErrorDomain 640")
        override suspend fun share(files: List<ExportFile>, text: String?) = error("NSCocoaErrorDomain 640")
    }
}
