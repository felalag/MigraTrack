package com.migratrack.app.ui.components

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.migratrack.app.feature.onboarding.StepPage
import com.migratrack.app.feature.welcome.WelcomeScreen
import com.migratrack.app.ui.theme.MigraTrackTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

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

    @Test
    fun welcomeSpringsBackAfterATapDuringTheBounce() = runComposeUiTest {
        val overscroll = StoppedOverscroll(pulled = true, stoppedFlings = 1)
        tapOnPage(overscroll) { WelcomeScreen(onGetStarted = {}, onOpenDocument = {}) }

        assertFalse(overscroll.isInProgress)
    }

    @Test
    fun anOnboardingStepSpringsBackAfterATapDuringTheBounce() = runComposeUiTest {
        val overscroll = StoppedOverscroll(pulled = true, stoppedFlings = 1)
        tapOnPage(overscroll) { StepPage(step = 1, title = "Title", subtitle = "Subtitle", onBack = null) {} }

        assertFalse(overscroll.isInProgress)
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

    private fun ComposeUiTest.tapOnPage(overscroll: OverscrollEffect, page: @Composable () -> Unit) {
        setContent {
            MigraTrackTheme {
                CompositionLocalProvider(LocalOverscrollFactory provides SingleOverscroll(overscroll), content = page)
            }
        }
        onRoot().performTouchInput {
            down(Offset(1f, 1f))
            up()
        }
        waitForIdle()
    }

    private class SingleOverscroll(private val effect: OverscrollEffect) : OverscrollFactory {
        override fun createOverscrollEffect() = effect
        override fun equals(other: Any?) = other is SingleOverscroll && other.effect == effect
        override fun hashCode() = effect.hashCode()
    }

    /**
     * An overscroll whose spring a touch stopped, as Compose 1.12.1 on iOS leaves it. On the device the tap's own fling
     * ends with the spring stopped, so the first [stoppedFlings] flings leave the page pulled.
     */
    private class StoppedOverscroll(private var pulled: Boolean, private val stoppedFlings: Int = 0) : OverscrollEffect {
        var flings = 0
        override val isInProgress get() = pulled

        override fun applyToScroll(delta: Offset, source: NestedScrollSource, performScroll: (Offset) -> Offset) = performScroll(delta)

        override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
            flings++
            if (flings > stoppedFlings) pulled = false
        }
    }
}
