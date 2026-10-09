import SwiftUI

/// Apple Watch Digivice. The game itself is the shared Kotlin core (DigiCore), same as on Wear OS.
@main
struct DigiWatchApp: App {
    @StateObject private var model = GameModel()
    @Environment(\.scenePhase) private var phase

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(model)
        }
        .onChange(of: phase) { _, newPhase in
            // Watch apps get suspended without warning: save whenever we leave the foreground
            if newPhase != .active { model.save() }
        }
    }
}
