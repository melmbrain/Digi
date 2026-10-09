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
                .onAppear {
                    // CI demo screenshots (-demo …) skip the permission prompt so it doesn't cover the screen
                    if !ProcessInfo.processInfo.arguments.contains("-demo") { AlertScheduler.requestAuthorization() }
                }
        }
        .onChange(of: phase) { _, newPhase in
            if newPhase == .active {
                model.cancelAlert()      // on screen: the app shows calls itself
                model.startPedometer()   // count steps walked while away, then live
            } else {
                // Watch apps get suspended without warning: save, stop sensors, and schedule the next call
                model.stopPedometer()
                model.scheduleAlert()
            }
        }
    }
}
