import AppIntents
import MigraCore
import WidgetKit

/// Ends the episode in progress from the End Episode control, without opening the app.
/// Both targets compile this file. In the extension the end waits in the outbox for BackgroundSync in the app.
struct EndOngoingEpisodeIntent: AppIntent {
    static let title: LocalizedStringResource = "End Episode"
    static let isDiscoverable = false

    @MainActor
    func perform() async throws -> some IntentResult {
        if let id = try await WatchCore.shared.status().ongoingEpisodeId {
            try await WatchCore.shared.endEpisode(id: id)
        }
        WidgetCenter.shared.reloadAllTimelines()
        return .result()
    }
}

