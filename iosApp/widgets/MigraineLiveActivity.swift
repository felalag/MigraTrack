import ActivityKit
import SwiftUI
import WidgetKit

@main
struct MigraTrackWidgets: WidgetBundle {
    var body: some Widget {
        MigraineLiveActivity()
    }
}

/// The ongoing episode on the Lock Screen, in the Dynamic Island, and in the Smart Stack of Apple Watch,
/// which shows the small family. End Episode runs on the iPhone, also when tapped on the watch.
struct MigraineLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: MigraineActivityAttributes.self) { context in
            EpisodeActivityView(attributes: context.attributes)
                .activityBackgroundTint(Color.black.opacity(0.85))
                .activitySystemActionForegroundColor(.white)
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.bottom) {
                    EpisodeRow(attributes: context.attributes)
                }
            } compactLeading: {
                AppIcon(size: 24)
            } compactTrailing: {
                CompactElapsedTime(since: context.attributes.startedAt)
            } minimal: {
                AppIcon(size: 24)
            }
        }
        .supplementalActivityFamilies([.small])
    }
}

private struct EpisodeActivityView: View {
    @Environment(\.activityFamily) private var family
    let attributes: MigraineActivityAttributes

    var body: some View {
        switch family {
        case .small:
            VStack(alignment: .leading, spacing: 4) {
                HStack(spacing: 6) {
                    EpisodeIcon()
                    ElapsedTime(since: attributes.startedAt)
                        .font(.headline)
                }
                EndEpisodeButton(episodeID: attributes.episodeID)
            }
            .padding(8)
        default:
            EpisodeRow(attributes: attributes)
                .padding()
        }
    }
}

/// The Lock Screen and the expanded Dynamic Island.
private struct EpisodeRow: View {
    let attributes: MigraineActivityAttributes

    var body: some View {
        HStack(spacing: 12) {
            AppIcon(size: 44)
            VStack(alignment: .leading, spacing: 2) {
                Text("Episode in progress")
                    .font(.headline)
                    .foregroundStyle(.white)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                ElapsedTime(since: attributes.startedAt, alignment: .leading)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            StopButton(episodeID: attributes.episodeID)
        }
    }
}

/// The dots of the app icon without its wide margin, which would make them too small to see here.
/// Like the logo in the app, it does not mirror in right-to-left languages.
private struct AppIcon: View {
    let size: CGFloat

    var body: some View {
        let dot = size * 0.13
        VStack(spacing: size * 0.032) {
            ForEach(0..<5) { row in
                HStack(spacing: size * 0.032) {
                    ForEach(0..<5) { column in
                        Circle()
                            .fill(row == 1 && column == 3 ? Color.attack : Color.painFree)
                            .frame(width: dot, height: dot)
                    }
                }
            }
        }
        .environment(\.layoutDirection, .leftToRight)
        .frame(width: size, height: size)
        .background(Color(white: 15 / 255), in: RoundedRectangle(cornerRadius: size * 0.225, style: .continuous))
        .accessibilityHidden(true)
    }
}

private extension Color {
    static let attack = Color(red: 1, green: 45 / 255, blue: 85 / 255)
    static let painFree = Color(red: 1, green: 128 / 255, blue: 147 / 255)
}

private struct EpisodeIcon: View {
    var body: some View {
        Image(systemName: "brain.head.profile")
            .foregroundStyle(Color.attack)
            .accessibilityHidden(true)
    }
}

/// Counts up from the start; the system updates it without new content from the app.
private struct ElapsedTime: View {
    let since: Date
    var alignment = TextAlignment.trailing

    var body: some View {
        Text(since, style: .timer)
            .monospacedDigit()
            .multilineTextAlignment(alignment)
    }
}

private struct StopButton: View {
    let episodeID: String

    var body: some View {
        Button(intent: EndEpisodeIntent(episodeID: episodeID)) {
            Image(systemName: "stop.fill")
                .font(.system(size: 20))
                .foregroundStyle(Color.attack)
                .frame(width: 48, height: 48)
                .background(Color.attack.opacity(0.28), in: Circle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("End Episode")
    }
}

/// A timer text takes all the width that it gets, so a hidden text with hours sets the width.
/// From 10 hours the timer has one more digit and shrinks to fit.
private struct CompactElapsedTime: View {
    let since: Date

    var body: some View {
        Text(verbatim: "0:00:00")
            .monospacedDigit()
            .hidden()
            .overlay(alignment: .trailing) {
                ElapsedTime(since: since)
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
            }
    }
}

private struct EndEpisodeButton: View {
    let episodeID: String

    var body: some View {
        Button(intent: EndEpisodeIntent(episodeID: episodeID)) {
            Label("End Episode", systemImage: "checkmark.circle.fill")
                .lineLimit(1)
                .minimumScaleFactor(0.8)
        }
        .tint(Color(red: 48 / 255, green: 209 / 255, blue: 88 / 255))
    }
}
