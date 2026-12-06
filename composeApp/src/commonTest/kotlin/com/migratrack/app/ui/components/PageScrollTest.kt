package com.migratrack.app.ui.components

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PageScrollTest {
    @Test
    fun aTouchThatEndsWithThePagePulledPastItsEdgeSpringsThePageBack() = runComposeUiTest {
        val overscroll = StoppedOverscroll(pulled = true)
        tapOn(overscroll)

        assertEquals(1, overscroll.flings)
    }

    @Test
    fun aTouchThatEndsAtRestLeavesTheOverscrollAlone() = runComposeUiTest {
        val overscroll = StoppedOverscroll(pulled = false)
        tapOn(overscroll)

        assertEquals(0, overscroll.flings)
    }

    private fun ComposeUiTest.tapOn(overscroll: OverscrollEffect) {
        setContent {
            Box(Modifier.requiredSize(200.dp).testTag("page").settleOverscroll(overscroll, ScrollState(0)))
        }
        onNodeWithTag("page").performTouchInput {
            down(center)
            up()
        }
        waitForIdle()
    }

    /** An overscroll whose spring a touch stopped, as Compose 1.12.1 on iOS leaves it. */
    private class StoppedOverscroll(private var pulled: Boolean) : OverscrollEffect {
        var flings = 0
        override val isInProgress get() = pulled

        override fun applyToScroll(delta: Offset, source: NestedScrollSource, performScroll: (Offset) -> Offset) = performScroll(delta)

        override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
            flings++
            pulled = false
        }
    }
}
