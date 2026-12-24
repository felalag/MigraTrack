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
        case logged
        case ended
    }

    var status: WatchStatus?
    /** The episode the logger just saved, for Episode logged and Details. */
    private(set) var logged: WatchEpisode?
    /// The logger sheet over the summary; nil when it is closed.
    var logger: LoggerStep? {
        didSet { if logger == nil { isSummaryHidden = false } }
    }
    /// Keeps the summary from a flash before Pain Intensity. A complication tap hides it until its logger closes.
    /// A cold launch hides it until the first refresh, because the URL of the tap can arrive after the app is active.
    private(set) var isSummaryHidden = true
    private(set) var isSaving = false
    /// A complication tap that found an episode in progress. The iPhone can end that episode while the app is
    /// suspended; its context then arrives a moment after the tap, and the logger opens if that is within 10 s.
    private var loggerRequestedAt: Date?
    private static let loggerRequestWindow: TimeInterval = 10

    var isLoggerShown: Bool {
        get { logger != nil }
        set { if !newValue { logger = nil } }
    }

    func refresh() async {
        status = try? await WatchCore.shared.status()
        let isOngoing = status?.ongoingEpisodeId != nil
        // An episode that the iPhone sends while Pain Intensity shows blocks the save, so the summary returns.
        if logger == .intensity, !isSaving, isOngoing {
            logger = nil
        }
        if let requestedAt = loggerRequestedAt, !isOngoing {
            loggerRequestedAt = nil
            if logger == nil, Date.now.timeIntervalSince(requestedAt) < Self.loggerRequestWindow {
                showLogger()
            }
        }
        if logger == nil { isSummaryHidden = false }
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
        loggerRequestedAt = nil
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

    func undoEnd() async {
        do {
            try await WatchCore.shared.undoEnd()
            logger = nil
            await refresh()
            WidgetCenter.shared.reloadAllTimelines()
            PhoneConnection.shared.flush()
        } catch {
            WKInterfaceDevice.current().play(.failure)
        }
    }

    func showLogger() {
        loggerRequestedAt = nil
        logger = .intensity
    }

    /// A tap on the complication can launch the app before the first refresh, so the status loads first.
    func showLoggerIfNoEpisodeGoesOn() {
        loggerRequestedAt = .now
        isSummaryHidden = true
        Task { await refresh() }
    }

    /// The next visit starts on the summary, as Apple's own watch apps do.
    func reset() {
        loggerRequestedAt = nil
        logger = nil
    }

    func save(intensity: Int) async {
        guard !isSaving else { return }
        isSaving = true
        defer { isSaving = false }
        do {
            logged = try await WatchCore.shared.log(intensity: Int32(intensity), withMedications: false)
            logger = .logged
            WKInterfaceDevice.current().play(.success)
            await refresh()
            WidgetCenter.shared.reloadAllTimelines()
            PhoneConnection.shared.flush()
        } catch {
            WKInterfaceDevice.current().play(.failure)
        }
    }
}
