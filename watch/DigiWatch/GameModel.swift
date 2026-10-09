import CoreMotion
import DigiCore
import Foundation
import WatchKit
import WidgetKit

/// Owns the shared game core and turns its screen/cues into SwiftUI state and haptics.
final class GameModel: ObservableObject {
    @Published private(set) var screen: Screen
    @Published var gridOpen = false
    @Published var settingsOpen = false
    @Published var switchOpen = false

    private let game: WatchGame
    private var device: Digivice { game.device }
    private var lastSave = Date()
    private let sound = SoundFx()
    private let pedometer = CMPedometer()
    private var pedometerStart: Date?

    /// Save lives in the App Group so the watch-face complication can read it (falls back to Documents)
    private static let appGroup = "group.com.melmbrain.digi"
    private static var documentsSave: URL {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0].appendingPathComponent("save.json")
    }
    private static var saveURL: URL {
        guard let dir = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: appGroup) else { return documentsSave }
        let url = dir.appendingPathComponent("save.json")
        // One-time move of an older save from Documents
        if !FileManager.default.fileExists(atPath: url.path), FileManager.default.fileExists(atPath: documentsSave.path) {
            try? FileManager.default.copyItem(at: documentsSave, to: url)
        }
        return url
    }

    init() {
        let bundle = Bundle.main
        func text(_ name: String, _ ext: String) -> String {
            (try? String(contentsOf: bundle.url(forResource: name, withExtension: ext)!, encoding: .utf8)) ?? ""
        }
        let sprites = (try? Data(contentsOf: bundle.url(forResource: "sprites", withExtension: "bin")!)) ?? Data()
        let saved = try? String(contentsOf: GameModel.saveURL, encoding: .utf8)
        game = WatchGame(
            speciesJson: text("species", "json"),
            sprites: sprites,
            systemSpritesJson: text("system_sprites", "json"),
            saveJson: saved,
            nowMillis: GameModel.now()
        )
        screen = game.device.screen
    }

    static func now() -> Int64 { Int64(Date().timeIntervalSince1970 * 1000) }

    /// Called every 100 ms: advance game time and animations
    func tick() {
        if device.tick(nowMillis: GameModel.now()) { screen = device.screen }
        playCues()
        if Date().timeIntervalSince(lastSave) > 30 { save() }
    }

    func save() {
        try? game.saveJson().write(to: GameModel.saveURL, atomically: true, encoding: .utf8)
        lastSave = Date()
    }

    private func after() {
        screen = device.screen
        playCues()
        save()
    }

    // ── Input (same rules as the Wear OS app) ──

    /// Tap on LCD cell (row, col): mash phase = tap, home = open menu, pictures = pick, elsewhere = confirm (B)
    func tapLcd(row: Int32, col: Int32) {
        let now = GameModel.now()
        if screen.prompt == Prompt.tap {
            device.shake(nowMillis: now)
        } else if screen.idle {
            gridOpen = true
            return
        } else if let zone = screen.lcd.zoneAt(row: row, col: col) {
            device.choose(choice: zone.choice, nowMillis: now)
        } else if !screen.lcd.zones.isEmpty {
            return
        } else {
            device.press(button: DigiCore.Button.b, nowMillis: now)
        }
        after()
    }

    /// Crown step = A (next item), like the original button
    func crownStep() {
        device.press(button: DigiCore.Button.a, nowMillis: GameModel.now())
        after()
    }

    /// Speed hack C key: time flies while held (home screen, after the back-cover trick)
    func holdSpeedHack(_ down: Bool) {
        device.holdSpeedHack(down: down, nowMillis: GameModel.now())
        after()
    }

    func back() {
        device.back(nowMillis: GameModel.now())
        after()
    }

    func selectMenu(_ index: Int32) {
        gridOpen = false
        device.selectMenu(index: index, nowMillis: GameModel.now())
        after()
    }

    func submitBarcode(_ code: String) {
        device.submitBarcode(code: code, nowMillis: GameModel.now())
        after()
    }

    func cancelPrompt() {
        device.back(nowMillis: GameModel.now())
        after()
    }

    /// Pixel-font rows for DotText (cached: titles repeat every frame)
    private var dotCache: [String: [String]] = [:]
    func dotRows(_ text: String) -> [String] {
        if let rows = dotCache[text] { return rows }
        let rows = game.dotRows(text: text)
        dotCache[text] = rows
        return rows
    }

    // ── Pet switching ──

    var slots: [SlotSummary] { device.slots() }
    var canAddPet: Bool { Int(device.save.pets.count) < Int(SaveGame.companion.MAX_PETS) }

    func switchTo(_ id: String) {
        device.switchTo(id: id, nowMillis: GameModel.now())
        after()
    }

    func addPet() {
        _ = device.addPet(nowMillis: GameModel.now())
        after()
    }

    func releasePet(_ id: String) {
        device.releasePet(id: id, nowMillis: GameModel.now())
        after()
    }

    // ── Settings (saved immediately) ──

    var settings: Settings { device.save.settings }

    func applySetting(_ change: (Settings) -> Void) {
        change(device.save.settings)
        save()
        objectWillChange.send()
    }

    // ── Pedometer (mileage + random encounters) ──

    /// App came to the foreground: count steps taken since we last looked, then keep counting live.
    func startPedometer() {
        guard CMPedometer.isStepCountingAvailable() else { return }
        let since = pedometerStart ?? Calendar.current.startOfDay(for: Date())
        pedometer.queryPedometerData(from: since, to: Date()) { [weak self] data, _ in
            guard let self, let steps = data?.numberOfSteps else { return }
            DispatchQueue.main.async { self.addSteps(steps.int64Value) }
        }
        pedometer.startUpdates(from: Date()) { [weak self] data, _ in
            guard let self, let steps = data?.numberOfSteps else { return }
            DispatchQueue.main.async {
                self.addSteps(steps.int64Value)
                self.pedometer.stopUpdates()
                self.startPedometer()
            }
        }
        pedometerStart = Date()
    }

    func stopPedometer() {
        pedometer.stopUpdates()
    }

    private func addSteps(_ steps: Int64) {
        guard steps > 0 else { return }
        device.addSteps(steps: steps, nowMillis: GameModel.now())
        screen = device.screen
    }

    // ── Notifications (calls while the app is closed) ──

    func scheduleAlert() {
        save()
        WidgetCenter.shared.reloadAllTimelines() // complications show the latest state
        AlertScheduler.schedule(nextMillis: game.nextAlertMillis(nowMillis: GameModel.now()), lines: device.alertLines(), enabled: settings.alarms)
    }

    func cancelAlert() { AlertScheduler.cancel() }

    // ── Haptics ──

    private func playCues() {
        let cues = game.drainCueNames()
        guard !cues.isEmpty else { return }
        if settings.haptics {
            let haptic: WKHapticType
            if cues.contains(where: { ["ALARM", "DEATH", "DYING"].contains($0) }) {
                haptic = .notification
            } else if cues.contains(where: { ["EVOLUTION", "JOGRESS", "HATCH", "HAPPY"].contains($0) }) {
                haptic = .success
            } else if cues.contains(where: { ["REFUSE", "ANGRY"].contains($0) }) {
                haptic = .failure
            } else if cues.contains(where: { ["ATTACK", "HIT", "BATTLE"].contains($0) }) {
                haptic = .directionUp
            } else {
                haptic = .click
            }
            WKInterfaceDevice.current().play(haptic)
        }
        if settings.sound, let top = game.topCue(names: cues) {
            let tone = game.toneFor(cueName: top).map { Int(truncating: $0) }
            sound.play(tone)
        }
    }
}
