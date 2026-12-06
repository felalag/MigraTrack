package com.migratrack.app.ui.components

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** The vertical scroll of a full-screen page. Use it instead of [verticalScroll], so the page gets [settleOverscroll]. */
@Composable
internal fun Modifier.pageScroll(state: ScrollState): Modifier {
    val overscroll = rememberOverscrollEffect()
    return settleOverscroll(overscroll, state).verticalScroll(state, overscrollEffect = overscroll)
}

/**
 * Springs [overscroll] back when a touch ends and nothing else does. In Compose 1.12.1 on iOS, a tap during the bounce
 * stops the spring, and the page stays pulled past its edge until the next touch.
 */
internal fun Modifier.settleOverscroll(overscroll: OverscrollEffect?, state: ScrollState): Modifier =
    if (overscroll == null) this else pointerInput(overscroll, state) {
        coroutineScope {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                do {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                } while (event.changes.any { it.pressed })
                launch {
                    // A drag that ends starts its own fling in the next frames; only a stopped spring is left to us.
                    repeat(2) { withFrameNanos {} }
                    if (!state.isScrollInProgress && overscroll.isInProgress) {
                        state.scroll { overscroll.applyToFling(Velocity.Zero) { Velocity.Zero } }
                    }
                }
            }
        }
    }
