import ActivityKit
import AppIntents

/// The Live Activity of an ongoing episode. The app and the widget extension both compile this file.
struct MigraineActivityAttributes: ActivityAttributes {
    /// The activity shows a timer from `startedAt`, so nothing in it changes while it runs.
    struct ContentState: Codable, Hashable {}

    let episodeID: String
    let startedAt: Date
}

/// End Episode on the Lock Screen, in the Dynamic Island and in the Apple Watch Smart Stack.
/// A Live Activity intent runs in the app process, where `EpisodeEnder` reaches the database.
struct EndEpisodeIntent: LiveActivityIntent {
    static let title: LocalizedStringResource = "End Episode"
    static let isDiscoverable = false

    @Parameter(title: "Episode")
    var episodeID: String

    init() {}

    init(episodeID: String) {
        self.episodeID = episodeID
    }

    @MainActor
    func perform() async throws -> some IntentResult {
        await EpisodeEnder.end(episodeID)
        return .result()
    }
}

/// The app sets this at launch. The extension never sets it, because it never runs the intent.
@MainActor
enum EpisodeEnder {
    static var end: (String) async -> Void = { _ in }
}
