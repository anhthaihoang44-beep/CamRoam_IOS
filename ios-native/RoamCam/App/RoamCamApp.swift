import SwiftUI
import UIKit

@main
struct RoamCamApp: App {
    @StateObject private var store = AppStore()
    @StateObject private var locationService = LocationCompassService()

    init() {
        let tabAppearance = UITabBarAppearance()
        tabAppearance.configureWithOpaqueBackground()
        tabAppearance.backgroundColor = UIColor(red: 16 / 255.0, green: 25 / 255.0, blue: 43 / 255.0, alpha: 1.0)
        UITabBar.appearance().standardAppearance = tabAppearance
        UITabBar.appearance().scrollEdgeAppearance = tabAppearance

        let navAppearance = UINavigationBarAppearance()
        navAppearance.configureWithOpaqueBackground()
        navAppearance.backgroundColor = UIColor(red: 8 / 255.0, green: 13 / 255.0, blue: 26 / 255.0, alpha: 1.0)
        navAppearance.titleTextAttributes = [.foregroundColor: UIColor.white]
        UINavigationBar.appearance().standardAppearance = navAppearance
        UINavigationBar.appearance().scrollEdgeAppearance = navAppearance
    }

    var body: some Scene {
        WindowGroup {
            MainTabView()
                .environmentObject(store)
                .environmentObject(locationService)
                .preferredColorScheme(.dark)
        }
    }
}

struct MainTabView: View {
    @EnvironmentObject private var store: AppStore

    var body: some View {
        let strings = store.strings
        TabView {
            LiveView()
                .tabItem {
                    Label(strings.tabLive, systemImage: "video.fill")
                }

            RoamView()
                .tabItem {
                    Label(strings.tabRoam, systemImage: "safari.fill")
                }

            ToolsView()
                .tabItem {
                    Label(strings.tabTools, systemImage: "wrench.and.screwdriver.fill")
                }
        }
        .tint(AppColors.cyan)
    }
}
