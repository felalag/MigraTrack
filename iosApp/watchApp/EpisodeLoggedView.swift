import SwiftUI

/// Confirms the save with a checkmark the size of the intensity gauge and names the medications it logged, which
/// Edit Episode can change. Done and the close button return to the summary.
struct EpisodeLoggedView: View {
    @Environment(WatchModel.self) private var model

    var body: some View {
        Checkmark(label: "Episode logged")
            .bottomAction {
                VStack(spacing: 4) {
                    if let medications = model.logged?.medications, !medications.isEmpty {
                        Label(medications, systemImage: "pills.fill")
                            .font(.footnote)
                            .foregroundStyle(.secondary)
                            .lineLimit(2)
                            .minimumScaleFactor(0.8)
                    }
                    Button("Done") {
                        model.logger = nil
                    }
                    .handGestureShortcut(.primaryAction)
                    .buttonStyle(.borderedProminent)
                    .tint(.migraPink)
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
            Checkmark(label: "Episode ended")
                .accessibilityHidden(true)
            Text("Episode ended")
                .font(.headline)
                .multilineTextAlignment(.center)
        }
        .presentationBackground { Glow(color: .migraGreen) }
    }
}

/// A checkmark the size of the intensity gauge, so that it takes the place of the gauge.
private struct Checkmark: View {
    let label: LocalizedStringKey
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
                .accessibilityLabel(label)
        }
        .onAppear { hasAppeared = true }
    }
}
