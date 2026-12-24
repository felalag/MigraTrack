package com.migratrack.app.feature.episode

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.migratrack.app.di.LocalAppGraph
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.common_delete_episode
import com.migratrack.app.generated.resources.common_edit_episode
import com.migratrack.app.generated.resources.common_save_episode
import com.migratrack.app.generated.resources.episode_deleted_banner
import com.migratrack.app.generated.resources.episode_log_title
import com.migratrack.app.generated.resources.episode_saved_banner
import com.migratrack.app.generated.resources.episode_update
import com.migratrack.app.generated.resources.episode_updated_banner
import com.migratrack.app.ui.components.DestructiveButton
import com.migratrack.app.ui.components.Page
import com.migratrack.app.ui.stringResource
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

/** Lets the tab bar ask the open form before it closes it. [confirm] is null while no form is open. */
class LeaveGuard {
    var confirm: (suspend () -> Boolean)? = null
}

/**
 * Edit Episode, or Log Episode for a day picked in the calendar. Pushed under the tab bar with a back button,
 * like Settings. [onDone] gets the confirmation for the banner. [leaveGuard] asks before a tab closes the form with changes.
 */
@Composable
fun EpisodeEditorScreen(
    target: EpisodeTarget,
    onBack: () -> Unit,
    onDone: (message: StringResource) -> Unit,
    leaveGuard: LeaveGuard = remember { LeaveGuard() },
) {
    val graph = LocalAppGraph.current
    val viewModel = viewModel(key = target.toString()) { EpisodeFormViewModel(graph, target) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val editing = target is EpisodeTarget.Edit

    LaunchedEffect(state.missing) {
        if (state.missing) onBack()
    }

    val scope = rememberCoroutineScope()
    val leave: () -> Unit = { scope.launch { if (viewModel.confirmLeave()) onBack() } }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.hasUnsavedChanges,
        onBackCompleted = leave,
    )
    DisposableEffect(viewModel) {
        leaveGuard.confirm = viewModel::confirmLeave
        onDispose { leaveGuard.confirm = null }
    }

    val draft = state.draft
    val saveButton: (@Composable ColumnScope.() -> Unit)? = draft?.let {
        {
            SaveEpisodeButton(
                text = stringResource(if (editing) Res.string.episode_update else Res.string.common_save_episode),
                enabled = !state.saving,
                onSave = { viewModel.save { onDone(if (editing) Res.string.episode_updated_banner else Res.string.episode_saved_banner) } },
            )
        }
    }

    Page(
        title = stringResource(if (editing) Res.string.common_edit_episode else Res.string.episode_log_title),
        onBack = leave,
        panes = true,
        largeText = true,
        bottomBar = saveButton,
    ) {
        if (draft == null) return@Page
        EpisodeFormFields(draft, state.baselineTriggers, viewModel, graph.today(), graph.clock.now(), graph.timeZone()) {
            if (editing) {
                DestructiveButton(stringResource(Res.string.common_delete_episode), enabled = !state.saving, onClick = {
                    viewModel.delete { onDone(Res.string.episode_deleted_banner) }
                })
            }
        }
    }
}
