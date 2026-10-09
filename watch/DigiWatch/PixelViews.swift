import SwiftUI

/// Text in the same 5×7 pixel font as Wear OS (rows come from the shared Kotlin DotFont).
struct DotText: View {
    @EnvironmentObject var model: GameModel
    let text: String
    var color: Color = Palette.dotOn
    var dot: CGFloat = 2

    var body: some View {
        let rows = model.dotRows(text)
        let cols = rows.first?.count ?? 0
        Canvas { ctx, _ in
            for (r, line) in rows.enumerated() {
                for (c, ch) in line.enumerated() where ch == "#" {
                    ctx.fill(Path(CGRect(x: CGFloat(c) * dot, y: CGFloat(r) * dot, width: dot, height: dot)), with: .color(color))
                }
            }
        }
        .frame(width: CGFloat(cols) * dot, height: CGFloat(rows.count) * dot)
    }
}

/// Pixel back arrow (Pixelarticons "undo", MIT, reduced to 9×8 like the Wear OS icon).
struct PixelBackIcon: View {
    var color: Color = Palette.dotOn
    var dot: CGFloat = 2

    private static let cells: [(Int, Int)] = [
        (0, 2), (1, 1), (2, 0), (2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6),
        (3, 1), (3, 7), (4, 2), (4, 7), (5, 7), (6, 7), (7, 4), (7, 5), (7, 6),
    ]

    var body: some View {
        Canvas { ctx, _ in
            for (r, c) in PixelBackIcon.cells {
                ctx.fill(Path(CGRect(x: CGFloat(c) * dot, y: CGFloat(r) * dot, width: dot, height: dot)), with: .color(color))
            }
        }
        .frame(width: 9 * dot, height: 8 * dot)
    }
}

/// Small dark key with the pixel back arrow (replaces the big system button so it doesn't cover the LCD).
struct BackKey: View {
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            PixelBackIcon(dot: 2)
                .frame(width: 44, height: 26)
                .background(Capsule().fill(Palette.panel))
        }
        .buttonStyle(.plain)
    }
}

/// Round dark key with pixel-font text (settings − / +, switch ×)
struct RoundKey: View {
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            DotText(text: label, dot: 2.2)
                .frame(width: 34, height: 34)
                .background(Circle().fill(Palette.panel))
        }
        .buttonStyle(.plain)
    }
}

/// Outlined pill with pixel-font text (ON/OFF toggles, RAISE, NEW EGG)
struct PillKey: View {
    let label: String
    var lit: Bool = true
    var width: CGFloat = 72
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            DotText(text: label, color: lit ? Palette.dotOn : Palette.dim, dot: 2)
                .frame(width: width, height: 30)
                .background(Capsule().fill(Palette.panel))
                .overlay(Capsule().stroke(lit ? Palette.dotOn : Palette.dim, lineWidth: 2))
        }
        .buttonStyle(.plain)
    }
}

/// Speed hack C key: time flies while it is held down (lit while pressed)
struct HackKey: View {
    let onHold: (Bool) -> Void
    @State private var held = false
    var body: some View {
        DotText(text: "C", color: held ? Palette.panel : Palette.dotOn, dot: 2)
            .frame(width: 44, height: 26)
            .background(Capsule().fill(held ? Palette.dotOn : Palette.panel))
            .overlay(Capsule().stroke(Palette.dotOn, lineWidth: 2))
            .onLongPressGesture(minimumDuration: 60, maximumDistance: 40, pressing: { down in
                held = down
                onHold(down)
            }, perform: {})
    }
}
