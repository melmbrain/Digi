import SwiftUI

/// iPhone shell for sideloading: it only carries the watch app (Watch/DigiWatch.app inside this bundle).
/// Installing it on the iPhone lets the Watch app install Digi on the paired Apple Watch.
@main
struct DigiPhoneApp: App {
    var body: some Scene {
        WindowGroup {
            VStack(spacing: 12) {
                Text("Digi").font(.largeTitle.bold())
                Text("This app only carries the Apple Watch app.\nOpen the Watch app on this iPhone → My Watch → Digi → Install.")
                    .multilineTextAlignment(.center)
                    .padding()
            }
        }
    }
}
