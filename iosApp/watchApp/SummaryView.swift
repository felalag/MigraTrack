import MigraCore
import SwiftUI

/// The first screen: the pain-free days of the last 30 days and the way into the logger.
struct SummaryView: View {
    @Environment(WatchModel.self) private var model
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    var body: some View {
        @Bindable var model = model
        NavigationStack {
            // Accessibility text sizes scroll, so that no line runs under the time or loses its end.
            // ViewThatFits would scroll at every size: it does not count the number that shrinks to fit.
            Group {
                if dynamicTypeSize.isAccessibilitySize {
                    ScrollView { summary }
                } else {
                    summary
                }
            }
            .bottomAction {
                // A new episode cannot start while one goes on, so ending it takes the place of Log Migraine.
                // One button that changes, not two, so the view under the closing logger keeps its identity.
                let isOngoing = model.status?.ongoingEpisodeId != nil
                Button {
                    if isOngoing {
                        Task { await model.endEpisode() }
                    } else {
                        model.showLogger()
                    }
                } label: {
                    HStack(spacing: 6) {
                        if isOngoing, !dynamicTypeSize.isAccessibilitySize { Image(systemName: "stop.fill").accessibilityHidden(true) }
                        Text(isOngoing ? "End Episode" : "Log Migraine")
                    }
                    .foregroundStyle(isOngoing ? Color.migraPink : .white)
                }
                .handGestureShortcut(.primaryAction)
                // Without it, the 40 mm watch cuts "Новый приступ" to "Новый при…" at the largest text size; with it, the label wraps.
                .minimumScaleFactor(0.8)
                .buttonStyle(.borderedProminent)
                // The colors of the stop button in the Live Activity.
                .tint(isOngoing ? .migraPink.opacity(0.28) : .migraPink)
                .disabled(!isOngoing && model.status?.isLinked == false)
            }
            .opacity(model.isSummaryHidden ? 0 : 1)
            .sheet(isPresented: $model.isLoggerShown) {
                LoggerSheet()
            }
        }
        .task { await model.refresh() }
        .task(id: model.status?.ongoingSince) { await model.refreshWhenOngoingEnds() }
    }

    private var summary: some View {
        VStack(spacing: 4) {
            // Before the link the watch has no days to count, so it shows none, as the complication does.
            PainFreeDays(status: model.status?.isLinked == true ? model.status : nil)
            if let status = model.status, !status.isLinked {
                Text("Open MigraTrack on your iPhone to sync.")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .scenePadding(.horizontal)
    }
}

/// Days without an episode among the tracked days of the window, as a number over a linear gauge.
/// Apple asks apps to hide health data in Always On, so a lowered wrist redacts the numbers and the date.
struct PainFreeDays: View {
    let status: WatchStatus?
    @Environment(\.isLuminanceReduced) private var isLuminanceReduced
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    var body: some View {
        let days = status.map { Int($0.painFreeDays) }
        let window = status.map { Int($0.trackedDays) } ?? 30
        VStack(alignment: .leading, spacing: 4) {
            VStack(alignment: .leading, spacing: 2) {
                Text("Pain-free days")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
                HStack(alignment: .firstTextBaseline, spacing: 0) {
                    Text(days.map { $0.formatted() } ?? "–")
                        .font(.largeTitle.bold())
                        .contentTransition(.numericText())
                    Text(" / \(window)")
                        .font(.title3)
                        .foregroundStyle(.secondary)
                }
                .monospacedDigit()
                .lineLimit(1)
                .minimumScaleFactor(0.5)
                .privacySensitive()
                Gauge(value: Double(days ?? 0), in: 0...Double(max(window, 1))) {}
                    .gaugeStyle(.linearCapacity)
                    .tint(.migraGreen)
                    .privacySensitive()
            }
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("Pain-free days")
            .accessibilityValue(days.map { String(localized: "\($0) of \(window)") } ?? "")
            if let status {
                Group {
                    if let since = status.ongoingSince {
                        Text("Episode in progress").foregroundStyle(Color.migraPink)
                            + Text(verbatim: "\n")
                            + Text("Since \(since.formatted(date: .omitted, time: .shortened))")
                    } else if let last = status.lastEpisodeStartedAt {
                        Text("Last episode \(last.formatted(Self.lastEpisodeDate))")
                    } else {
                        Text("No episodes logged")
                    }
                }
                .font(.caption)
                .foregroundStyle(.secondary)
                // The summary scrolls at accessibility sizes, where two lines cut "Since" off.
                .lineLimit(dynamicTypeSize.isAccessibilitySize ? nil : 2)
                .minimumScaleFactor(0.8)
                .privacySensitive()
            }
        }
        .redacted(reason: isLuminanceReduced ? .privacy : [])
        .animation(.smooth, value: days)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }

    // The iPhone shows Gregorian dates in every region, so the watch does too where the system calendar is Hijri.
    // Text(_:format:) would take the calendar of the environment, so the date becomes a string first.
    private static let lastEpisodeDate: Date.FormatStyle = {
        var style = Date.FormatStyle.dateTime.month(.abbreviated).day()
        style.calendar = Calendar(identifier: .gregorian)
        return style
    }()
}

extension View {
    /// Puts the main action of a screen at the bottom of the safe area, so that the whole button stays clear of the
    /// round corners. The system bottom bar puts it 3 pt from the bottom edge of the 40mm SE display.
    /// At large text sizes the content scrolls under the action, so it fades out there.
    func bottomAction(@ViewBuilder _ action: () -> some View) -> some View {
        safeAreaInset(edge: .bottom, spacing: 4) {
            action()
                .background {
                    LinearGradient(
                        stops: [.init(color: .clear, location: 0), .init(color: .black, location: 0.1)],
                        startPoint: .top, endPoint: .bottom
                    )
                    .padding(.top, -4)
                    .ignoresSafeArea()
                }
        }
    }
}
