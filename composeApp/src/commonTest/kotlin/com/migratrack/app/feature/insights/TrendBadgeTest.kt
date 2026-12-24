package com.migratrack.app.feature.insights

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import com.migratrack.app.ui.theme.MigraTrackTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TrendBadgeTest {
    @Test
    fun zeroPercentIsNeitherFewerNorMore() = runComposeUiTest {
        setContent { MigraTrackTheme { TrendBadge(0) } }

        onAllNodesWithContentDescription("fewer", substring = true).assertCountEquals(0)
        onNodeWithContentDescription("No change from the previous period").assertIsDisplayed()
    }

    @Test
    fun aChangeKeepsItsDirection() = runComposeUiTest {
        setContent { MigraTrackTheme { TrendBadge(-33) } }

        onNodeWithContentDescription("33 percent fewer episodes than the previous period").assertIsDisplayed()
    }
}
