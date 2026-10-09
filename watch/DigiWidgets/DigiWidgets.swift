import DigiCore
import SwiftUI
import WidgetKit

/// Watch face complications (Apple Watch has no third-party watch faces): the current pet on the LCD, plus how many
/// pets are calling. Reads the app's save from the shared App Group and advances time in memory only.
@main
struct DigiWidgets: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "DigiPet", provider: PetProvider()) { entry in
            PetWidgetView(entry: entry)
                .containerBackground(.black, for: .widget)
        }
        .configurationDisplayName("Digi")
        .description("Your Digimon on the watch face.")
        .supportedFamilies([.accessoryRectangular, .accessoryCircular, .accessoryInline, .accessoryCorner])
    }
}

struct PetEntry: TimelineEntry {
    let date: Date
    let lcd: LcdFrame?
    let calling: Int
    let encounters: Int
}

struct PetProvider: TimelineProvider {
    func placeholder(in context: Context) -> PetEntry { PetEntry(date: Date(), lcd: nil, calling: 0, encounters: 0) }

    func getSnapshot(in context: Context, completion: @escaping (PetEntry) -> Void) { completion(load()) }

    func getTimeline(in context: Context, completion: @escaping (Timeline<PetEntry>) -> Void) {
        // The app also asks for a reload whenever it goes to the background
        completion(Timeline(entries: [load()], policy: .after(Date().addingTimeInterval(15 * 60))))
    }

    private func load() -> PetEntry {
        let now = Date()
        guard let game = SharedGame.load(nowMillis: Int64(now.timeIntervalSince1970 * 1000)) else {
            return PetEntry(date: now, lcd: nil, calling: 0, encounters: 0)
        }
        let slots = game.device.slots()
        let current = slots.first { $0.current }
        return PetEntry(
            date: now,
            lcd: current?.thumbnail,
            calling: slots.filter { $0.calling }.count,
            encounters: Int(game.device.screen.encounters)
        )
    }
}

/// Loads the game the same way the app does, from the App Group save (nil if no save yet)
enum SharedGame {
    static func load(nowMillis: Int64) -> WatchGame? {
        let bundle = Bundle.main
        guard
            let speciesURL = bundle.url(forResource: "species", withExtension: "json"),
            let spritesURL = bundle.url(forResource: "sprites", withExtension: "bin"),
            let systemURL = bundle.url(forResource: "system_sprites", withExtension: "json"),
            let dir = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: "group.com.melmbrain.digi"),
            let save = try? String(contentsOf: dir.appendingPathComponent("save.json"), encoding: .utf8),
            let species = try? String(contentsOf: speciesURL, encoding: .utf8),
            let sprites = try? Data(contentsOf: spritesURL),
            let system = try? String(contentsOf: systemURL, encoding: .utf8)
        else { return nil }
        return WatchGame(speciesJson: species, sprites: sprites, systemSpritesJson: system, saveJson: save, nowMillis: nowMillis)
    }
}

struct PetWidgetView: View {
    @Environment(\.widgetFamily) private var family
    let entry: PetEntry

    private let lit = Color(red: 0xC6 / 255, green: 0xE3 / 255, blue: 0xA0 / 255)
    private let alert = Color(red: 1, green: 0xB4 / 255, blue: 0x54 / 255)

    var body: some View {
        switch family {
        case .accessoryInline:
            Text(statusText)
        case .accessoryCircular:
            ZStack {
                if let lcd = entry.lcd { Thumb(frame: lcd, color: lit, cols: 16..<32).padding(6) }
                if entry.calling > 0 { Circle().stroke(alert, lineWidth: 3) }
            }
        case .accessoryCorner:
            Text(entry.calling > 0 ? "!\(entry.calling)" : "Digi").widgetLabel(statusText)
        default:
            HStack(spacing: 6) {
                if let lcd = entry.lcd { Thumb(frame: lcd, color: lit, cols: 8..<24).frame(width: 52, height: 52) }
                VStack(alignment: .leading, spacing: 2) {
                    Text("Digi").font(.headline)
                    Text(entry.calling > 0 ? "\(entry.calling) calling" : "All good")
                        .foregroundColor(entry.calling > 0 ? alert : lit)
                    if entry.encounters > 0 { Text("WILD \(entry.encounters)").font(.caption2) }
                }
            }
        }
    }

    private var statusText: String { entry.calling > 0 ? "Digi: \(entry.calling) calling" : "Digi: all good" }
}

/// Lit dots of the LCD thumbnail (columns [cols] of the 32×16 frame)
struct Thumb: View {
    let frame: LcdFrame
    let color: Color
    let cols: Range<Int32>

    var body: some View {
        Canvas { ctx, size in
            let w = CGFloat(cols.count)
            let cell = min(size.width / w, size.height / 16)
            let ox = (size.width - cell * w) / 2
            let oy = (size.height - cell * 16) / 2
            for r in Int32(0)..<16 {
                for c in cols where frame.isOn(row: r, col: c) {
                    let rect = CGRect(x: ox + CGFloat(c - cols.lowerBound) * cell, y: oy + CGFloat(r) * cell, width: cell, height: cell)
                    ctx.fill(Path(rect), with: .color(color))
                }
            }
        }
    }
}
