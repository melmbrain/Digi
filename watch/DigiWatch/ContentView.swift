import DigiCore
import SwiftUI

/// Colours of the dark default LCD (same as Wear OS)
enum Palette {
    static let background = Color.black
    static let panel = Color(red: 0x15 / 255, green: 0x1A / 255, blue: 0x13 / 255)
    static let dotOff = Color(red: 0x23 / 255, green: 0x2A / 255, blue: 0x20 / 255)
    static let dotOn = Color(red: 0xC6 / 255, green: 0xE3 / 255, blue: 0xA0 / 255)
    static let alert = Color(red: 1, green: 0xB4 / 255, blue: 0x54 / 255)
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
    }
}

/// Home: pet dots / title, the LCD, back key when inside a menu
struct PetScreen: View {
    let screen: Screen
    let onTap: (Int32, Int32) -> Void
    let onBack: () -> Void

    var body: some View {
        VStack(spacing: 4) {
            if let title = screen.title {
                Text(title).font(.system(size: 14, weight: .bold, design: .monospaced)).foregroundColor(Palette.dotOn)
            } else {
                SlotDots(screen: screen)
            }
            ZStack {
                LcdView(frame: screen.lcd, onTap: onTap)
                if let tap = screen.tap {
                    HStack {
                        Text("\(tap.count)")
                        Spacer()
                        Text("\((tap.remainingMs + 999) / 1000)s")
                    }
                    .font(.system(size: 12, design: .monospaced))
                    .foregroundColor(Palette.dotOn)
                    .offset(y: 40)
                }
            }
            if !screen.idle {
                Button(action: onBack) { Image(systemName: "arrow.uturn.backward") }
                    .buttonStyle(.bordered)
                    .frame(width: 56, height: 28)
            }
        }
        .padding(.horizontal, 6)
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
                Text("!\(screen.encounters)").font(.system(size: 11, weight: .bold, design: .monospaced)).foregroundColor(Palette.alert)
            }
        }
        .frame(height: 16)
    }
}
