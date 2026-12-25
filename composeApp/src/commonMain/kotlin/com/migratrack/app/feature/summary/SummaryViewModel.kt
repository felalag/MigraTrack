package com.migratrack.app.feature.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migratrack.app.di.AppGraph
import com.migratrack.app.feature.episode.confirmDelete
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.common_date_at_time
import com.migratrack.app.generated.resources.common_delete_episode
import com.migratrack.app.generated.resources.common_edit_episode
import com.migratrack.app.generated.resources.common_intensity_of_ten
import com.migratrack.app.platform.SheetAction
import com.migratrack.app.platform.SystemDialogs
import com.migratrack.app.ui.Dates
import com.migratrack.app.ui.Numbers
import com.migratrack.app.ui.getString
import com.migratrack.domain.analytics.SummaryCalculator
import com.migratrack.domain.analytics.SummarySnapshot
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import com.migratrack.domain.model.SleepSummary
import com.migratrack.domain.model.trackedSince
import com.migratrack.domain.platform.SleepAccess
import com.migratrack.domain.platform.SleepDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

sealed interface SleepCard {
    data object Loading : SleepCard
    /** No health store on this device: the card is hidden. */
    data object Hidden : SleepCard
    data object NeedsAccess : SleepCard

    /** [showsHint] is true when the app can read no sleep at all: the access is off, or Health has no sleep. */
    data class Loaded(val sleep: SleepSummary?, val showsHint: Boolean) : SleepCard
}

internal suspend fun SleepDataSource.card(): SleepCard = when (access()) {
    SleepAccess.Unavailable -> SleepCard.Hidden
    SleepAccess.NotRequested -> SleepCard.NeedsAccess
    SleepAccess.Requested -> lastNight().let { SleepCard.Loaded(it, showsHint = it == null && !hasAnySleep()) }
}

/** [ongoing] is the newest episode that has not ended yet, if it started within the last 24 hours. */
data class SummaryUiState(val snapshot: SummarySnapshot, val sleep: SleepCard, val ongoing: Episode? = null)

class SummaryViewModel(private val graph: AppGraph) : ViewModel() {
    private val sleepCard = MutableStateFlow<SleepCard>(SleepCard.Loading)

    val state: StateFlow<SummaryUiState?> = combine(graph.episodes.observeAll(), graph.profiles.observeUser(), sleepCard) { episodes, user, sleep ->
        val today = graph.today()
        val now = graph.clock.now()
        SummaryUiState(
            SummaryCalculator.calculate(episodes, today, graph.timeZone(), user.trackedSince(today)),
            sleep,
            ongoing = episodes.firstOrNull { it.isOngoing(now) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        refreshSleep()
    }

    fun refreshSleep() = viewModelScope.launch {
        sleepCard.value = graph.services.sleep.card()
    }

    fun connectHealth() = viewModelScope.launch {
        graph.services.sleep.requestAccess()
        refreshSleep()
    }

    fun endEpisode(id: EpisodeId, onEnded: (Episode) -> Unit) = viewModelScope.launch {
        graph.endEpisode(id)?.let(onEnded)
    }

    /** Offers to edit or delete the last episode. */
    fun manageEpisode(episode: Episode, onEdit: (EpisodeId) -> Unit) = viewModelScope.launch {
        when (graph.services.dialogs.manageEpisode(episode, graph.timeZone())) {
            EpisodeChoice.Edit -> onEdit(episode.id)
            EpisodeChoice.Delete -> graph.episodes.delete(episode.id)
            null -> Unit
        }
    }
}

enum class EpisodeChoice { Edit, Delete }

/** A delete asks again, as on the Edit Episode screen and in Insights. */
internal suspend fun SystemDialogs.manageEpisode(episode: Episode, timeZone: TimeZone): EpisodeChoice? {
    val dateTime = episode.startedAt.toLocalDateTime(timeZone)
    val choice = chooseAction(
        title = getString(Res.string.common_date_at_time, Dates.fullDate(dateTime.date), Dates.time(dateTime)),
        message = getString(Res.string.common_intensity_of_ten, Numbers.integer(episode.intensity.value)),
        actions = listOf(
            SheetAction(getString(Res.string.common_edit_episode)),
            SheetAction(getString(Res.string.common_delete_episode), destructive = true),
        ),
    )
    return when (choice) {
        0 -> EpisodeChoice.Edit
        1 -> EpisodeChoice.Delete.takeIf { confirmDelete(episode, timeZone) }
        else -> null
    }
}
