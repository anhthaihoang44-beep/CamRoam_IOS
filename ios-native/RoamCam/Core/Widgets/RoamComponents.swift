import SwiftUI

struct GlassCard<Content: View>: View {
    var cornerRadius: CGFloat = 22
    var padding: CGFloat = 16
    var backgroundColor: Color = AppColors.surfaceCard
    var borderColor: Color = AppColors.borderSubtle
    @ViewBuilder let content: () -> Content

    var body: some View {
        content()
            .padding(padding)
            .background(backgroundColor)
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .stroke(borderColor, lineWidth: 1)
            )
            .shadow(color: .black.opacity(0.3), radius: 12, x: 0, y: 6)
    }
}

struct LiveBadge: View {
    var compact: Bool = false
    var fontSize: CGFloat = 11
    @State private var pulsing = false

    var body: some View {
        HStack(spacing: 4) {
            Circle()
                .fill(Color.white.opacity(pulsing ? 1.0 : 0.45))
                .frame(width: 6, height: 6)
            Text("LIVE")
                .font(.system(size: fontSize, weight: .heavy))
                .tracking(0.8)
                .foregroundColor(.white)
        }
        .padding(.horizontal, compact ? 7 : 9)
        .padding(.vertical, compact ? 3 : 4)
        .background(AppColors.liveRed.opacity(pulsing ? 1.0 : 0.85))
        .clipShape(Capsule())
        .shadow(color: AppColors.liveRed.opacity(pulsing ? 0.55 : 0.25), radius: 6)
        .onAppear {
            withAnimation(.easeInOut(duration: 1.1).repeatForever(autoreverses: true)) {
                pulsing = true
            }
        }
    }
}

struct HotBadge: View {
    var fontSize: CGFloat = 10

    var body: some View {
        HStack(spacing: 3) {
            Text("🔥")
                .font(.system(size: fontSize))
            Text("HOT")
                .font(.system(size: fontSize, weight: .heavy))
                .tracking(0.5)
                .foregroundColor(.white)
        }
        .padding(.horizontal, 7)
        .padding(.vertical, 3)
        .background(AppColors.hotBadgeGradient)
        .clipShape(Capsule())
    }
}

struct SkeletonBox: View {
    var height: CGFloat = 160
    var cornerRadius: CGFloat = 20
    @State private var pulse = false

    var body: some View {
        RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
            .fill(
                LinearGradient(
                    colors: [AppColors.surfaceCard, AppColors.surfaceLight],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
            )
            .frame(height: height)
            .opacity(pulse ? 0.75 : 0.35)
            .onAppear {
                withAnimation(.easeInOut(duration: 0.9).repeatForever(autoreverses: true)) {
                    pulse = true
                }
            }
    }
}

struct CategoryChipsView: View {
    let categories: [String]
    let selectedCategory: String
    let onSelect: (String) -> Void

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(categories, id: \.self) { cat in
                    let isSelected = cat.caseInsensitiveCompare(selectedCategory) == .orderedSame
                    Button {
                        onSelect(cat)
                    } label: {
                        HStack(spacing: 6) {
                            Image(systemName: iconName(for: cat))
                                .font(.system(size: 13, weight: .semibold))
                            Text(cat)
                                .font(.system(size: 12.5, weight: isSelected ? .bold : .medium))
                        }
                        .foregroundColor(isSelected ? .black : AppColors.textPrimary)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .background(isSelected ? AppColors.cyan : AppColors.surfaceCard)
                        .clipShape(Capsule())
                        .overlay(
                            Capsule()
                                .stroke(isSelected ? AppColors.cyan : AppColors.borderSubtle, lineWidth: 1)
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
        }
    }

    private func iconName(for cat: String) -> String {
        switch cat.lowercased() {
        case "all": return "sparkles"
        case "skyline": return "building.2.fill"
        case "beach": return "beach.umbrella.fill"
        case "traffic": return "car.2.fill"
        case "nature": return "tree.fill"
        case "historic": return "building.columns.fill"
        case "mountain": return "mountain.2.fill"
        default: return "video.fill"
        }
    }
}
