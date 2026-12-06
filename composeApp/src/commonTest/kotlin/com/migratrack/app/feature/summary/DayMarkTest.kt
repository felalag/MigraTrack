package com.migratrack.app.feature.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.migratrack.app.ui.theme.MtColors
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DayMarkTest {
    @Test
    fun aDayThatIsNotTrackedHasEnoughContrastOnBothCards() {
        listOf(MtColors.Card, MtColors.CardRaised).forEach { card ->
            val contrast = (StripDay.NotTracked.color.luminance() + 0.05f) / (card.luminance() + 0.05f)
            assertTrue(contrast >= 3f, "contrast $contrast on $card")
        }
    }

    @Test
    fun aMigraineDayIsARing() {
        val mark = mark(StripDay.Attack)
        assertEquals(Background, mark.at(0.5f, 0.5f))
        assertEquals(MtColors.Pink, mark.at(0.5f, 0.15f))
        assertEquals(MtColors.Pink, mark.at(0.85f, 0.5f))
    }

    @Test
    fun aPainFreeDayIsSolid() {
        val mark = mark(StripDay.PainFree)
        assertEquals(MtColors.Green, mark.at(0.5f, 0.5f))
        assertEquals(MtColors.Green, mark.at(0.5f, 0.15f))
    }

    @Test
    fun aDayThatIsNotTrackedIsASmallDot() {
        val mark = mark(StripDay.NotTracked)
        assertEquals(StripDay.NotTracked.color, mark.at(0.5f, 0.5f))
        assertEquals(Background, mark.at(0.5f, 0.15f))
        assertEquals(Background, mark.at(0.85f, 0.5f))
    }

    @Test
    fun theMigrainePartOfATallBarHasTheHoleInItsCenter() {
        val mark = mark(StripDay.Attack, height = 120.dp)
        assertEquals(Background, mark.at(0.5f, 0.5f))
        assertEquals(MtColors.Pink, mark.at(0.5f, 0.3f))
        assertEquals(MtColors.Pink, mark.at(0.5f, 0.05f))
        assertEquals(MtColors.Pink, mark.at(0.15f, 0.5f))
    }

    private fun mark(day: StripDay, height: Dp = 40.dp): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            setContent {
                Box(Modifier.background(Background)) {
                    Box(Modifier.size(40.dp, height).testTag("mark").dayMark(day))
                }
            }
            pixels = onNodeWithTag("mark").captureToImage().toPixelMap()
        }
        return pixels
    }

    private fun PixelMap.at(x: Float, y: Float): Color = this[(x * (width - 1)).roundToInt(), (y * (height - 1)).roundToInt()]

    private companion object {
        val Background = Color.Black
    }
}
