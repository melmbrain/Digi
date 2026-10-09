import SwiftUI
import WatchKit

/// Homage to the classic Pendulum "speed up C" trick (same as Wear OS): the octagonal back plate with 4 case screws +
/// the battery-door screw → tap each screw out → the board → rub the gap between the two gold pads until it is covered
/// in graphite → shorted, speed hack on. Rubbing a shorted gap again cleans it off.
struct BackCover: View {
    let shorted: Bool
    let onShorted: (Bool) -> Void

    @State private var screws = (1 << 5) - 1
    @State private var graphite: UInt32 = 0
    @State private var isShorted = false
    @State private var erasing = false
    @State private var flippedAt = Date.distantPast
    @State private var started = false

    private static let cols = 40, rows = 26, chamfer = 5
    private static let screwPos = [(5, 5), (34, 5), (5, 20), (34, 20), (20, 19)]
    private static let gapX = 16, gapY = 19, gapW = 5, gapH = 4
    private static let full: UInt32 = (1 << 20) - 1

    var body: some View {
        let open = screws == 0
        VStack(spacing: 6) {
            DotText(text: !open ? "BACK COVER" : (isShorted ? "C SHORTED!" : "PENCIL THE GAP"),
                    color: isShorted ? Palette.dotOn : Palette.dim, dot: 1.5)
            GeometryReader { geo in
                let cell = geo.size.width / CGFloat(Self.cols)
                Canvas { ctx, _ in
                    let px = open ? board() : backPlate()
                    for y in 0..<Self.rows {
                        for x in 0..<Self.cols {
                            if let c = px[y][x] {
                                ctx.fill(Path(CGRect(x: CGFloat(x) * cell, y: CGFloat(y) * cell, width: cell, height: cell)), with: .color(c))
                            }
                        }
                    }
                }
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { g in
                            let cx = Int(g.location.x / cell), cy = Int(g.location.y / cell)
                            if !open {
                                // Screws come out on touch
                                for (i, (sx, sy)) in Self.screwPos.enumerated() where screws & (1 << i) != 0 {
                                    if abs(cx - sx) <= 3 && abs(cy - sy) <= 3 {
                                        screws &= ~(1 << i)
                                        WKHaptic.click()
                                    }
                                }
                                return
                            }
                            if Date().timeIntervalSince(flippedAt) < 1.5 { return }
                            if !started { started = true; erasing = isShorted }
                            rub(cx - Self.gapX, cy - Self.gapY)
                        }
                        .onEnded { _ in
                            guard open, started else { return }
                            started = false
                            let cover = Double(graphite.nonzeroBitCount) / Double(Self.gapW * Self.gapH)
                            let now = erasing ? cover >= 0.3 : cover >= 0.7
                            if now != isShorted {
                                isShorted = now
                                graphite = now ? Self.full : 0
                                flippedAt = Date()
                                WKHaptic.success()
                                onShorted(now)
                            }
                        }
                )
            }
            .aspectRatio(CGFloat(Self.cols) / CGFloat(Self.rows), contentMode: .fit)
        }
        .onAppear {
            isShorted = shorted
            graphite = shorted ? Self.full : 0
        }
    }

    private func rub(_ cx: Int, _ cy: Int) {
        for dy in -1...1 {
            for dx in -1...1 {
                let x = cx + dx, y = cy + dy
                guard x >= 0, x < Self.gapW, y >= 0, y < Self.gapH else { continue }
                let bit = UInt32(1) << UInt32(y * Self.gapW + x)
                graphite = erasing ? graphite & ~bit : graphite | bit
            }
        }
    }

    // MARK: Pixel art (same drawing as Wear OS)

    private typealias Pixels = [[Color?]]
    private static func hex(_ v: UInt32) -> Color {
        Color(red: Double(v >> 16 & 0xFF) / 255, green: Double(v >> 8 & 0xFF) / 255, blue: Double(v & 0xFF) / 255)
    }
    private static let plastic = hex(0x6F9A5E), plasticLight = hex(0x7FAC6C), plasticEdge = hex(0x2F4A28), print = hex(0x557A49)
    private static let screw = hex(0xB4BEA6), screwEdge = hex(0x59654F), slot = hex(0x2E3529), hole = hex(0x14190F)
    private static let boardC = hex(0x238A43), trace = hex(0x55B86C), capBody = hex(0x16191B), capStripe = hex(0x5B6168)
    private static let resistor = hex(0xC9A46A), bandRed = hex(0xB8402F), bandBlack = hex(0x2A2A2A), wire = hex(0xD8343A)
    private static let silver = hex(0xBFC6CC), silverDark = hex(0x7F878E), gold = hex(0xD9B45A), goldDark = hex(0x9C7A2E)
    private static let lead = hex(0x55595F)

    private static func inCase(_ x: Int, _ y: Int) -> Bool {
        x >= 0 && x < cols && y >= 0 && y < rows &&
            x + y >= chamfer && (cols - 1 - x) + y >= chamfer &&
            x + (rows - 1 - y) >= chamfer && (cols - 1 - x) + (rows - 1 - y) >= chamfer
    }

    private func blank() -> Pixels { Array(repeating: Array(repeating: nil, count: Self.cols), count: Self.rows) }

    private func set(_ px: inout Pixels, _ x: Int, _ y: Int, _ c: Color) {
        if y >= 0 && y < Self.rows && x >= 0 && x < Self.cols { px[y][x] = c }
    }

    private func rect(_ px: inout Pixels, _ x0: Int, _ y0: Int, _ x1: Int, _ y1: Int, _ c: Color) {
        for y in y0...y1 { for x in x0...x1 { set(&px, x, y, c) } }
    }

    private func caseShape(_ px: inout Pixels, fill: Color, edge: Color) {
        for y in 0..<Self.rows {
            for x in 0..<Self.cols where Self.inCase(x, y) {
                let border = !Self.inCase(x - 1, y) || !Self.inCase(x + 1, y) || !Self.inCase(x, y - 1) || !Self.inCase(x, y + 1)
                set(&px, x, y, border ? edge : fill)
            }
        }
    }

    private func drawScrew(_ px: inout Pixels, _ cx: Int, _ cy: Int, present: Bool) {
        if !present {
            for d in -1...1 { set(&px, cx + d, cy, Self.hole); set(&px, cx, cy + d, Self.hole) }
            return
        }
        for dy in -2...2 {
            for dx in -2...2 {
                if abs(dx) == 2 && abs(dy) == 2 { continue }
                let ring = abs(dx) == 2 || abs(dy) == 2
                let cross = (dx == 0 && abs(dy) <= 1) || (dy == 0 && abs(dx) <= 1)
                set(&px, cx + dx, cy + dy, ring ? Self.screwEdge : (cross ? Self.slot : Self.screw))
            }
        }
    }

    private func backPlate() -> Pixels {
        var px = blank()
        caseShape(&px, fill: Self.plastic, edge: Self.plasticEdge)
        rect(&px, 13, 3, 27, 22, Self.plasticLight)
        for x in 13...27 { set(&px, x, 3, Self.plasticEdge); set(&px, x, 22, Self.plasticEdge); set(&px, x, 16, Self.plasticEdge) }
        for y in 3...22 { set(&px, 13, y, Self.plasticEdge); set(&px, 27, y, Self.plasticEdge) }
        for row in [5, 7, 9] { for x in 15...25 where (x + row) % 3 != 0 { set(&px, x, row, Self.print) } }
        for x in 15...22 where x % 2 == 0 { set(&px, x, 13, Self.print) }
        for (i, (sx, sy)) in Self.screwPos.enumerated() { drawScrew(&px, sx, sy, present: screws & (1 << i) != 0) }
        return px
    }

    private func board() -> Pixels {
        var px = blank()
        caseShape(&px, fill: Self.boardC, edge: Self.plasticEdge)
        for x in 10...33 { set(&px, x, 15, Self.trace) }
        for y in 3...15 { set(&px, 24, y, Self.trace) }
        for y in 15...21 { set(&px, 33, y, Self.trace) }
        for x in 5...11 { set(&px, x, 17, Self.trace) }
        for y in 17...22 { set(&px, 11, y, Self.trace) }
        rect(&px, 6, 4, 9, 13, Self.capBody)
        rect(&px, 6, 4, 9, 4, Self.silver)
        for y in 5...13 { set(&px, 9, y, Self.capStripe) }
        for ry in [5, 11] {
            rect(&px, 3, ry, 4, ry + 3, Self.resistor)
            rect(&px, 3, ry + 1, 4, ry + 1, Self.bandRed)
            rect(&px, 3, ry + 2, 4, ry + 2, Self.bandBlack)
        }
        for (x, y) in [(14, 6), (15, 5), (16, 4), (17, 4), (18, 4), (19, 5), (20, 6), (20, 7)] { set(&px, x, y, Self.wire) }
        rect(&px, 14, 8, 20, 11, Self.silver)
        set(&px, 15, 9, Self.silverDark); set(&px, 19, 9, Self.silverDark)
        for y in 12...17 { set(&px, 19, y, Self.silver); set(&px, 20, y, Self.silverDark) }
        rect(&px, 27, 4, 31, 5, Self.silver)
        rect(&px, 30, 6, 31, 16, Self.silver)
        set(&px, 25, 3, Self.silver); set(&px, 34, 20, Self.silver); set(&px, 4, 20, Self.silver)
        rect(&px, 13, 19, 16, 22, Self.gold)
        set(&px, 14, 20, Self.goldDark); set(&px, 15, 21, Self.goldDark)
        for y in 18...23 {
            for x in 19...24 {
                let dx = Double(x) - 21.5, dy = Double(y) - 20.5
                let d = dx * dx + dy * dy
                if d <= 7.5 { set(&px, x, y, d <= 1.5 ? Self.goldDark : Self.gold) }
            }
        }
        for y in 0..<Self.gapH {
            for x in 0..<Self.gapW where graphite & (UInt32(1) << UInt32(y * Self.gapW + x)) != 0 {
                set(&px, Self.gapX + x, Self.gapY + y, Self.lead)
            }
        }
        return px
    }
}

/// Small haptic helpers for the back cover
enum WKHaptic {
    static func click() { WKInterfaceDevice.current().play(.click) }
    static func success() { WKInterfaceDevice.current().play(.success) }
}
