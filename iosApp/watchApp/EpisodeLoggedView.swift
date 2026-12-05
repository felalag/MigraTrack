import SwiftUI

/// Confirms the save with a checkmark the size of the intensity gauge and names the medications it logged, which
/// Edit Episode can change. Only the close button leaves it, so the app does not offer End Episode right after the
/// log; watchOS returns to the watch face after the Return to Clock time.
struct EpisodeLoggedView: View {
    @Environment(WatchModel.self) private var model

    var body: some View {
        VStack(spacing: 4) {
            Checkmark()
            Text("Episode logged")
                .font(.headline)
                .multilineTextAlignment(.center)
            if let medications = model.logged?.medications, !medications.isEmpty {
                Label(medications, systemImage: "pills.fill")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
                    .minimumScaleFactor(0.8)
            }
        }
        .toolbar {
            if let id = model.logged?.id {
                ToolbarItem(placement: .topBarTrailing) {
                    NavigationLink {
                        EpisodeDetailsView(episodeID: id)
                    } label: {
                        Label("Edit Episode", systemImage: "pencil")
                    }
                }
            }
        }
        .presentationBackground { Glow(color: .migraPink) }
    }
}

/// The last screen after End Episode. Only the close button leaves it, so the app does not offer Log Migraine
/// right after the end; watchOS returns to the watch face after the Return to Clock time.
struct EpisodeEndedView: View {
    var body: some View {
        VStack(spacing: 4) {
            Checkmark()
            Text("Episode ended")
                .font(.headline)
                .multilineTextAlignment(.center)
        }
        .presentationBackground { Glow(color: .migraGreen) }
    }
}

/// A checkmark the size of the intensity gauge, so that it takes the place of the gauge. The text under it names it
/// for VoiceOver.
private struct Checkmark: View {
    @State private var hasAppeared = false

    var body: some View {
        GeometryReader { geometry in
            let side = DialMetrics.side(in: geometry.size)
            Image(systemName: "checkmark.circle.fill")
                .resizable()
                .scaledToFit()
                .fontWeight(.semibold)
                .symbolRenderingMode(.palette)
                .foregroundStyle(.black, Color.migraGreen)
                .shadow(color: .migraGreen.opacity(0.45), radius: DialMetrics.line(side: side) * 0.6)
                .symbolEffect(.bounce, value: hasAppeared)
                .frame(width: side, height: side)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .accessibilityHidden(true)
        }
        .onAppear { hasAppeared = true }
    }
}
