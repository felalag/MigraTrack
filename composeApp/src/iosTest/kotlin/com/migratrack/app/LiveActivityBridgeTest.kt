package com.migratrack.app

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSince1970

class LiveActivityBridgeTest {
    private val start = NSDate.dateWithTimeIntervalSince1970(1_796_555_820.0)

    @Test
    fun anActivityWithTheSameEpisodeAndStartShowsTheEpisode() {
        val episode = OngoingEpisode("a", start)

        assertTrue(episode.isShownBy("a", NSDate.dateWithTimeIntervalSince1970(1_796_555_820.0)))
    }

    @Test
    fun anActivityOfAnotherEpisodeDoesNotShowTheEpisode() {
        assertFalse(OngoingEpisode("a", start).isShownBy("b", start))
    }

    @Test
    fun anActivityWithTheStartBeforeAnEditDoesNotShowTheEpisode() {
        val edited = OngoingEpisode("a", NSDate.dateWithTimeIntervalSince1970(1_796_555_820.0 - 2 * 60 * 60))

        assertFalse(edited.isShownBy("a", start))
    }
}
