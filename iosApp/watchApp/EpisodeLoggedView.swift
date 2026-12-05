import SwiftUI

/// Confirms the save with a checkmark the size of the intensity gauge and names the medications it logged, which
/// Edit Episode can change. Done and the close button return to the summary.
struct EpisodeLoggedView: View {
    @Environment(WatchModel.self) private var model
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
                .accessibilityLabel("Episode logged")
        }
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
        .onAppear { hasAppeared = true }
    }
}
