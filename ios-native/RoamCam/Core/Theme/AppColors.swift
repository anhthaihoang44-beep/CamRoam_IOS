import SwiftUI

enum AppColors {
    // Backgrounds
    static let background = Color(hex: 0x080D1A)
    static let surface = Color(hex: 0x10192B)
    static let surfaceCard = Color(hex: 0x162238)
    static let surfaceLight = Color(hex: 0x1E2E4A)

    // Accents
    static let cyan = Color(hex: 0x00E5FF)
    static let emerald = Color(hex: 0x00F5D4)
    static let neonBlue = Color(hex: 0x2979FF)

    // Status & Badges
    static let liveRed = Color(hex: 0xFF1744)
    static let hotOrange = Color(hex: 0xFF6D00)
    static let purpleGlow = Color(hex: 0x7C4DFF)

    // Text
    static let textPrimary = Color(hex: 0xF0F6FC)
    static let textSecondary = Color(hex: 0x8B949E)
    static let textMuted = Color(hex: 0x586069)

    // Borders
    static let borderSubtle = Color.white.opacity(0.12)
    static let borderGlow = Color(hex: 0x00E5FF).opacity(0.30)

    static let heroGradient = LinearGradient(
        colors: [Color(hex: 0x0D1B2A), Color(hex: 0x1B263B)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    static let cyanGradient = LinearGradient(
        colors: [Color(hex: 0x00E5FF), Color(hex: 0x00B0FF)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    static let hotBadgeGradient = LinearGradient(
        colors: [Color(hex: 0xFF3D00), Color(hex: 0xFF9100)],
        startPoint: .leading,
        endPoint: .trailing
    )
}

extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }
}
