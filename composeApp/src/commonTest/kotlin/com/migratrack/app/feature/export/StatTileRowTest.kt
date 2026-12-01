package com.migratrack.app.feature.export

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.migratrack.app.ui.components.MtText
import com.migratrack.app.ui.theme.MigraTrackTheme
import com.migratrack.app.ui.theme.MtTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class StatTileRowTest {
    @Test
    fun bothTilesTakeTheHeightOfTheTallerOne() = runComposeUiTest {
        setContent {
            MigraTrackTheme {
                Column(Modifier.requiredWidth(342.dp)) {
                    StatTileRow(
                        onChooseRange = {},
                        episodes = { MtText("Episodes", MtTheme.type.subhead) },
                        range = {
                            MtText("Last 30 Days", MtTheme.type.largeTitle)
                            MtText("in the range", MtTheme.type.largeTitle)
                            MtText("31 Oct – 29 Nov", MtTheme.type.subhead)
                        },
                    )
                }
            }
        }

        val episodes = onNodeWithText("Episodes").getBoundsInRoot()
        val range = onNodeWithText("31 Oct – 29 Nov").getBoundsInRoot()
        assertTrue(range.height > 96.dp, "The range tile must be taller than the minimum, or the test proves nothing.")
        assertEquals(range.height, episodes.height)
    }
}
