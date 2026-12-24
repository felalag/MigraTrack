import MigraCore
import SwiftUI
import WidgetKit

struct StatusEntry: TimelineEntry {
    let date: Date
    /// Nil when the shared database cannot be read.
    let painFreeDays: Int?
    let trackedDays: Int
    let isLinked: Bool
    /// When the episode in progress started; nil when none goes on.
    var ongoingSince: Date?

    /// Sample data for the widget gallery only. A real watch face must not show days that the user never logged.
    static let placeholder = StatusEntry(date: .now, painFreeDays: 26, trackedDays: 30, isLinked: true)
    static let unavailable = StatusEntry(date: .now, painFreeDays: nil, trackedDays: 30, isLinked: true)
}

/// Reads the shared database through MigraCore. Pain-free days change at midnight, so the timeline ends there,
/// or earlier when an episode reaches 24 hours and stops counting as ongoing.
struct StatusProvider: TimelineProvider {
    func placeholder(in context: Context) -> StatusEntry { .placeholder }

    func getSnapshot(in context: Context, completion: @escaping (StatusEntry) -> Void) {
        if context.isPreview { return completion(.placeholder) }
        Task { @MainActor in completion(await Self.load()) }
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<StatusEntry>) -> Void) {
        Task { @MainActor in
            let entry = await Self.load()
            let tomorrow = Calendar.current.startOfDay(for: .now).addingTimeInterval(24 * 60 * 60 + 60)
            let retry = Date.now.addingTimeInterval(15 * 60)
            let ongoingEnd = entry.ongoingSince?.addingTimeInterval(24 * 60 * 60 + 1) ?? .distantFuture
            let next = entry.painFreeDays == nil ? retry : min(tomorrow, ongoingEnd)
            completion(Timeline(entries: [entry], policy: .after(next)))
        }
    }

    @MainActor
    private static func load() async -> StatusEntry {
        guard let status = try? await WatchCore.shared.status() else { return .unavailable }
        return StatusEntry(
            date: .now,
            painFreeDays: Int(status.painFreeDays),
            trackedDays: Int(status.trackedDays),
            isLinked: status.isLinked,
            ongoingSince: status.ongoingSince
        )
    }
}

// MARK: - Log Migraine

/// A tap opens the logger, on the watch face and in the Smart Stack alike. While an episode goes on, the complication
/// shows its time, and a tap opens the summary with End Episode. The Live Activity does not cover this: the iPhone
/// cannot start one in the background for an episode logged on the watch.
/// The watch face cannot run a button's intent, and a log through the app reaches the iPhone at once.
struct LogMigraineComplication: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "LogMigraine", provider: StatusProvider()) { entry in
            LogMigraineView(entry: entry)
                .containerBackground(for: .widget) { Color.clear }
                .widgetURL(.logger)
        }
        .configurationDisplayName("Log Migraine")
        .description("Opens the logger. The rectangular style also shows your pain-free days.")
        .supportedFamilies([.accessoryCircular, .accessoryCorner, .accessoryRectangular, .accessoryInline])
    }
}

private struct LogMigraineView: View {
    @Environment(\.widgetFamily) private var family
    let entry: StatusEntry

    var body: some View {
        if let since = entry.ongoingSince {
            OngoingEpisodeView(since: since)
        } else {
            logMigraine
        }
    }

    @ViewBuilder
    private var logMigraine: some View {
        switch family {
        case .accessoryCircular:
            ZStack {
                AccessoryWidgetBackground()
                VStack(spacing: 0) {
                    Image(systemName: "plus").font(.title3.weight(.semibold))
                    Text("LOG")
                }
                .foregroundStyle(Color.migraPink)
                .widgetAccentable()
            }
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("Log Migraine")
        case .accessoryCorner:
            Image(systemName: "plus.circle.fill")
                .font(.title.weight(.semibold))
                .foregroundStyle(Color.migraPink)
                .widgetAccentable()
                .widgetLabel("Log Migraine")
        case .accessoryRectangular:
            rectangular
        default:
            Label("Log Migraine", systemImage: "plus.circle")
        }
    }

    private var rectangular: some View {
        VStack(alignment: .leading, spacing: 2) {
            Label {
                Text("Log Migraine")
            } icon: {
                Image(systemName: "plus.circle.fill").foregroundStyle(Color.migraPink)
            }
            .font(.headline)
            .widgetAccentable()
            if entry.isLinked, let days = entry.painFreeDays {
                // The face stays visible to others on a lowered wrist; WidgetKit redacts these there and when locked.
                Group {
                    Gauge(value: Double(days), in: 0...Double(max(entry.trackedDays, 1))) {}
                        .gaugeStyle(.accessoryLinearCapacity)
                        .tint(Color.migraGreen)
                    Text("\(days) of \(entry.trackedDays) days pain-free")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .privacySensitive()
            } else if entry.isLinked {
                Text("Pain-free days –")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            } else {
                Text("Open MigraTrack on iPhone")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

/// WidgetKit redacts the time and the words on a lowered wrist and a locked face.
private struct OngoingEpisodeView: View {
    @Environment(\.widgetFamily) private var family
    let since: Date

    var body: some View {
        switch family {
        case .accessoryCircular:
            ZStack {
                AccessoryWidgetBackground()
                VStack(spacing: 0) {
                    Image(systemName: "stop.fill").font(.title3)
                    timer.font(.caption2).padding(.horizontal, 4)
                }
                .foregroundStyle(Color.migraPink)
                .widgetAccentable()
            }
            .accessibilityElement(children: .combine)
            .accessibilityLabel("Episode in progress")
        case .accessoryCorner:
            Image(systemName: "stop.circle.fill")
                .font(.title.weight(.semibold))
                .foregroundStyle(Color.migraPink)
                .widgetAccentable()
                .widgetLabel { timer }
                .accessibilityLabel("Episode in progress")
        case .accessoryRectangular:
            VStack(alignment: .leading, spacing: 2) {
                Label {
                    Text("Episode in progress").lineLimit(1).minimumScaleFactor(0.7).privacySensitive()
                } icon: {
                    Image(systemName: "stop.circle.fill").foregroundStyle(Color.migraPink)
                }
                .font(.headline)
                .widgetAccentable()
                timer.font(.title3)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        default:
            Label("Episode in progress", systemImage: "stop.circle").privacySensitive()
        }
    }

    private var timer: some View {
        Text(since, style: .timer)
            .monospacedDigit()
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .privacySensitive()
    }
}

@main
struct MigraTrackComplications: WidgetBundle {
    var body: some Widget {
        LogMigraineComplication()
    }
}
