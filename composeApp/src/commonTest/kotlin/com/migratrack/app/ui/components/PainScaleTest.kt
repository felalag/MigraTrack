package com.migratrack.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.app.ui.theme.MtColors
import com.migratrack.domain.model.PainIntensity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PainScaleTest {
    @Test
    fun leftToRightPutsLevelOneAtTheLeftEdge() {
        assertEquals(1, levelAt(5f, 1000, rtl = false))
        assertEquals(4, levelAt(350f, 1000, rtl = false))
        assertEquals(10, levelAt(995f, 1000, rtl = false))
    }

    @Test
    fun rightToLeftPutsLevelOneAtTheRightEdge() {
        assertEquals(10, levelAt(5f, 1000, rtl = true))
        assertEquals(7, levelAt(350f, 1000, rtl = true))
        assertEquals(1, levelAt(995f, 1000, rtl = true))
    }

    @Test
    fun everySegmentShowsItsNumber() = runComposeUiTest {
        setContent { MigraTrackTheme { PainScale(PainIntensity(4), onValueChange = {}) } }

        PainIntensity.RANGE.forEach { onNodeWithText("$it", useUnmergedTree = true).assertExists() }
    }

    @Test
    fun anEmptySegmentStandsOutFromTheCard() {
        assertTrue(contrast(EmptySegmentEdge, MtColors.Card) >= 3f)
    }

    @Test
    fun aChosenChipHasReadableText() {
        assertTrue(contrast(MtColors.TextPrimary, ChosenChip) >= 4.5f)
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
