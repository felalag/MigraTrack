package com.migratrack.app.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.width
import com.migratrack.app.ui.icons.Symbols
import com.migratrack.app.ui.theme.MigraTrackTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SelectableCapsuleTest {
    @Test
    fun aCapsuleKeepsItsWidthWhenTheUserSelectsIt() = runComposeUiTest {
        var selected by mutableStateOf(false)
        setContent {
            MigraTrackTheme {
                SelectableCapsule("Photophobia (Light)", Symbols.Bolt, selected, onClick = {}, modifier = Modifier.testTag("capsule"))
            }
        }
        val unselected = onNodeWithTag("capsule").getBoundsInRoot().width

        selected = true
        waitForIdle()

        assertEquals(unselected, onNodeWithTag("capsule").getBoundsInRoot().width)
    }
}
