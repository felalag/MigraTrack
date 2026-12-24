package com.migratrack.app.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.width
import com.migratrack.app.feature.insights.CalendarCard
import com.migratrack.app.feature.insights.MonthPill
import com.migratrack.app.feature.settings.ProfileCard
import com.migratrack.app.feature.settings.SettingsUiState
import com.migratrack.app.ui.icons.Symbols
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.app.ui.theme.MtSpacing
import com.migratrack.domain.analytics.CalendarBuilder
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The Human Interface Guidelines ask for a touch area of at least 44 × 44 pt. */
@OptIn(ExperimentalTestApi::class, ExperimentalLayoutApi::class)
class TouchTargetTest {
    @Test
    fun theBackButtonOfTheHeader() = runComposeUiTest {
        show(width = 402.dp) { BrandHeader("Settings", onBack = {}) }

        assertTouchTargets(count = 1)
    }

    @Test
    fun theDaysAndTheMonthButtonOfTheCalendar() = runComposeUiTest {
        show { NovemberCalendar(onSelect = {}) }

        // The month button, and the 14 days up to today.
        assertTouchTargets(count = 15)
    }

    @Test
    fun aTapInTheGapAboveADaySelectsThatDay() = runComposeUiTest {
        var picked: LocalDate? = null
        show { NovemberCalendar(onSelect = { picked = it }) }

        val first = onAllNodes(isSelectable()).onFirst().getBoundsInRoot()
        val point = with(density) { Offset((first.left + 8.dp).toPx(), (first.top + 1.dp).toPx()) }
        onRoot().performTouchInput { click(point) }

        assertEquals(LocalDate(2026, 11, 1), picked)
    }

    @Test
    fun theCapsulesOfAFlowRow() = runComposeUiTest {
        // The width and the gaps of the symptom capsules in the Log form.
        show(width = 322.dp) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm), verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                listOf("Nausea", "Photophobia (Light)", "Phonophobia (Sound)", "Vertigo / Dizziness", "Aphasia").forEachIndexed { index, title ->
                    SelectableCapsule(title, Symbols.Bolt, selected = index == 1, onClick = {})
                }
            }
        }

        assertTouchTargets(count = 5)
    }

    @Test
    fun theMonthPill() = runComposeUiTest {
        show { MonthPill(YearMonth(2026, Month.NOVEMBER), expanded = false, onClick = {}) }

        assertTouchTargets(count = 1)
    }

    @Test
    fun theChoiceChips() = runComposeUiTest {
        show {
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
                ChoiceChips(listOf("1–3", "4–7", "8–14", "15+"), "4–7", { it }, {}, grouped = true)
                ChoiceChips(listOf("< 4 h", "4–24 h", "1–3 d"), "4–24 h", { it }, {})
            }
        }

        assertTouchTargets(count = 7)
    }

    @Test
    fun theSegmentsOfTheSegmentedControl() = runComposeUiTest {
        // The width that the month pill leaves to the control on iPhone 18 Pro.
        show(width = 240.dp) { SegmentedControl(listOf("W", "M", "6M", "Y"), "M", { it }, {}) }

        assertTouchTargets(count = 4)
    }

    @Test
    fun theSwitch() = runComposeUiTest {
        show { Box(Modifier.padding(MtSpacing.md)) { IosSwitch(checked = true, onCheckedChange = {}) } }

        assertTouchTargets(count = 1)
    }

    @Test
    fun aNameOfOneLetterInSettings() = runComposeUiTest {
        show { ProfileCard(SettingsUiState("I", "Nov 2026", 0, emptyList(), 0, emptyList()), onEditName = {}) }

        assertTouchTargets(count = 1)
    }

    @Test
    fun theTouchAreaGrowsAndTheLayoutStays() = runComposeUiTest {
        var taps = 0
        setContent {
            Row(Modifier.padding(20.dp)) {
                val press = remember { MutableInteractionSource() }
                Box(Modifier.touchArea(press, horizontal = 2.dp, vertical = 2.dp) { taps++ }.size(40.dp))
                Box(Modifier.size(10.dp).testTag("next"))
            }
        }

        assertEquals(60.dp, onNodeWithTag("next").getBoundsInRoot().left)
        assertEquals(DpRect(18.dp, 18.dp, 62.dp, 62.dp), onNode(hasClickAction()).getBoundsInRoot())
        onRoot().performTouchInput { click(Offset(19.dp.toPx(), 19.dp.toPx())) }
        assertEquals(1, taps)
    }

    @Composable
    private fun NovemberCalendar(onSelect: (LocalDate) -> Unit) {
        val calendar = CalendarBuilder.month(
            episodes = emptyList(),
            month = YearMonth(2026, Month.NOVEMBER),
            today = LocalDate(2026, 11, 14),
            timeZone = TimeZone.UTC,
            trackedSince = LocalDate(2026, 1, 1),
            firstDayOfWeek = DayOfWeek.SUNDAY,
        )
        CalendarCard(
            month = calendar.month,
            lastMonth = calendar.month,
            calendarOf = { calendar },
            selected = LocalDate(2026, 11, 10),
            day = null,
            timeZone = TimeZone.UTC,
            onShowMonth = {},
            onPickMonth = {},
            onSelect = onSelect,
            onEdit = {},
            onDelete = {},
            onLog = {},
        )
    }

    /** The default width is the content column of iPhone 18 Pro. */
    private fun ComposeUiTest.show(width: Dp = 362.dp, content: @Composable () -> Unit) {
        setContent {
            MigraTrackTheme {
                Box(Modifier.requiredWidth(width)) { content() }
            }
        }
    }

    private fun ComposeUiTest.assertTouchTargets(count: Int) {
        val nodes = onAllNodes(hasClickAction())
        val areas = List(nodes.fetchSemanticsNodes().size) { nodes[it].getBoundsInRoot() }
        assertEquals(count, areas.size, "The number of controls that take a tap")
        areas.forEach { area ->
            assertTrue(
                area.width >= MtSpacing.minTouch && area.height >= MtSpacing.minTouch,
                "A touch area is ${area.width} × ${area.height}; the minimum is ${MtSpacing.minTouch} in each direction.",
            )
        }
        // Half a point of tolerance, because the bounds are whole pixels.
        for (i in areas.indices) for (j in i + 1 until areas.size) {
            val across = min(areas[i].right, areas[j].right) - max(areas[i].left, areas[j].left)
            val down = min(areas[i].bottom, areas[j].bottom) - max(areas[i].top, areas[j].top)
            assertTrue(across <= 0.5.dp || down <= 0.5.dp, "The touch areas ${areas[i]} and ${areas[j]} overlap.")
        }
    }
}
