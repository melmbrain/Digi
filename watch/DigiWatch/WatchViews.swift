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
                Text("SETTINGS").font(.system(size: 15, weight: .bold, design: .monospaced)).foregroundColor(Palette.dotOn)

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

                Button(action: onBack) { Image(systemName: "arrow.uturn.backward") }
                    .buttonStyle(.bordered).frame(width: 56, height: 30)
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
        VStack(spacing: 2) {
            Text(label).font(.system(size: 11, design: .monospaced)).foregroundColor(Palette.dotOff)
            Button(action: act) {
                Text(on ? "ON" : "OFF")
                    .font(.system(size: 14, weight: .bold, design: .monospaced))
                    .foregroundColor(on ? Palette.dotOn : Palette.dotOff)
                    .frame(width: 70, height: 30)
                    .overlay(Capsule().stroke(on ? Palette.dotOn : Palette.dotOff, lineWidth: 2))
            }
            .buttonStyle(.plain)
        }
    }

    private func stepper(_ label: String, value: String, _ act: @escaping (Int) -> Void) -> some View {
        VStack(spacing: 2) {
            Text(label).font(.system(size: 11, design: .monospaced)).foregroundColor(Palette.dotOff)
            HStack(spacing: 10) {
                Button("−") { act(-1) }.buttonStyle(.bordered)
                Text(value).font(.system(size: 14, weight: .bold, design: .monospaced)).foregroundColor(Palette.dotOn).frame(minWidth: 48)
                Button("+") { act(1) }.buttonStyle(.bordered)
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
                Text("SWITCH").font(.system(size: 15, weight: .bold, design: .monospaced)).foregroundColor(Palette.dotOn)
                ForEach(model.slots, id: \.id) { slot in
                    petRow(slot)
                }
                if model.canAddPet {
                    Button { model.addPet(); onBack() } label: {
                        Label("NEW EGG", systemImage: "plus").font(.system(size: 13, design: .monospaced))
                    }.buttonStyle(.bordered)
                }
                Button(action: onBack) { Image(systemName: "arrow.uturn.backward") }
                    .buttonStyle(.bordered).frame(width: 56, height: 30)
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
                HStack(spacing: 8) {
                    Text("RELEASE?").font(.system(size: 11, weight: .bold, design: .monospaced)).foregroundColor(Palette.alert)
                    Button("YES") { model.releasePet(slot.id); confirmRelease = nil; onBack() }.buttonStyle(.bordered)
                    Button("NO") { confirmRelease = nil }.buttonStyle(.bordered)
                }
            } else {
                HStack(spacing: 8) {
                    if !slot.current {
                        Button("RAISE") { model.switchTo(slot.id); onBack() }.buttonStyle(.borderedProminent)
                    } else {
                        Text("CURRENT").font(.system(size: 11, design: .monospaced)).foregroundColor(Palette.dotOn)
                    }
                    Button { confirmRelease = slot.id } label: { Image(systemName: "xmark") }.buttonStyle(.bordered)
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
