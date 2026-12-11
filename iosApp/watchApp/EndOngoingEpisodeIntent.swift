import AppIntents

/// The action of the End Episode control. Both targets compile this file. The extension has no WatchConnectivity,
/// so the foreground mode makes the system run the intent in the app, which sends the end to the iPhone at once.
@available(watchOS 26.0, *)
struct EndOngoingEpisodeIntent: AppIntent {
    static let title: LocalizedStringResource = "End Episode"
    static let isDiscoverable = false
    static let supportedModes: IntentModes = .foreground

    @MainActor
    func perform() async throws -> some IntentResult {
        await EpisodeEndLauncher.end()
        return .result()
    }
}

/// The app sets this at launch. The extension never sets it, because it never runs the intent.
@MainActor
enum EpisodeEndLauncher {
    static var end: () async -> Void = {}
}
