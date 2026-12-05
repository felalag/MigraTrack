package com.migratrack.domain

import com.migratrack.domain.usecase.EndEpisode
import com.migratrack.domain.usecase.EpisodeDraft
import com.migratrack.domain.usecase.UpdateEpisode
import com.migratrack.domain.model.PainIntensity
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
    fun anEditThatMovesTheStartPastTheEndMovesTheEndToo() = runTest {
        val startedAt = start.toInstant(UTC)
        val ended = episode.copy(endedAt = startedAt + 1.hours)
        val episodes = InMemoryEpisodes().apply { add(ended) }
        val later = startedAt + 2.hours

        val updated = UpdateEpisode(episodes, FixedClock(startedAt + 5.hours))(ended, EpisodeDraft(PainIntensity(5), startedAt = later))

        assertEquals(later, updated.endedAt)
    }
}
