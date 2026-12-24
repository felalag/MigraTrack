package com.migratrack.domain

import com.migratrack.domain.usecase.EndEpisode
import com.migratrack.domain.usecase.LoadSampleData
import com.migratrack.domain.usecase.EpisodeInProgress
import com.migratrack.domain.usecase.LogEpisode
import com.migratrack.domain.usecase.ReopenEpisode
import com.migratrack.domain.usecase.toDraft
import com.migratrack.domain.usecase.EpisodeDraft
import com.migratrack.domain.usecase.UpdateEpisode
import com.migratrack.domain.model.PainIntensity
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class EpisodeEndTest {
    private val start = LocalDateTime(2026, 12, 5, 9, 0)
    private val episode = episodeAt(start)

    @Test
    fun anEpisodeWithoutAnEndIsOngoingFor24Hours() {
        val startedAt = start.toInstant(UTC)
        assertTrue(episode.isOngoing(startedAt + 23.hours))
        assertFalse(episode.isOngoing(startedAt + 24.hours))
        assertFalse(episode.copy(endedAt = startedAt + 1.hours).isOngoing(startedAt + 2.hours))
    }

    @Test
    fun aDraftWithoutAnEndIsOngoingOnlyFor24HoursAfterItsStart() {
        val startedAt = start.toInstant(UTC)
        val draft = EpisodeDraft(PainIntensity(5), startedAt = startedAt)

        assertTrue(EpisodeDraft(PainIntensity(5)).isOngoing(startedAt))
        assertTrue(draft.isOngoing(startedAt + 23.hours))
        assertFalse(draft.isOngoing(startedAt + 24.hours))
        assertFalse(draft.copy(endedAt = startedAt + 1.hours).isOngoing(startedAt + 2.hours))
    }

    @Test
    fun endEpisodeSetsTheEndOnceAndNeverBeforeTheStart() = runTest {
        val episodes = InMemoryEpisodes().apply { add(episode) }
        val clock = FixedClock(start.toInstant(UTC) + 90.minutes)

        val ended = EndEpisode(episodes, clock)(episode.id)
        clock.instant += 1.hours
        EndEpisode(episodes, clock)(episode.id)

        assertEquals(start.toInstant(UTC) + 90.minutes, ended?.endedAt)
        assertEquals(ended?.endedAt, episodes.find(episode.id)?.endedAt)

        episodes.add(episode)
        assertEquals(start.toInstant(UTC), EndEpisode(episodes, FixedClock(start.toInstant(UTC) - 5.minutes))(episode.id)?.endedAt)
    }

    @Test
    fun endEpisodeLeavesAnEpisodeOlderThan24HoursWithoutAnEnd() = runTest {
        val episodes = InMemoryEpisodes().apply { add(episode) }

        val ended = EndEpisode(episodes, FixedClock(start.toInstant(UTC) + 30.hours))(episode.id)

        assertNull(ended?.endedAt)
        assertNull(episodes.find(episode.id)?.endedAt)
    }

    @Test
    fun reopenTakesBackTheEnd() = runTest {
        val episodes = InMemoryEpisodes().apply { add(episode) }
        val clock = FixedClock(start.toInstant(UTC) + 1.hours)
        val ended = assertNotNull(EndEpisode(episodes, clock)(episode.id))

        ReopenEpisode(episodes, clock)(ended)

        assertEquals(episode, episodes.find(episode.id))
    }

    @Test
    fun reopenKeepsAnEndThatChangedSince() = runTest {
        val episodes = InMemoryEpisodes().apply { add(episode) }
        val clock = FixedClock(start.toInstant(UTC) + 1.hours)
        val ended = assertNotNull(EndEpisode(episodes, clock)(episode.id))
        val edited = ended.copy(endedAt = start.toInstant(UTC) + 30.minutes)
        episodes.add(edited)

        ReopenEpisode(episodes, clock)(ended)

        assertEquals(edited, episodes.find(episode.id))
    }

    @Test
    fun reopenDoesNotMakeTwoEpisodesGoOn() = runTest {
        val episodes = InMemoryEpisodes().apply { add(episode) }
        val clock = FixedClock(start.toInstant(UTC) + 1.hours)
        val ended = assertNotNull(EndEpisode(episodes, clock)(episode.id))
        LogEpisode(episodes, clock)(EpisodeDraft(PainIntensity(6)))

        ReopenEpisode(episodes, clock)(ended)

        assertEquals(ended, episodes.find(episode.id))
    }

    @Test
    fun anEditSetsTheEndBetweenTheStartAndNow() = runTest {
        val startedAt = start.toInstant(UTC)
        val episodes = InMemoryEpisodes().apply { add(episode) }
        val update = UpdateEpisode(episodes, FixedClock(startedAt + 5.hours))
        val draft = episode.toDraft(emptyList(), emptyList())

        assertEquals(startedAt + 2.hours, update(episode, draft.copy(endedAt = startedAt + 2.hours)).endedAt)
        assertEquals(startedAt + 5.hours, update(episode, draft.copy(endedAt = startedAt + 9.hours)).endedAt)
        assertEquals(startedAt, update(episode, draft.copy(endedAt = startedAt - 1.hours)).endedAt)
    }

    @Test
    fun aNewEpisodeCannotStartWhileAnotherGoesOn() = runTest {
        val startedAt = start.toInstant(UTC)
        val episodes = InMemoryEpisodes().apply { add(episode) }
        val clock = FixedClock(startedAt + 2.hours)

        val blocked = assertFailsWith<EpisodeInProgress> { LogEpisode(episodes, clock)(EpisodeDraft(PainIntensity(6))) }
        assertEquals(episode.id, blocked.episode.id)

        EndEpisode(episodes, clock)(episode.id)
        LogEpisode(episodes, clock)(EpisodeDraft(PainIntensity(6)))
        assertEquals(2, episodes.state.value.size)
    }

    @Test
    fun anEpisodeWithoutAnEndOlderThan24HoursDoesNotBlockANewOne() = runTest {
        val episodes = InMemoryEpisodes().apply { add(episode) }
        LogEpisode(episodes, FixedClock(start.toInstant(UTC) + 25.hours))(EpisodeDraft(PainIntensity(6)))
        assertEquals(2, episodes.state.value.size)
    }

    @Test
    fun aNewEpisodeKeepsTheEndFromTheForm() = runTest {
        val startedAt = start.toInstant(UTC)
        val logged = LogEpisode(InMemoryEpisodes(), FixedClock(startedAt + 5.hours))(
            EpisodeDraft(PainIntensity(6), startedAt = startedAt, endedAt = startedAt + 3.hours),
        )
        assertEquals(startedAt + 3.hours, logged.endedAt)
    }

    @Test
    fun anEditThatMovesTheStartPastTheEndMovesTheEndToo() = runTest {
        val startedAt = start.toInstant(UTC)
        val ended = episode.copy(endedAt = startedAt + 1.hours)
        val episodes = InMemoryEpisodes().apply { add(ended) }
        val later = startedAt + 2.hours

        val updated = UpdateEpisode(episodes, FixedClock(startedAt + 5.hours))(ended, ended.toDraft(emptyList(), emptyList()).copy(startedAt = later))

        assertEquals(later, updated.endedAt)
    }

    @Test
    fun sampleEpisodesHaveAnEndAfterTheirStart() = runTest {
        val episodes = InMemoryEpisodes()
        val now = start.toInstant(UTC)

        LoadSampleData(episodes, InMemoryProfiles(), FixedClock(now)) { UTC }()

        assertTrue(episodes.state.value.isNotEmpty())
        episodes.state.value.forEach {
            val endedAt = assertNotNull(it.endedAt, "${it.id} has no end")
            assertTrue(endedAt > it.startedAt && endedAt < now, "${it.id} ends at $endedAt")
        }
    }
}
