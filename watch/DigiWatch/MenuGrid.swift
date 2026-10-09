import SwiftUI
import UIKit

/// 3×3 menu: the original menu icons + settings + switch + back (same order as Wear OS).
/// Settings and pet switching come later on Apple Watch.
struct MenuGrid: View {
    let attention: Bool
    let onSelect: (Int32) -> Void
    let onBack: () -> Void

    private static let icons: [String?] = ["menu1", "menu2", "menu3", "menu4", "menu5", nil, "menu7", nil, nil]
    private static let symbols: [Int: String] = [5: "gearshape.fill", 7: "arrow.left.arrow.right", 8: "arrow.uturn.backward"]

    var body: some View {
        Grid(horizontalSpacing: 8, verticalSpacing: 8) {
            ForEach(0..<3) { row in
                GridRow {
                    ForEach(0..<3) { col in
                        cell(row * 3 + col)
                    }
                }
            }
        }
    }

    @ViewBuilder
    private func cell(_ i: Int) -> some View {
        Button {
            if i == 8 { onBack() } else if i == 5 || i == 7 { /* coming soon on Apple Watch */ } else { onSelect(Int32(i)) }
        } label: {
            ZStack {
                Circle().fill(Palette.panel)
                if let name = MenuGrid.icons[i], let img = UIImage(named: name) {
                    Image(uiImage: img.withRenderingMode(.alwaysTemplate))
                        .resizable()
                        .interpolation(.none)
                        .frame(width: 26, height: 26)
                        .foregroundColor(Palette.dotOn)
                } else if let symbol = MenuGrid.symbols[i] {
                    Image(systemName: symbol)
                        .foregroundColor(i == 7 && attention ? Palette.alert : Palette.dotOn)
                }
            }
            .frame(width: 44, height: 44)
        }
        .buttonStyle(.plain)
    }
}
