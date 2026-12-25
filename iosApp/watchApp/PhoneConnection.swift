import MigraCore
import os
import WatchConnectivity
import WatchKit
import WidgetKit

/// The watch end of WatchConnectivity: applies the phone's context and sends the outbox.
/// The outbox holds new logs and edits; each stays until a phone context shows it.
final class PhoneConnection: NSObject, WCSessionDelegate {
    static let shared = PhoneConnection()

    /// Called on the main thread after a context from the phone was applied.
    var onContextApplied: (() -> Void)?
    private let runningApplies = OSAllocatedUnfairLock(initialState: 0)

    func start() {
        guard WCSession.isSupported() else { return }
        WCSession.default.delegate = self
        WCSession.default.activate()
    }

    /// Sends the outbox. A reachable phone answers with its new context, which confirms the episodes at once.
    /// Otherwise the batch is queued; episodes stay in the outbox until a context lists them, so a lost batch is sent again.
    func flush() {
        Task { await send() }
    }

    @MainActor
    func send() async {
        let session = WCSession.default
        // A background launch runs its task before the activation that start() asked for completes.
        for _ in 0..<20 where session.activationState != .activated {
            try? await Task.sleep(for: .milliseconds(250))
        }
        guard session.activationState == .activated,
              let batch = try? await WatchCore.shared.pendingBatch() else { return }
        if session.isReachable {
            session.sendMessage(["batch": batch], replyHandler: { reply in
                self.delivered(batch)
                if let context = reply["context"] as? String { self.apply(context: context) }
            }, errorHandler: { _ in
                self.queue(batch)
            })
        } else {
            queue(batch)
        }
    }

    /// One queued transfer at a time, so the same batch does not pile up.
    private func queue(_ batch: String) {
        let session = WCSession.default
        guard session.outstandingUserInfoTransfers.isEmpty else { return }
        session.transferUserInfo(["batch": batch])
    }

    private func delivered(_ batch: String) {
        Task { @MainActor in try? await WatchCore.shared.markDelivered(batch: batch) }
    }

    func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: Error?) {
        if let context = session.receivedApplicationContext["context"] as? String { apply(context: context) }
        flush()
    }

    func session(_ session: WCSession, didReceiveApplicationContext applicationContext: [String: Any]) {
        if let context = applicationContext["context"] as? String { apply(context: context) }
    }

    /// The channel that wakes this app to update the complication.
    func session(_ session: WCSession, didReceiveUserInfo userInfo: [String: Any] = [:]) {
        if let context = userInfo["context"] as? String { apply(context: context) }
    }

    /// Returns when everything the phone sent is stored. watchOS suspends the app when its background task ends.
    @MainActor
    func receivePending() async {
        let session = WCSession.default
        for _ in 0..<100 where session.activationState != .activated || session.hasContentPending || runningApplies.withLock({ $0 }) > 0 {
            try? await Task.sleep(for: .milliseconds(100))
        }
    }

    func sessionReachabilityDidChange(_ session: WCSession) {
        if session.isReachable { flush() }
    }

    func session(_ session: WCSession, didFinish userInfoTransfer: WCSessionUserInfoTransfer, error: Error?) {
        guard error == nil, let batch = userInfoTransfer.userInfo["batch"] as? String else { return }
        delivered(batch)
    }

    private func apply(context: String) {
        runningApplies.withLock { $0 += 1 }
        Task { @MainActor in
            defer { runningApplies.withLock { $0 -= 1 } }
            try? await WatchCore.shared.applyPhoneContext(json: context)
            WidgetCenter.shared.reloadAllTimelines()
            self.onContextApplied?()
            await BackgroundSync.schedule()
        }
    }
}

/// A change can stay in the outbox after the app leaves the screen: watchOS can suspend the app before the send,
/// and a lost transfer is sent again only by a later flush. While the outbox holds changes, the app wakes to send them.
@MainActor
enum BackgroundSync {
    static let identifier = "sync"

    /// watchOS gives an app with a complication on the face about four background refreshes an hour.
    static func schedule() async {
        guard (try? await WatchCore.shared.pendingBatch()) != nil else { return }
        WKApplication.shared().scheduleBackgroundRefresh(
            withPreferredDate: .now.addingTimeInterval(15 * 60),
            userInfo: identifier as NSString
        ) { _ in }
    }

    static func run() async {
        await PhoneConnection.shared.send()
        await schedule()
    }
}
