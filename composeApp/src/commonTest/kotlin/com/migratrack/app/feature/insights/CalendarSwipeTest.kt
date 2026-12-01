package com.migratrack.app.feature.insights

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.migratrack.app.navigation.TabPager
import com.migratrack.app.ui.components.Tab
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.domain.analytics.CalendarBuilder
import com.migratrack.domain.analytics.MonthCalendar
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CalendarSwipeTest {
    private var selected by mutableStateOf(Tab.Insights)
    private var calendar by mutableStateOf(month(Month.NOVEMBER))
    private val requested = mutableListOf<YearMonth>()

    @Test
    fun aMonthThatLoadsDuringTheNextSwipeKeepsThatSwipeOnTheCalendar() = runComposeUiTest {
        setContent {
            MigraTrackTheme {
                Box(Modifier.requiredSize(402.dp, 874.dp)) {
                    TabPager(selected, onSelect = { selected = it }) { tab ->
                        if (tab == Tab.Insights) {
                            CalendarCard(
                                calendar = calendar,
                                selected = null,
                                day = null,
                                timeZone = TimeZone.UTC,
                                canShowNextMonth = false,
                                onShowMonth = { requested += it },
                                onPickMonth = {},
                                onSelect = {},
                                onEdit = {},
                                onDelete = {},
                                onLog = {},
                            )
                        }
                    }
                }
            }
        }

        // The view model loads a month after the swipe that asks for it, so the month can arrive during the next swipe.
        val grid = onNodeWithText("15")
        grid.performTouchInput {
            down(center)
            moveBy(Offset(40f, 0f))
            moveBy(Offset(40f, 0f))
        }
        calendar = month(Month.OCTOBER)
        waitForIdle()
        grid.performTouchInput {
            moveBy(Offset(80f, 0f))
            moveBy(Offset(80f, 0f))
            up()
        }
        waitForIdle()

        assertEquals(Tab.Insights, selected)
        assertEquals(listOf(YearMonth(2026, Month.SEPTEMBER)), requested)
    }

    private fun month(month: Month): MonthCalendar = CalendarBuilder.month(
        episodes = emptyList(),
        month = YearMonth(2026, month),
        today = LocalDate(2026, 12, 1),
        timeZone = TimeZone.UTC,
        trackedSince = LocalDate(2026, 1, 1),
        firstDayOfWeek = DayOfWeek.MONDAY,
    )
}
