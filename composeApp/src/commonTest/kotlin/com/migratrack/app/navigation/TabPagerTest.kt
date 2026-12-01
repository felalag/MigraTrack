package com.migratrack.app.navigation

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.migratrack.app.ui.components.MtText
import com.migratrack.app.ui.components.Tab
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.app.ui.theme.MtTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TabPagerTest {
    private var selected by mutableStateOf(Tab.Summary)

    @Test
    fun aSwipeToTheLeftOpensTheNextTab() = runComposeUiTest {
        showPager(LayoutDirection.Ltr)
        onNodeWithTag(PAGER).performTouchInput { swipeLeft() }
        waitForIdle()

        assertEquals(Tab.Log, selected)
        onNodeWithText("Log page").assertIsDisplayed()
    }

    @Test
    fun inRightToLeftLanguagesASwipeToTheRightOpensTheNextTab() = runComposeUiTest {
        showPager(LayoutDirection.Rtl)
        onNodeWithTag(PAGER).performTouchInput { swipeRight() }
        waitForIdle()

        assertEquals(Tab.Log, selected)
    }

    @Test
    fun aTapOnTheBarShowsItsTab() = runComposeUiTest {
        showPager(LayoutDirection.Ltr)
        selected = Tab.Export
        waitForIdle()

        onNodeWithText("Export page").assertIsDisplayed()
        assertEquals(Tab.Export, selected)
    }

    @Test
    fun aSwipeThatTheScreenHandlesStaysOnTheTab() = runComposeUiTest {
        var swiped = false
        showPager(LayoutDirection.Ltr) {
            // As the calendar, which shows another month on a horizontal swipe.
            Box(
                Modifier.fillMaxSize().testTag(CALENDAR).pointerInput(Unit) {
                    detectHorizontalDragGestures(onDragEnd = { swiped = true }) { change, _ -> change.consume() }
                },
            )
        }
        onNodeWithTag(CALENDAR).performTouchInput { swipeLeft() }
        waitForIdle()

        assertTrue(swiped)
        assertEquals(Tab.Summary, selected)
    }

    private fun ComposeUiTest.showPager(direction: LayoutDirection, summary: @Composable () -> Unit = {}) {
        setContent {
            MigraTrackTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.requiredSize(390.dp, 600.dp).testTag(PAGER)) {
                        TabPager(selected, onSelect = { selected = it }) { tab ->
                            Box(Modifier.fillMaxSize()) {
                                MtText("${tab.name} page", MtTheme.type.body)
                                if (tab == Tab.Summary) summary()
                            }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val PAGER = "pager"
        const val CALENDAR = "calendar"
    }
}
