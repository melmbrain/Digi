import DigiCore
import SwiftUI

/// Colours of the dark default LCD (same as Wear OS)
enum Palette {
    static let background = Color.black
    static let panel = Color(red: 0x15 / 255, green: 0x1A / 255, blue: 0x13 / 255)
    static let dotOff = Color(red: 0x23 / 255, green: 0x2A / 255, blue: 0x20 / 255)
    static let dotOn = Color(red: 0xC6 / 255, green: 0xE3 / 255, blue: 0xA0 / 255)
    static let alert = Color(red: 1, green: 0xB4 / 255, blue: 0x54 / 255)
    /// Labels on settings / switch screens (dimmer than lit dots, same as Wear OS)
    static let dim = Color(red: 0x6E / 255, green: 0x7F / 255, blue: 0x62 / 255)
}

struct ContentView: View {
    @EnvironmentObject var model: GameModel
    @State private var crown = 0.0
    @State private var crownAnchor = 0.0
    private let timer = Timer.publish(every: 0.1, on: .main, in: .common).autoconnect()

    var body: some View {
        ZStack {
            Palette.background.ignoresSafeArea()
            if model.settingsOpen {
                SettingsView(onBack: { model.settingsOpen = false })
            } else if model.switchOpen {
                SwitchView(onBack: { model.switchOpen = false })
            } else if model.screen.prompt == Prompt.barcode {
                BarcodePad(onSubmit: { model.submitBarcode($0) }, onCancel: { model.cancelPrompt() })
            } else if model.gridOpen {
                MenuGrid(
                    attention: model.screen.anyCalling,
                    onSelect: { i in
                        model.gridOpen = false
                        if i == 5 { model.settingsOpen = true } else if i == 7 { model.switchOpen = true } else { model.selectMenu(i) }
                    },
                    onBack: { model.gridOpen = false }
                )
            } else {
                PetScreen(screen: model.screen, onTap: model.tapLcd, onBack: model.back)
            }
        }
        .focusable()
        .digitalCrownRotation($crown, from: -1_000_000, through: 1_000_000, sensitivity: .low, isContinuous: true)
        .onChange(of: crown) { _, value in
            // One step per detent-ish amount, remainder dropped (like the Wear OS app)
            if abs(value - crownAnchor) >= 1 {
                crownAnchor = value
                if !model.gridOpen { model.crownStep() }
            }
        }
        .onReceive(timer) { _ in model.tick() }
        .onAppear { openDemoScreen() }
    }

    /// CI screenshots: launch with `-demo grid|settings|switch` to open that screen directly
    private func openDemoScreen() {
        let args = ProcessInfo.processInfo.arguments
        guard let i = args.firstIndex(of: "-demo"), i + 1 < args.count else { return }
        switch args[i + 1] {
        case "grid": model.gridOpen = true
        case "settings": model.settingsOpen = true
        case "switch": model.switchOpen = true
        case "theme": model.applySetting { s in s.theme = 3; s.speedHack = true } // themed LCD + C key
        default: break
        }
    }
}

/// Home: pet dots / title, the LCD (inset from the round edge), back key when inside a menu
struct PetScreen: View {
    @EnvironmentObject var model: GameModel
    let screen: Screen
    let onTap: (Int32, Int32) -> Void
    let onBack: () -> Void

    var body: some View {
        VStack(spacing: 6) {
            Group {
                if let title = screen.title {
                    DotText(text: title, dot: 2)
                } else {
                    SlotDots(screen: screen)
                }
            }
            .frame(height: 18)
            HStack(spacing: 2) {
                // Mash phase: left = count, right = seconds left (beside the LCD, like Wear OS)
                sideLabel(screen.tap.map { "\($0.count)" })
                LcdView(frame: screen.lcd, theme: Int(model.settings.theme), onTap: onTap)
                sideLabel(screen.tap.map { "\(($0.remainingMs + 999) / 1000)S" })
            }
            // Keep the layout stable: the back key's space is always reserved
            ZStack {
                if !screen.idle {
                    BackKey(action: onBack)
                } else if model.settings.speedHack {
                    HackKey { model.holdSpeedHack($0) }
                }
            }
            .frame(height: 26)
        }
        .padding(.horizontal, 2)
    }

    private func sideLabel(_ text: String?) -> some View {
        ZStack {
            if let text { DotText(text: text, dot: 1.5) }
        }
        .frame(width: 18)
    }
}

/// One dot per pet (current bigger, calling orange) + wild opponents waiting
struct SlotDots: View {
    let screen: Screen

    var body: some View {
        HStack(spacing: 6) {
            ForEach(Array(screen.slots.enumerated()), id: \.offset) { _, b in
                Circle()
                    .fill(b.calling ? Palette.alert : (b.current ? Palette.dotOn : Palette.dotOff))
                    .frame(width: b.current ? 8 : 6, height: b.current ? 8 : 6)
            }
            if screen.encounters > 0 {
                DotText(text: "!\(screen.encounters)", color: Palette.alert, dot: 1.5)
            }
        }
    }
}
