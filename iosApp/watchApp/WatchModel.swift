import MigraCore
import Observation
import WatchKit
import WidgetKit

/// State of the watch app for SwiftUI. MigraCore (Kotlin) owns the data and the rules.
@MainActor
@Observable
final class WatchModel {
    enum LoggerStep {
        case intensity
        case details
        case logged
        case ended
    }

    var status: WatchStatus?
    /** The episode the logger just saved, for Episode logged and Edit Episode. */
    private(set) var logged: WatchEpisode?
    /// The logger sheet over the summary; nil when it is closed.
    var logger: LoggerStep?
    private(set) var isSaving = false

    var isLoggerShown: Bool {
        get { logger != nil }
        set { if !newValue { logger = nil } }
    }

    func refresh() async {
        status = try? await WatchCore.shared.status()
        // An episode that the iPhone sends while Pain Intensity shows blocks the save, so the summary returns.
        if logger == .intensity, !isSaving, status?.ongoingEpisodeId != nil {
            logger = nil
        }
    }

    /// An episode stops counting as ongoing 24 hours after its start, also while the app stays on screen.
    func refreshWhenOngoingEnds() async {
        guard let since = status?.ongoingSince else { return }
        do {
            try await Task.sleep(for: .seconds(since.addingTimeInterval(24 * 60 * 60).timeIntervalSinceNow + 1))
        } catch {
            return
        }
        await refresh()
    }

    func endEpisode() async {
        guard let id = status?.ongoingEpisodeId else { return }
        do {
            try await WatchCore.shared.endEpisode(id: id)
            logger = .ended
            WKInterfaceDevice.current().play(.success)
            await refresh()
            WidgetCenter.shared.reloadAllTimelines()
            PhoneConnection.shared.flush()
        } catch {
            WKInterfaceDevice.current().play(.failure)
        }
    }

    func showLogger() {
        logger = .intensity
    }

    /// A tap on the complication can launch the app before the first refresh, so the status loads first.
    func showLoggerIfNoEpisodeGoesOn() async {
        await refresh()
        if status?.ongoingEpisodeId == nil {
            showLogger()
        }
    }

    func save(intensity: Int) async {
        guard !isSaving else { return }
        isSaving = true
        defer { isSaving = false }
        do {
            logged = try await WatchCore.shared.log(intensity: Int32(intensity))
            logger = .details
            WKInterfaceDevice.current().play(.success)
            await refresh()
            WidgetCenter.shared.reloadAllTimelines()
            PhoneConnection.shared.flush()
        } catch {
            WKInterfaceDevice.current().play(.failure)
        }
    }
}
