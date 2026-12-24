package com.migratrack.app.feature.log

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.migratrack.app.di.LocalAppGraph
import com.migratrack.app.feature.episode.EpisodeFormFields
import com.migratrack.app.feature.episode.EpisodeFormViewModel
import com.migratrack.app.feature.episode.EpisodeTarget
import com.migratrack.app.feature.episode.SaveEpisodeButton
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.common_save_episode
import com.migratrack.app.generated.resources.episode_in_progress_message
import com.migratrack.app.generated.resources.episode_log_title
import com.migratrack.app.feature.summary.OngoingEpisodeCard
import com.migratrack.app.ui.components.Page
import com.migratrack.app.ui.stringResource
import com.migratrack.domain.model.Episode
import kotlinx.coroutines.launch

@Composable
fun LogEpisodeScreen(onOpenSettings: () -> Unit, onSaved: () -> Unit, onEnded: (Episode) -> Unit) {
    val graph = LocalAppGraph.current
    val viewModel = viewModel(key = "log-tab") { EpisodeFormViewModel(graph, EpisodeTarget.LogTab) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val episodes by remember(graph) { graph.episodes.observeAll() }.collectAsStateWithLifecycle(emptyList())
    val ongoing = episodes.firstOrNull { it.isOngoing(graph.clock.now()) }
    val scope = rememberCoroutineScope()

    val draft = state.draft.takeIf { ongoing == null }
    val saveButton: (@Composable ColumnScope.() -> Unit)? = draft?.let {
        { SaveEpisodeButton(stringResource(Res.string.common_save_episode), enabled = !state.saving, onSave = { viewModel.save(onSaved) }) }
    }

    Page(title = stringResource(Res.string.episode_log_title), onSettings = onOpenSettings, panes = true, largeText = true, bottomBar = saveButton) {
        if (ongoing != null) {
            OngoingEpisodeCard(
                ongoing,
                graph.timeZone(),
                onEnd = { scope.launch { graph.endEpisode(ongoing.id)?.let(onEnded) } },
                note = stringResource(Res.string.episode_in_progress_message),
            )
        } else if (draft != null) {
            EpisodeFormFields(draft, state.baselineTriggers, viewModel, graph.today(), graph.clock.now(), graph.timeZone())
        }
    }
}
