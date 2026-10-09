import DigiCore
import Foundation
import WatchKit

/// Owns the shared game core and turns its screen/cues into SwiftUI state and haptics.
final class GameModel: ObservableObject {
    @Published private(set) var screen: Screen
    @Published var gridOpen = false

    private let game: WatchGame
    private var device: Digivice { game.device }
    private var lastSave = Date()

    private static var saveURL: URL {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0].appendingPathComponent("save.json")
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

    func back() {
        device.back(nowMillis: GameModel.now())
        after()
    }

    func selectMenu(_ index: Int32) {
        gridOpen = false
        device.selectMenu(index: index, nowMillis: GameModel.now())
        after()
    }

    // ── Haptics ──

    private func playCues() {
        let cues = game.drainCueNames()
        guard !cues.isEmpty else { return }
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
}
