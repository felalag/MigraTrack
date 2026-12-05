import MigraCore
import SwiftUI

/// The first screen: the pain-free days of the last 30 days and the way into the logger.
struct SummaryView: View {
    @Environment(WatchModel.self) private var model

    var body: some View {
        @Bindable var model = model
        NavigationStack {
            VStack(spacing: 4) {
                PainFreeDays(status: model.status)
                if let status = model.status, !status.isLinked {
                    Text("Open MigraTrack on your iPhone to sync.")
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
            .scenePadding(.horizontal)
            .bottomAction {
                // While an episode goes on, ending it is the main action, and a new log moves to the toolbar.
                if model.status?.ongoingEpisodeId != nil {
                    Button("End Episode") {
                        Task { await model.endEpisode() }
                    }
                    .handGestureShortcut(.primaryAction)
                    .minimumScaleFactor(0.8)
                    .buttonStyle(.borderedProminent)
                    .tint(.migraGreen)
                } else {
                    Button("Log Migraine") {
                        model.showLogger()
                    }
                    .handGestureShortcut(.primaryAction)
                    // Without it, the 40 mm watch cuts "Новый приступ" to "Новый при…" at the largest text size; with it, the label wraps.
                    .minimumScaleFactor(0.8)
                    .buttonStyle(.borderedProminent)
                    .tint(.migraPink)
                    .disabled(model.status?.isLinked == false)
                }
            }
            .toolbar {
                if model.status?.ongoingEpisodeId != nil {
                    ToolbarItem(placement: .topBarTrailing) {
                        Button {
                            model.showLogger()
                        } label: {
                            Label("Log Migraine", systemImage: "plus")
                        }
                    }
                }
            }
            .sheet(isPresented: $model.isLoggerShown) {
                LoggerSheet()
            }
        }
        .task { await model.refresh() }
    }
}

/// Days without an episode among the tracked days of the window, as a number over a linear gauge.
/// Apple asks apps to hide health data in Always On, so a lowered wrist redacts the numbers and the date.
struct PainFreeDays: View {
    let status: WatchStatus?
    @Environment(\.isLuminanceReduced) private var isLuminanceReduced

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
                .lineLimit(2)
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
    func bottomAction(@ViewBuilder _ action: () -> some View) -> some View {
        safeAreaInset(edge: .bottom, spacing: 4, content: action)
    }
}
