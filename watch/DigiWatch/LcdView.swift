import DigiCore
import SwiftUI

/// Pixel LCD: 32×16 cells plus one margin row above and below (same layout as Wear OS); taps report the cell.
struct LcdView: View {
    let frame: LcdFrame
    let onTap: (Int32, Int32) -> Void

    private static let margin: Int32 = 1
    private static let rows: Int32 = 16 + 2 * margin

    var body: some View {
        let cols = frame.width
        GeometryReader { geo in
            let cell = min(geo.size.width / CGFloat(cols), geo.size.height / CGFloat(LcdView.rows))
            let left = (geo.size.width - cell * CGFloat(cols)) / 2
            let top = (geo.size.height - cell * CGFloat(LcdView.rows)) / 2
            Canvas { ctx, _ in
                let gap = cell * 0.12
                for r in 0..<LcdView.rows {
                    for c in 0..<cols {
                        let on = frame.isOn(row: r - LcdView.margin, col: c)
                        let rect = CGRect(
                            x: left + CGFloat(c) * cell + gap / 2,
                            y: top + CGFloat(r) * cell + gap / 2,
                            width: cell - gap,
                            height: cell - gap
                        )
                        ctx.fill(Path(rect), with: .color(on ? Palette.dotOn : Palette.dotOff))
                    }
                }
            }
            .background(Palette.panel)
            .contentShape(Rectangle())
            .onTapGesture(coordinateSpace: .local) { p in
                let row = Int32(floor((p.y - top) / cell)) - LcdView.margin
                let col = Int32(floor((p.x - left) / cell))
                onTap(row, col)
            }
        }
        .aspectRatio(CGFloat(32) / CGFloat(LcdView.rows), contentMode: .fit)
    }
}
