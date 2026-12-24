import SwiftUI

/// The last screen of the logger. The episode is saved, so the details are optional. Only the close button leaves it,
/// so the app does not offer End Episode right after the log; watchOS returns to the watch face after the
/// Return to Clock time.
struct EpisodeLoggedView: View {
    let episodeID: String

    var body: some View {
        VStack(spacing: 4) {
            Checkmark()
            Text("Episode logged")
                .font(.headline)
                .multilineTextAlignment(.center)
        }
        .bottomAction {
            NavigationLink("Add Details") { EpisodeDetailsView(episodeID: episodeID) }
        }
    }
}

/// The last screen after End Episode. Only the close button leaves it, so the app does not offer Log Migraine
/// right after the end; watchOS returns to the watch face after the Return to Clock time.
struct EpisodeEndedView: View {
    @Environment(WatchModel.self) private var model

    var body: some View {
        VStack(spacing: 4) {
            Checkmark()
            Text("Episode ended")
                .font(.headline)
                .multilineTextAlignment(.center)
        }
        .bottomAction {
            Button("Undo") { Task { await model.undoEnd() } }
        }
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
                .symbolEffect(.bounce, value: hasAppeared)
                .frame(width: side, height: side)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .accessibilityHidden(true)
        }
        .onAppear { hasAppeared = true }
    }
}
