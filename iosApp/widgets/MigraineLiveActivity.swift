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
                DynamicIslandExpandedRegion(.leading) {
                    EpisodeIcon()
                }
                DynamicIslandExpandedRegion(.trailing) {
                    ElapsedTime(since: context.attributes.startedAt)
                        .font(.title3.weight(.semibold))
                }
                DynamicIslandExpandedRegion(.center) {
                    Text("Episode in progress")
                        .font(.headline)
                        .lineLimit(1)
                }
                DynamicIslandExpandedRegion(.bottom) {
                    EndEpisodeButton(episodeID: context.attributes.episodeID)
                }
            } compactLeading: {
                EpisodeIcon()
            } compactTrailing: {
                CompactElapsedTime(since: context.attributes.startedAt)
            } minimal: {
                EpisodeIcon()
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
            HStack(spacing: 12) {
                EpisodeIcon()
                    .font(.title2)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Episode in progress")
                        .font(.headline)
                        .foregroundStyle(.white)
                    ElapsedTime(since: attributes.startedAt)
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
                Spacer(minLength: 8)
                EndEpisodeButton(episodeID: attributes.episodeID)
                    .fixedSize()
            }
            .padding()
        }
    }
}

private struct EpisodeIcon: View {
    var body: some View {
        Image(systemName: "brain.head.profile")
            .foregroundStyle(Color(red: 1, green: 45 / 255, blue: 85 / 255))
            .accessibilityHidden(true)
    }
}

/// Counts up from the start; the system updates it without new content from the app.
private struct ElapsedTime: View {
    let since: Date

    var body: some View {
        Text(since, style: .timer)
            .monospacedDigit()
            .multilineTextAlignment(.trailing)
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
