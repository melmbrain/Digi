import DigiCore
import SwiftUI

// MARK: - Settings

/// Settings (theme, sound, vibration, alerts, menu timeout). Saved immediately, same options as Wear OS.
struct SettingsView: View {
    @EnvironmentObject var model: GameModel
    let onBack: () -> Void

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                DotText(text: "SETTINGS", dot: 2)

                stepper("THEME", value: themeLabel) { dir in
                    model.applySetting { s in s.theme = Int32((Int(s.theme) + dir + 10) % 10) }
                }
                toggle("SOUND", on: model.settings.sound) { model.applySetting { s in s.sound = !s.sound } }
                toggle("VIBRATION", on: model.settings.haptics) { model.applySetting { s in s.haptics = !s.haptics } }
                toggle("ALERTS", on: model.settings.alarms) { model.applySetting { s in s.alarms = !s.alarms } }
                stepper("MENU TIMEOUT", value: timeoutLabel) { dir in
                    model.applySetting { s in
                        s.menuTimeoutSeconds = dir > 0 ? s.nextMenuTimeout() : s.previousMenuTimeout()
                    }
                }

                BackKey(action: onBack)

                // Hidden past the end: keep scrolling and the Digivice's back cover turns up (speed hack)
                Spacer().frame(height: 140)
                BackCover(shorted: model.settings.speedHack) { on in model.applySetting { s in s.speedHack = on } }
                    .padding(.horizontal, 6)
                Spacer().frame(height: 40)
            }
            .padding(.vertical, 8)
        }
    }

    private var themeLabel: String { model.settings.theme == 0 ? "DARK" : "\(model.settings.theme)" }
    private var timeoutLabel: String {
        let t = model.settings.menuTimeoutSeconds
        return t == 0 ? "OFF" : "\(t)S"
    }

    private func toggle(_ label: String, on: Bool, _ act: @escaping () -> Void) -> some View {
        VStack(spacing: 4) {
            DotText(text: label, color: Palette.dim, dot: 1.5)
            PillKey(label: on ? "ON" : "OFF", lit: on, action: act)
        }
    }

    private func stepper(_ label: String, value: String, _ act: @escaping (Int) -> Void) -> some View {
        VStack(spacing: 4) {
            DotText(text: label, color: Palette.dim, dot: 1.5)
            HStack(spacing: 10) {
                RoundKey(label: "-") { act(-1) }
                DotText(text: value, dot: 2.2).frame(minWidth: 50)
                RoundKey(label: "+") { act(1) }
            }
        }
    }
}

// MARK: - Pet switch

/// Pick which pet to raise, release a pet, or add a new egg. Mirrors the Wear OS switch screen.
struct SwitchView: View {
    @EnvironmentObject var model: GameModel
    let onBack: () -> Void
    @State private var confirmRelease: String?

    var body: some View {
        ScrollView {
            VStack(spacing: 10) {
                DotText(text: "SWITCH", dot: 2)
                ForEach(model.slots, id: \.id) { slot in
                    petRow(slot)
                }
                if model.canAddPet {
                    PillKey(label: "+ NEW EGG", width: 120) { model.addPet(); onBack() }
                }
                BackKey(action: onBack)
            }
            .padding(.vertical, 8)
        }
    }

    @ViewBuilder
    private func petRow(_ slot: SlotSummary) -> some View {
        VStack(spacing: 4) {
            LcdThumb(frame: slot.thumbnail)
                .frame(height: 54)
                .overlay(alignment: .topTrailing) {
                    if slot.calling { Circle().fill(Palette.alert).frame(width: 8, height: 8).padding(3) }
                }
            if confirmRelease == slot.id {
                VStack(spacing: 6) {
                    DotText(text: "RELEASE?", color: Palette.alert, dot: 1.8)
                    HStack(spacing: 8) {
                        PillKey(label: "YES", width: 60) { model.releasePet(slot.id); confirmRelease = nil; onBack() }
                        PillKey(label: "NO", lit: false, width: 60) { confirmRelease = nil }
                    }
                }
            } else {
                HStack(spacing: 8) {
                    if slot.current {
                        DotText(text: "NOW", color: Palette.dim, dot: 1.8).frame(width: 72)
                    } else {
                        PillKey(label: "RAISE") { model.switchTo(slot.id); onBack() }
                    }
                    RoundKey(label: "X") { confirmRelease = slot.id }
                }
            }
        }
        .padding(6)
        .background(Palette.panel.opacity(slot.current ? 0.9 : 0.4), in: RoundedRectangle(cornerRadius: 8))
    }
}

/// Small static LCD thumbnail (no touch), reused by the switch screen.
struct LcdThumb: View {
    let frame: LcdFrame
    var body: some View {
        let cols = frame.width
        let rows: Int32 = 16
        Canvas { ctx, size in
            let cell = min(size.width / CGFloat(cols), size.height / CGFloat(rows))
            let ox = (size.width - cell * CGFloat(cols)) / 2
            for r in 0..<rows {
                for c in 0..<cols where frame.isOn(row: r, col: c) {
                    let rect = CGRect(x: ox + CGFloat(c) * cell, y: CGFloat(r) * cell, width: cell - 0.5, height: cell - 0.5)
                    ctx.fill(Path(rect), with: .color(Palette.dotOn))
                }
            }
        }
        .background(Palette.panel)
    }
}

// MARK: - Barcode pad

/// Digit entry for the barcode battle / Digi-Memories search (watch has no camera).
struct BarcodePad: View {
    let onSubmit: (String) -> Void
    let onCancel: () -> Void
    @State private var code = ""

    private let keys = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "OK"]

    var body: some View {
        VStack(spacing: 6) {
            Text(code.isEmpty ? "BARCODE" : code)
                .font(.system(size: 16, weight: .bold, design: .monospaced))
                .foregroundColor(code.isEmpty ? Palette.dotOff : Palette.dotOn)
                .lineLimit(1).minimumScaleFactor(0.6)
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 5), count: 3), spacing: 5) {
                ForEach(keys, id: \.self) { key in
                    Button { tap(key) } label: {
                        Text(key).font(.system(size: 16, design: .monospaced)).frame(maxWidth: .infinity, minHeight: 34)
                    }
                    .buttonStyle(.bordered)
                    .disabled(key == "OK" && code.count < 6)
                }
            }
            Button("CANCEL", action: onCancel).font(.system(size: 12, design: .monospaced)).buttonStyle(.plain).foregroundColor(Palette.dotOff)
        }
        .padding(.horizontal, 4)
    }

    private func tap(_ key: String) {
        switch key {
        case "⌫": if !code.isEmpty { code.removeLast() }
        case "OK": if code.count >= 6 { onSubmit(code) }
        default: if code.count < 13 { code += key }
        }
    }
}
