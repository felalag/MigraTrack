import AppIntents
import MigraCore
import WatchKit
import WidgetKit

/// Siri, the Shortcuts app and the Action button log a migraine on the watch itself, as the iPhone intent does there.
/// The episode waits in the outbox until the phone takes it in, so the watch does not need the phone nearby.
struct LogMigraineIntent: AppIntent {
    static let title: LocalizedStringResource = "Log Migraine Episode"
    static let description = IntentDescription(
        "Logs an episode now with your typical pain intensity and acute medications from MigraTrack."
    )

    /// Empty from Siri, which then logs the typical intensity, as the iPhone does. The Shortcuts app can set it.
    @Parameter(title: "Pain Intensity", inclusiveRange: (1, 10))
    var intensity: Int?

    @MainActor
    func perform() async throws -> some IntentResult & ProvidesDialog {
        let status = try await WatchCore.shared.status()
        guard status.isLinked else {
            throw SetupNeeded()
        }
        if status.ongoingEpisodeId != nil {
            return .result(dialog: "End the current episode before you log a new one.")
        }
        let episode = try await WatchCore.shared.log(
            intensity: Int32(intensity ?? Int(status.presetIntensity)), withMedications: true
        )
        WKInterfaceDevice.current().play(.success)
        WidgetCenter.shared.reloadAllTimelines()
        PhoneConnection.shared.flush()
        let level = Int(episode.intensity)
        if episode.medications.isEmpty {
            return .result(dialog: "Logged a migraine episode: intensity \(level) of 10.")
        }
        return .result(dialog: "Logged a migraine episode: intensity \(level) of 10, with \(episode.medications).")
    }
}

/// Before onboarding on the iPhone, the watch has no preset to log.
private struct SetupNeeded: Error, CustomLocalizedStringResourceConvertible {
    var localizedStringResource: LocalizedStringResource { "Finish setup in MigraTrack first." }
}

struct MigraTrackWatchShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: LogMigraineIntent(),
            phrases: [
                "Log a migraine in \(.applicationName)",
                "Log migraine with \(.applicationName)",
            ],
            shortTitle: "Log Migraine",
            systemImageName: "brain.head.profile"
        )
    }
}
