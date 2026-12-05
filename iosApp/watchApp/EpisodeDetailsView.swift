import MigraCore
import SwiftUI

/// Edit Episode on the watch: the medications taken, the region, the symptoms and the possible triggers.
/// Each change saves at once, as in the system Settings lists, and leaves for the iPhone with the next flush.
/// The logger shows it right after the save; Done there moves on to Episode logged.
struct EpisodeDetailsView: View {
    let episodeID: String
    let onDone: () -> Void
    @State private var details: WatchEpisodeDetails?

    var body: some View {
        List {
            if let details {
                if !details.medications.isEmpty {
                    Section("Medications") {
                        ForEach(details.medications, id: \.id) { choice in
                            Toggle(choice.name, isOn: binding(choice.isSelected) { isOn in
                                try await WatchCore.shared.setMedication(id: episodeID, medicationId: choice.id, isTaken: isOn)
                            })
                        }
                    }
                }
                Section("Cranial Epicenter") {
                    ForEach(WatchCore.shared.regions, id: \.self) { region in
                        let isSelected = details.region == region
                        Button {
                            change { try await WatchCore.shared.setRegion(id: episodeID, region: isSelected ? nil : region) }
                        } label: {
                            HStack {
                                Text(EpisodeNames.region(region))
                                Spacer()
                                if isSelected {
                                    Image(systemName: "checkmark").foregroundStyle(Color.migraPink)
                                }
                            }
                        }
                        .accessibilityAddTraits(isSelected ? .isSelected : [])
                    }
                }
                Section("Symptoms") {
                    ForEach(WatchCore.shared.symptoms, id: \.self) { symptom in
                        Toggle(isOn: binding(details.symptoms.contains(symptom)) { isOn in
                            try await WatchCore.shared.setSymptom(id: episodeID, symptom: symptom, isOn: isOn)
                        }) {
                            Text(EpisodeNames.symptom(symptom))
                        }
                    }
                }
                if !details.triggers.isEmpty {
                    Section("Possible Triggers") {
                        ForEach(details.triggers, id: \.id) { choice in
                            Toggle(isOn: binding(choice.isSelected) { isOn in
                                try await WatchCore.shared.setTrigger(id: episodeID, triggerId: choice.id, isNoted: isOn)
                            }) {
                                // A built-in trigger arrives under its English name, which is the key of its translation.
                                Text(LocalizedStringKey(choice.name))
                            }
                        }
                    }
                }
            }
        }
        .tint(.migraPink)
        .navigationTitle("Edit Episode")
        .toolbar {
            ToolbarItem(placement: .bottomBar) {
                Button("Done", systemImage: "checkmark", action: onDone)
                    .handGestureShortcut(.primaryAction)
            }
        }
        .task { await reload() }
    }

    private func binding(_ value: Bool, set: @escaping (Bool) async throws -> Void) -> Binding<Bool> {
        Binding(get: { value }, set: { isOn in change { try await set(isOn) } })
    }

    private func change(_ action: @escaping () async throws -> Void) {
        Task {
            try? await action()
            await reload()
            PhoneConnection.shared.flush()
        }
    }

    private func reload() async {
        details = try? await WatchCore.shared.details(id: episodeID)
    }
}

/// The names of the regions and symptoms that WatchCore passes as enum names, in the words of the iPhone form.
enum EpisodeNames {
    static func region(_ name: String) -> LocalizedStringResource {
        switch name {
        case "LeftTemple": "Left Temple"
        case "RightTemple": "Right Temple"
        case "FrontalBrow": "Frontal / Brow"
        case "RetroOrbital": "Retro-Orbital"
        default: "Occipital & Cervical Neck"
        }
    }

    static func symptom(_ name: String) -> LocalizedStringResource {
        switch name {
        case "ScintillatingScotoma": "Scintillating Scotoma (Visual)"
        case "NeckStiffness": "Neck Stiffness"
        case "Photophobia": "Photophobia (Light)"
        case "Nausea": "Nausea"
        case "Phonophobia": "Phonophobia (Sound)"
        case "Aphasia": "Aphasia / Brain Fog"
        default: "Tingling / Paresthesia"
        }
    }
}
