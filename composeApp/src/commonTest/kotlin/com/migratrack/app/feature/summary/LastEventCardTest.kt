package com.migratrack.app.feature.summary

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.migratrack.app.ui.Dates
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.LogSource
import com.migratrack.domain.model.PainIntensity
import com.migratrack.domain.model.Symptom
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

@OptIn(ExperimentalTestApi::class)
class LastEventCardTest {
    private val day = LocalDate(2026, 12, 5)
    private val episode = Episode(
        id = EpisodeId("e"),
        startedAt = day.atTime(9, 30).toInstant(TimeZone.UTC),
        intensity = PainIntensity(5),
        region = null,
        symptoms = setOf(Symptom.NeckStiffness),
        medications = emptyList(),
        triggers = emptyList(),
        source = LogSource.App,
    )

    @Test
    fun theLabelAndTheDateStayWholeAboveTheChips() = runComposeUiTest {
        // The content column of iPhone 18 Pro. In one row with these two chips, the label has no room there.
        show(episode, fontScale = 1f, width = 362.dp)

        assertTheHeaderIsWholeAboveTheChips()
    }

    @Test
    fun theChipsWrapInTheNarrowestPaneAtTheLargestTextScale() = runComposeUiTest {
        show(episode, fontScale = 1.35f, width = 240.dp)

        assertTheHeaderIsWholeAboveTheChips()
        val symptom = onNodeWithText("Neck Stiffness", useUnmergedTree = true).getBoundsInRoot()
        val intensity = onNodeWithText("Intensity 5/10", useUnmergedTree = true).getBoundsInRoot()
        assertTrue(intensity.top >= symptom.bottom, "The intensity chip is not under the symptom chip: top ${intensity.top}, symptom bottom ${symptom.bottom}")
        assertFits("Intensity 5/10")
    }

    @Test
    fun theLabelStartsWhereTheDateStarts() = runComposeUiTest {
        show(episode, fontScale = 1f, width = 362.dp)

        val label = onNodeWithText("LAST EPISODE", useUnmergedTree = true).getBoundsInRoot()
        val date = onNodeWithText(Dates.monthDay(day), useUnmergedTree = true).getBoundsInRoot()
        assertEquals(date.left, label.left)
    }

    @Test
    fun theCardWithoutAnEpisodeHasNoChips() = runComposeUiTest {
        show(null, fontScale = 1f, width = 362.dp)

        assertEquals(1, lineCount("LAST EPISODE"))
        assertEquals(1, lineCount("None yet"))
        onNodeWithText("Intensity", substring = true, useUnmergedTree = true).assertDoesNotExist()
    }

    private fun ComposeUiTest.show(episode: Episode?, fontScale: Float, width: Dp) {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                MigraTrackTheme {
                    Box(Modifier.requiredWidth(width).testTag("card")) {
                        LastEventCard(episode, TimeZone.UTC, onClick = {})
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.assertTheHeaderIsWholeAboveTheChips() {
        val date = Dates.monthDay(day)
        assertEquals(1, lineCount("LAST EPISODE"), "Lines of the label")
        assertEquals(1, lineCount(date), "Lines of the date")
        assertFits("LAST EPISODE")
        assertFits(date)

        val dateBottom = onNodeWithText(date, useUnmergedTree = true).getBoundsInRoot().bottom
        for (chip in listOf("Neck Stiffness", "Intensity 5/10")) {
            val top = onNodeWithText(chip, useUnmergedTree = true).getBoundsInRoot().top
            assertTrue(top >= dateBottom, "The chip \"$chip\" is not under the date: top $top, date bottom $dateBottom")
        }
    }

    private fun ComposeUiTest.assertFits(text: String) {
        val card = onNodeWithTag("card").getBoundsInRoot()
        val bounds = onNodeWithText(text, useUnmergedTree = true).getBoundsInRoot()
        assertTrue(bounds.left >= card.left && bounds.right <= card.right, "\"$text\" leaves the card: ${bounds.left}..${bounds.right} of ${card.left}..${card.right}")
        val layout = layout(text)
        // Compose on iOS does not report the ellipsis, so the test compares the width the text needs with the width it got.
        val needed = layout.multiParagraph.intrinsics.maxIntrinsicWidth
        assertTrue(needed <= layout.size.width + 1, "\"$text\" needs $needed px and got ${layout.size.width} px")
    }

    private fun ComposeUiTest.lineCount(text: String): Int = layout(text).lineCount

    private fun ComposeUiTest.layout(text: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        return layouts.single()
    }
}
