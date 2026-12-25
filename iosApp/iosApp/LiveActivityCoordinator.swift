import ActivityKit
import ComposeApp

/// Keeps one Live Activity for the ongoing episode. ActivityKit starts an activity only while the app is in the
/// foreground, so an episode that arrives from the watch in the background gets its activity at the next launch.
@MainActor
final class LiveActivityCoordinator {
    static let shared = LiveActivityCoordinator()

    private var ongoing: OngoingEpisode?

    func start() {
        EpisodeEnder.end = { id in
            try? await LiveActivityBridge.shared.end(id: id)
            await WatchSyncCoordinator.shared.pushNow()
        }
        LiveActivityBridge.shared.observeOngoing { [weak self] episode in
            self?.ongoing = episode
            Task { await self?.update() }
        }
    }

    /// Call when the app comes to the foreground, to start an activity that the background could not.
    func update() async {
        let episode = ongoing
        let showsEpisode = { (activity: Activity<MigraineActivityAttributes>) in
            episode?.isShownBy(episodeId: activity.attributes.episodeID, startedAt: activity.attributes.startedAt) ?? false
        }
        for activity in Activity<MigraineActivityAttributes>.activities where !showsEpisode(activity) {
            await activity.end(nil, dismissalPolicy: .immediate)
        }
        guard let episode, ActivityAuthorizationInfo().areActivitiesEnabled,
              !Activity<MigraineActivityAttributes>.activities.contains(where: showsEpisode)
        else { return }
        let attributes = MigraineActivityAttributes(episodeID: episode.id, startedAt: episode.startedAt)
        // The app counts an episode as ongoing for 24 hours; the activity goes stale at the same time.
        let content = ActivityContent(state: MigraineActivityAttributes.ContentState(), staleDate: episode.startedAt.addingTimeInterval(24 * 60 * 60))
        _ = try? Activity.request(attributes: attributes, content: content)
    }
}
