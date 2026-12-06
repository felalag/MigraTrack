package com.migratrack.app.feature.summary

import com.migratrack.app.platform.DatePickerMode
import com.migratrack.app.platform.SheetAction
import com.migratrack.app.platform.SystemDialogs
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.LogSource
import com.migratrack.domain.model.PainIntensity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

class ManageEpisodeTest {
    private val episode = Episode(
        id = EpisodeId("e"),
        startedAt = Instant.fromEpochMilliseconds(1_796_555_820_000),
        intensity = PainIntensity(6),
        region = null,
        symptoms = emptySet(),
        medications = emptyList(),
        triggers = emptyList(),
        source = LogSource.App,
    )

    @Test
    fun deleteAsksAgainAndCancelKeepsTheEpisode() = runTest {
        val dialogs = ScriptedDialogs(1, null)

        assertNull(dialogs.manageEpisode(episode, TimeZone.UTC))
        assertEquals(2, dialogs.sheets.size)
    }

    @Test
    fun deleteAfterTheConfirmationDeletes() = runTest {
        val dialogs = ScriptedDialogs(1, 0)

        assertEquals(EpisodeChoice.Delete, dialogs.manageEpisode(episode, TimeZone.UTC))
        assertEquals(listOf(true), dialogs.sheets.last().map { it.destructive })
    }

    @Test
    fun editAsksOnce() = runTest {
        val dialogs = ScriptedDialogs(0)

        assertEquals(EpisodeChoice.Edit, dialogs.manageEpisode(episode, TimeZone.UTC))
        assertEquals(1, dialogs.sheets.size)
    }

    /** Answers each action sheet with the next of [answers]. */
    private class ScriptedDialogs(vararg answers: Int?) : SystemDialogs {
        private val answers = ArrayDeque(answers.toList())
        val sheets = mutableListOf<List<SheetAction>>()

        override suspend fun chooseAction(title: String?, message: String?, actions: List<SheetAction>): Int? {
            sheets += actions
            return answers.removeFirst()
        }

        override suspend fun confirm(title: String, message: String?, confirmTitle: String, destructive: Boolean) = error("not used")
        override suspend fun alert(title: String, message: String?) = error("not used")
        override suspend fun prompt(title: String, message: String?, placeholder: String, initialValue: String, confirmTitle: String?) = error("not used")
        override suspend fun pickDate(title: String, initial: Instant, latest: Instant, mode: DatePickerMode, earliest: Instant?) = error("not used")
    }
}
