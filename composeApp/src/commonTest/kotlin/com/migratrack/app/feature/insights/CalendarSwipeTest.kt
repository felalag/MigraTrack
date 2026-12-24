package com.migratrack.app.feature.insights

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CalendarSwipeTest {
    private var selected by mutableStateOf(Tab.Insights)
    private var month by mutableStateOf(YearMonth(2026, Month.NOVEMBER))
    private val requested = mutableListOf<YearMonth>()

    @Test
    fun theGridFollowsTheFinger() = runComposeUiTest {
        show()
        val before = day15().left()

        day15().performTouchInput {
            down(center)
            repeat(5) { moveBy(Offset(40f, 0f)) }
        }
        waitForIdle()

        // The previous month now shows on the left, so the shown month is the rightmost one.
        val moved = onAllNodesWithText("15").fetchSemanticsNodes().maxOf { it.positionInRoot.x } - before
        assertTrue(moved > 120f, "The finger moved 200 px and the grid $moved px")
    }

    @Test
    fun aSwipeShowsThePreviousMonth() = runComposeUiTest {
        show()

        swipe(80f)

        assertEquals(listOf(YearMonth(2026, Month.OCTOBER)), requested)
        assertEquals(Tab.Insights, selected)
    }

    @Test
    fun inRightToLeftLanguagesASwipeToTheLeftShowsThePreviousMonth() = runComposeUiTest {
        show(LayoutDirection.Rtl)

        swipe(-80f)

        assertEquals(listOf(YearMonth(2026, Month.OCTOBER)), requested)
    }

    @Test
    fun aSwipePastTheLastMonthStaysOnTheCalendar() = runComposeUiTest {
        show()
        val before = day15().left()

        swipe(-80f)

        assertEquals(emptyList(), requested)
        assertEquals(Tab.Insights, selected)
        assertEquals(before, day15().left(), 1f)
    }

    @Test
    fun aMonthThatLoadsDuringTheNextSwipeKeepsThatSwipe() = runComposeUiTest {
        show()
        swipe(80f)

        // The view model loads a month after the swipe that asks for it, so the month can arrive during the next swipe.
        day15().performTouchInput {
            down(center)
            moveBy(Offset(80f, 0f))
        }
        month = YearMonth(2026, Month.OCTOBER)
        waitForIdle()
        day15().performTouchInput {
            repeat(4) { moveBy(Offset(80f, 0f)) }
            up()
        }
        waitForIdle()

        assertEquals(listOf(YearMonth(2026, Month.OCTOBER), YearMonth(2026, Month.SEPTEMBER)), requested)
        assertEquals(Tab.Insights, selected)
    }

    @Test
    fun allMonthsHaveTheSameHeight() = runComposeUiTest {
        // From Monday, February 2027 fills four weeks and August 2027 six.
        month = YearMonth(2027, Month.FEBRUARY)
        show(last = YearMonth(2027, Month.AUGUST))
        val short = onNodeWithTag(CARD).fetchSemanticsNode().size.height

        month = YearMonth(2027, Month.AUGUST)
        waitForIdle()

        assertEquals(short, onNodeWithTag(CARD).fetchSemanticsNode().size.height)
    }

    private fun ComposeUiTest.show(direction: LayoutDirection = LayoutDirection.Ltr, last: YearMonth = month) {
        setContent {
            MigraTrackTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.requiredSize(402.dp, 874.dp)) {
                        TabPager(selected, onSelect = { selected = it }) { tab ->
                            if (tab == Tab.Insights) {
                                Box(Modifier.testTag(CARD)) {
                                    CalendarCard(
                                        month = month,
                                        lastMonth = last,
                                        calendarOf = ::calendarOf,
                                        selected = null,
                                        day = null,
                                        timeZone = TimeZone.UTC,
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
            }
        }
        waitForIdle()
    }

    private fun ComposeUiTest.swipe(step: Float) {
        day15().performTouchInput {
            down(center)
            repeat(5) { moveBy(Offset(step, 0f)) }
            up()
        }
        waitForIdle()
    }

    private fun ComposeUiTest.day15(): SemanticsNodeInteraction = onAllNodesWithText("15").onFirst()

    private fun SemanticsNodeInteraction.left(): Float = fetchSemanticsNode().positionInRoot.x

    private companion object {
        const val CARD = "card"

        fun calendarOf(month: YearMonth): MonthCalendar = CalendarBuilder.month(
            episodes = emptyList(),
            month = month,
            today = LocalDate(2027, 12, 1),
            timeZone = TimeZone.UTC,
            trackedSince = LocalDate(2026, 1, 1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
    }
}
