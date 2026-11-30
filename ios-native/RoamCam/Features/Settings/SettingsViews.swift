import SwiftUI

struct SettingsView: View {
    @EnvironmentObject private var store: AppStore
    @State private var showCredits = false

    var body: some View {
        let strings = store.strings
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                sectionHeader(strings.preferences)

                tile(icon: "globe", color: AppColors.cyan, title: strings.language) {
                    Picker("", selection: Binding(
                        get: { store.language },
                        set: { store.setLanguage($0) }
                    )) {
                        ForEach(AppLanguage.allCases) { lang in
                            Text(lang.displayName).tag(lang)
                        }
                    }
                    .pickerStyle(.menu)
                    .tint(AppColors.cyan)
                }

                tile(icon: "ruler.fill", color: AppColors.emerald, title: strings.distanceUnit) {
                    HStack(spacing: 8) {
                        Text(store.useMiles ? strings.miles : strings.kilometers)
                            .font(.system(size: 13))
                            .foregroundColor(AppColors.textSecondary)
                        Toggle("", isOn: Binding(
                            get: { store.useMiles },
                            set: { store.setUseMiles($0) }
                        ))
                        .labelsHidden()
                        .tint(AppColors.cyan)
                    }
                }

                sectionHeader(strings.about)
                    .padding(.top, 12)

                NavigationLink {
                    PrivacyView()
                } label: {
                    tile(icon: "hand.raised.fill", color: AppColors.purpleGlow, title: strings.privacyPolicy) {
                        Image(systemName: "chevron.right")
                            .font(.system(size: 13))
                            .foregroundColor(AppColors.textMuted)
                    }
                }
                .buttonStyle(.plain)

                tile(icon: "info.circle.fill", color: AppColors.hotOrange, title: strings.version) {
                    Text("1.0.0")
                        .font(.system(size: 13))
                        .foregroundColor(AppColors.textMuted)
                }

                Button {
                    showCredits = true
                } label: {
                    tile(icon: "creditcard.fill", color: AppColors.textSecondary, title: strings.imageCredits) {
                        Image(systemName: "chevron.right")
                            .font(.system(size: 13))
                            .foregroundColor(AppColors.textMuted)
                    }
                }
                .buttonStyle(.plain)
            }
            .padding(16)
        }
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.settingsTitle)
        .navigationBarTitleDisplayMode(.inline)
        .alert(strings.imageCredits, isPresented: $showCredits) {
            Button(strings.close, role: .cancel) {}
        } message: {
            Text(strings.creditsBody)
        }
    }

    private func sectionHeader(_ text: String) -> some View {
        Text(text.uppercased())
            .font(.system(size: 11, weight: .bold))
            .tracking(1.2)
            .foregroundColor(AppColors.cyan)
            .padding(.leading, 4)
            .padding(.bottom, 4)
    }

    private func tile<Trailing: View>(
        icon: String,
        color: Color,
        title: String,
        @ViewBuilder trailing: () -> Trailing
    ) -> some View {
        HStack(spacing: 14) {
            RoundedRectangle(cornerRadius: 10)
                .fill(color.opacity(0.16))
                .frame(width: 36, height: 36)
                .overlay(Image(systemName: icon).foregroundColor(color).font(.system(size: 16)))
            Text(title)
                .font(.system(size: 14))
                .foregroundColor(AppColors.textPrimary)
            Spacer()
            trailing()
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(AppColors.surfaceCard)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(AppColors.borderSubtle, lineWidth: 1))
    }
}

struct PrivacyView: View {
    @EnvironmentObject private var store: AppStore

    var body: some View {
        let strings = store.strings
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                VStack(alignment: .leading, spacing: 4) {
                    Text("RoamCam \(strings.privacyPolicy)")
                        .font(.system(size: 22, weight: .bold))
                        .foregroundColor(AppColors.textPrimary)
                    Text("Last updated: November 2026")
                        .font(.system(size: 13))
                        .foregroundColor(AppColors.textMuted)
                }

                ForEach(strings.privacySections, id: \.0) { section in
                    VStack(alignment: .leading, spacing: 6) {
                        Text(section.0)
                            .font(.system(size: 15, weight: .bold))
                            .foregroundColor(AppColors.cyan)
                        Text(section.1)
                            .font(.system(size: 13.5))
                            .foregroundColor(AppColors.textSecondary)
                            .lineSpacing(4)
                    }
                }
            }
            .padding(20)
        }
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.privacyPolicy)
        .navigationBarTitleDisplayMode(.inline)
    }
}
