import AppIntents
import MigraCore
import WidgetKit

/// Ends the episode in progress without opening the app: from the Smart Stack widget and from the control.
/// Both targets compile this file. In the extension the end waits in the outbox until the app next opens and sends it.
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

