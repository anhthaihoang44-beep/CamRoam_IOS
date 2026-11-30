import SwiftUI

struct RoamView: View {
    @EnvironmentObject private var store: AppStore
    @State private var showEarth3D = false
    @State private var showPassport = false
    @State private var selectedLandmark: Landmark?
    @State private var openDefaultPanorama = false

    var body: some View {
        let strings = store.strings
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    bigFeatureCard(
                        colors: [Color(hex: 0x0D2137), Color(hex: 0x1A3A55)],
                        systemImage: "view.3d",
                        accent: AppColors.cyan,
                        badge: "360°",
                        title: strings.streetView,
                        subtitle: strings.streetViewSub,
                        button: strings.exploreMap
                    ) {
                        openDefaultPanorama = true
                    }

                    bigFeatureCard(
                        colors: [Color(hex: 0x0A1F3D), Color(hex: 0x152E50)],
                        systemImage: "globe.asia.australia.fill",
                        accent: AppColors.emerald,
                        badge: "3D",
                        title: strings.earth3d,
                        subtitle: strings.earth3dSub,
                        button: strings.launchGlobe
                    ) {
                        showEarth3D = true
                    }

                    if let daily = store.dailyDiscovery {
                        Button {
                            selectedLandmark = daily
                        } label: {
                            GlassCard {
                                HStack(spacing: 14) {
                                    AsyncImage(url: URL(string: daily.thumbnailUrl)) { phase in
                                        if case .success(let img) = phase {
                                            img.resizable().scaledToFill()
                                        } else {
                                            AppColors.surfaceLight
                                        }
                                    }
                                    .frame(width: 80, height: 80)
                                    .clipShape(RoundedRectangle(cornerRadius: 14))

                                    VStack(alignment: .leading, spacing: 4) {
                                        Text(strings.dailyDiscovery)
                                            .font(.system(size: 10.5, weight: .bold))
                                            .foregroundColor(AppColors.emerald)
                                            .padding(.horizontal, 8)
                                            .padding(.vertical, 2)
                                            .background(AppColors.emerald.opacity(0.15))
                                            .clipShape(Capsule())
                                        Text(daily.name)
                                            .font(.system(size: 16, weight: .bold))
                                            .foregroundColor(AppColors.textPrimary)
                                        Text("\(daily.city), \(daily.country)")
                                            .font(.system(size: 12))
                                            .foregroundColor(AppColors.textSecondary)
                                    }
                                    Spacer()
                                    Image(systemName: "chevron.right")
                                        .font(.system(size: 13, weight: .semibold))
                                        .foregroundColor(AppColors.cyan)
                                }
                            }
                        }
                        .buttonStyle(.plain)
                    }

                    Button {
                        showPassport = true
                    } label: {
                        GlassCard(padding: 20) {
                            HStack(spacing: 16) {
                                RoundedRectangle(cornerRadius: 16)
                                    .fill(LinearGradient(colors: [AppColors.purpleGlow.opacity(0.85), AppColors.cyan.opacity(0.65)], startPoint: .topLeading, endPoint: .bottomTrailing))
                                    .frame(width: 54, height: 54)
                                    .overlay(Image(systemName: "book.closed.fill").font(.system(size: 24)).foregroundColor(.white))

                                VStack(alignment: .leading, spacing: 3) {
                                    Text(strings.landmarkPassport)
                                        .font(.system(size: 17, weight: .bold))
                                        .foregroundColor(AppColors.textPrimary)
                                    Text("\(store.stamps.count) \(strings.stampsCollectedSuffix)")
                                        .font(.system(size: 13))
                                        .foregroundColor(AppColors.textSecondary)
                                }
                                Spacer()
                                Image(systemName: "chevron.right")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundColor(AppColors.cyan)
                            }
                        }
                    }
                    .buttonStyle(.plain)
                }
                .padding(16)
            }
            .background(AppColors.background.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    HStack(spacing: 0) {
                        Text(strings.exploreRoam1).foregroundColor(AppColors.textPrimary)
                        Text(strings.exploreRoam2).foregroundColor(AppColors.emerald)
                    }
                    .font(.system(size: 22, weight: .heavy))
                }
            }
            .navigationDestination(isPresented: $openDefaultPanorama) {
                Panorama360View(initialLandmark: nil)
            }
            .navigationDestination(item: $selectedLandmark) { lm in
                Panorama360View(initialLandmark: lm)
            }
            .navigationDestination(isPresented: $showEarth3D) {
                Earth3DView()
            }
            .navigationDestination(isPresented: $showPassport) {
                PassportView()
            }
        }
    }

    private func bigFeatureCard(
        colors: [Color],
        systemImage: String,
        accent: Color,
        badge: String,
        title: String,
        subtitle: String,
        button: String,
        onTap: @escaping () -> Void
    ) -> some View {
        Button(action: onTap) {
            ZStack(alignment: .topTrailing) {
                Circle()
                    .fill(accent.opacity(0.08))
                    .frame(width: 140, height: 140)
                    .offset(x: 20, y: -20)

                HStack {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(badge)
                            .font(.system(size: 11, weight: .bold))
                            .foregroundColor(accent)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 3)
                            .background(accent.opacity(0.18))
                            .clipShape(Capsule())
                        Text(title)
                            .font(.system(size: 22, weight: .heavy))
                            .foregroundColor(AppColors.textPrimary)
                        Text(subtitle)
                            .font(.system(size: 12.5))
                            .foregroundColor(AppColors.textSecondary)
                        Text(button)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(.black)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(accent)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .padding(.top, 4)
                    }
                    Spacer()
                    Image(systemName: systemImage)
                        .font(.system(size: 54))
                        .foregroundColor(accent.opacity(0.75))
                }
                .padding(20)
            }
            .frame(height: 162)
            .background(LinearGradient(colors: colors, startPoint: .topLeading, endPoint: .bottomTrailing))
            .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).stroke(AppColors.borderSubtle, lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}

private struct GlobeCity: Identifiable {
    var id: String { name }
    let name: String
    let lat: Double
    let lng: Double
    let emoji: String
    let country: String
}

private let globeCities: [GlobeCity] = [
    GlobeCity(name: "Tokyo", lat: 35.6, lng: 139.7, emoji: "🗼", country: "Japan"),
    GlobeCity(name: "New York", lat: 40.7, lng: -74.0, emoji: "🗽", country: "United States"),
    GlobeCity(name: "Paris", lat: 48.8, lng: 2.3, emoji: "🥐", country: "France"),
    GlobeCity(name: "Sydney", lat: -33.9, lng: 151.2, emoji: "🦘", country: "Australia"),
    GlobeCity(name: "Da Nang", lat: 16.0, lng: 108.2, emoji: "🐉", country: "Vietnam"),
    GlobeCity(name: "Dubai", lat: 25.2, lng: 55.3, emoji: "🏙️", country: "UAE"),
    GlobeCity(name: "London", lat: 51.5, lng: -0.1, emoji: "👑", country: "United Kingdom"),
    GlobeCity(name: "Rio", lat: -22.9, lng: -43.2, emoji: "🏖️", country: "Brazil")
]

struct Earth3DView: View {
    @EnvironmentObject private var store: AppStore
    @Environment(\.openURL) private var openURL
    @State private var manualAngle: Double = 0
    @State private var selectedCity: GlobeCity?
    @State private var showWebcamMap = false

    var body: some View {
        let strings = store.strings
        VStack(spacing: 24) {
            Text(strings.tapCityExplore)
                .font(.system(size: 14))
                .foregroundColor(AppColors.textSecondary)

            TimelineView(.animation) { context in
                let autoAngle = context.date.timeIntervalSinceReferenceDate.truncatingRemainder(dividingBy: 32) / 32 * 2 * .pi
                let totalAngle = autoAngle + manualAngle

                ZStack {
                    Canvas { gc, size in
                        let cx = size.width / 2
                        let cy = size.height / 2
                        let radius = min(cx, cy) - 12

                        let glowGrad = Gradient(colors: [AppColors.cyan.opacity(0.22), .clear])
                        gc.fill(
                            Path(ellipseIn: CGRect(x: cx - radius - 18, y: cy - radius - 18, width: (radius + 18) * 2, height: (radius + 18) * 2)),
                            with: .radialGradient(glowGrad, center: CGPoint(x: cx, y: cy), startRadius: 10, endRadius: radius + 18)
                        )

                        let sphereGrad = Gradient(colors: [Color(hex: 0x1A4B6E), Color(hex: 0x0A2740), Color(hex: 0x050E1A)])
                        gc.fill(
                            Path(ellipseIn: CGRect(x: cx - radius, y: cy - radius, width: radius * 2, height: radius * 2)),
                            with: .radialGradient(sphereGrad, center: CGPoint(x: cx - radius * 0.3, y: cy - radius * 0.3), startRadius: 4, endRadius: radius * 1.3)
                        )

                        let gridColor = AppColors.cyan.opacity(0.14)
                        for lat in stride(from: -60, through: 60, by: 30) {
                            let y = cy + radius * sin(Double(lat) * .pi / 180)
                            let r2 = radius * cos(Double(lat) * .pi / 180)
                            if r2 > 0 {
                                gc.stroke(
                                    Path(ellipseIn: CGRect(x: cx - r2, y: y - r2 * 0.175, width: r2 * 2, height: r2 * 0.35)),
                                    with: .color(gridColor),
                                    lineWidth: 1
                                )
                            }
                        }
                        for lng in stride(from: 0, to: 360, by: 30) {
                            let a = Double(lng) * .pi / 180 + totalAngle
                            var p = Path()
                            p.move(to: CGPoint(x: cx + radius * sin(a), y: cy - radius))
                            p.addLine(to: CGPoint(x: cx - radius * sin(a), y: cy + radius))
                            gc.stroke(p, with: .color(gridColor), lineWidth: 1)
                        }
                        gc.stroke(
                            Path(ellipseIn: CGRect(x: cx - radius, y: cy - radius, width: radius * 2, height: radius * 2)),
                            with: .color(AppColors.cyan.opacity(0.3)),
                            lineWidth: 4
                        )
                    }

                    GeometryReader { geo in
                        let cx = geo.size.width / 2
                        let cy = geo.size.height / 2
                        let radius = min(cx, cy) - 12

                        ForEach(globeCities) { city in
                            let lngRad = city.lng * .pi / 180 + totalAngle
                            let latRad = city.lat * .pi / 180
                            let x = cx + radius * cos(latRad) * sin(lngRad)
                            let y = cy - radius * sin(latRad)
                            let z = cos(latRad) * cos(lngRad)

                            if z > 0.1 {
                                Button {
                                    selectedCity = city
                                } label: {
                                    Text(city.emoji)
                                        .font(.system(size: 14))
                                        .padding(5)
                                        .background(AppColors.surfaceCard.opacity(0.85 * min(1, z)))
                                        .clipShape(Circle())
                                        .overlay(Circle().stroke(AppColors.cyan.opacity(min(1, z)), lineWidth: 1))
                                }
                                .position(x: x, y: y)
                            }
                        }
                    }
                }
                .frame(width: 286, height: 286)
                .gesture(
                    DragGesture()
                        .onChanged { val in
                            manualAngle += val.translation.width * 0.0005
                        }
                )
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 10) {
                    ForEach(globeCities) { city in
                        Button {
                            manualAngle = city.lng * .pi / 180
                            selectedCity = city
                        } label: {
                            VStack(spacing: 6) {
                                Text(city.emoji).font(.system(size: 24))
                                Text(city.name)
                                    .font(.system(size: 11.5, weight: .bold))
                                    .foregroundColor(AppColors.textPrimary)
                                    .lineLimit(1)
                            }
                            .frame(width: 90, height: 92)
                            .background(AppColors.surfaceCard)
                            .clipShape(RoundedRectangle(cornerRadius: 16))
                            .overlay(RoundedRectangle(cornerRadius: 16).stroke(AppColors.borderSubtle, lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color(hex: 0x040810).ignoresSafeArea())
        .navigationTitle(strings.earth3d)
        .navigationBarTitleDisplayMode(.inline)
        .navigationDestination(isPresented: $showWebcamMap) {
            GlobalMapView()
        }
        .sheet(item: $selectedCity) { city in
            VStack(alignment: .leading, spacing: 18) {
                HStack(spacing: 12) {
                    Text(city.emoji).font(.system(size: 34))
                    VStack(alignment: .leading, spacing: 2) {
                        Text(city.name).font(.system(size: 20, weight: .bold)).foregroundColor(AppColors.textPrimary)
                        Text("\(city.country) • \(CoordFormatter.format(latitude: city.lat, longitude: city.lng, decimals: 1))")
                            .font(.system(size: 13))
                            .foregroundColor(AppColors.textSecondary)
                    }
                }
                HStack(spacing: 12) {
                    Button {
                        selectedCity = nil
                        showWebcamMap = true
                    } label: {
                        Label(strings.exploreWebcams, systemImage: "video.fill")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(.black)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(AppColors.cyan)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    Button {
                        if let url = URL(string: "https://maps.google.com/?q=\(city.lat),\(city.lng)") {
                            openURL(url)
                        }
                    } label: {
                        Label(strings.openInMaps, systemImage: "map")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(AppColors.surfaceLight)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                }
            }
            .padding(20)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(AppColors.surfaceCard)
            .presentationDetents([.height(220)])
        }
    }
}

struct Panorama360View: View {
    @EnvironmentObject private var store: AppStore
    @Environment(\.openURL) private var openURL
    @StateObject private var gyro = MotionGyroService()

    let initialLandmark: Landmark?
    @State private var current: Landmark?
    @State private var dragOffset: CGSize = .zero
    @State private var gyroEnabled = true
    @State private var showHint = true
    @State private var stampBanner: String?

    var body: some View {
        let strings = store.strings
        let active = current ?? initialLandmark ?? store.landmarks.first

        ZStack {
            Color.black.ignoresSafeArea()

            if let lm = active {
                let urlStr = lm.panorama360Url.isEmpty ? lm.thumbnailUrl : lm.panorama360Url
                GeometryReader { geo in
                    let maxX = geo.size.width * 0.25
                    let maxY = geo.size.height * 0.20
                    AsyncImage(url: URL(string: urlStr)) { phase in
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .scaledToFill()
                                .frame(width: geo.size.width, height: geo.size.height)
                                .scaleEffect(1.6)
                                .offset(
                                    x: min(max(-maxX, dragOffset.width + (gyroEnabled ? gyro.yawDelta * 6 : 0)), maxX),
                                    y: min(max(-maxY, dragOffset.height + (gyroEnabled ? gyro.pitchDelta * 4 : 0)), maxY)
                                )
                        default:
                            ProgressView().tint(AppColors.cyan)
                                .frame(maxWidth: .infinity, maxHeight: .infinity)
                        }
                    }
                    .clipped()
                }
                .ignoresSafeArea()
                .gesture(
                    DragGesture()
                        .onChanged { val in
                            dragOffset = val.translation
                        }
                )
            }

            VStack {
                if let banner = stampBanner {
                    Text(banner)
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                        .background(AppColors.emerald)
                        .clipShape(Capsule())
                        .padding(.top, 12)
                }

                if showHint {
                    HStack(spacing: 6) {
                        Image(systemName: "hand.draw.fill").foregroundColor(AppColors.cyan)
                        Text(strings.swipeExplore360).font(.system(size: 12.5, weight: .semibold)).foregroundColor(.white)
                    }
                    .padding(.horizontal, 16)
                    .padding(.vertical, 8)
                    .background(Color.black.opacity(0.65))
                    .clipShape(Capsule())
                    .overlay(Capsule().stroke(AppColors.cyan.opacity(0.4), lineWidth: 1))
                    .padding(.top, 10)
                }

                Spacer()

                if let lm = active {
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(lm.name).font(.system(size: 20, weight: .bold)).foregroundColor(.white)
                                HStack(spacing: 4) {
                                    Image(systemName: "mappin.and.ellipse").foregroundColor(AppColors.cyan).font(.system(size: 12))
                                    Text("\(lm.city), \(lm.country)").font(.system(size: 13)).foregroundColor(.white.opacity(0.75))
                                }
                            }
                            Spacer()
                            Label(strings.view360, systemImage: "view.3d")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(AppColors.cyan)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 6)
                                .background(AppColors.cyan.opacity(0.2))
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                        }

                        if !lm.description.isEmpty {
                            Text(lm.description)
                                .font(.system(size: 12))
                                .foregroundColor(.white.opacity(0.65))
                                .lineLimit(2)
                        }

                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 10) {
                                ForEach(store.landmarks) { item in
                                    let isSel = item.id == lm.id
                                    Button {
                                        current = item
                                        dragOffset = .zero
                                        unlock(item)
                                    } label: {
                                        ZStack(alignment: .bottomLeading) {
                                            AsyncImage(url: URL(string: item.thumbnailUrl)) { phase in
                                                if case .success(let img) = phase {
                                                    img.resizable().scaledToFill()
                                                } else {
                                                    AppColors.surfaceCard
                                                }
                                            }
                                            .frame(width: 82, height: 64)
                                            .clipped()
                                            .overlay(isSel ? AppColors.cyan.opacity(0.2) : Color.black.opacity(0.28))

                                            Text(item.name)
                                                .font(.system(size: 9.5, weight: isSel ? .bold : .regular))
                                                .foregroundColor(.white)
                                                .lineLimit(1)
                                                .padding(4)
                                        }
                                        .frame(width: 82, height: 64)
                                        .clipShape(RoundedRectangle(cornerRadius: 12))
                                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(isSel ? AppColors.cyan : .white.opacity(0.25), lineWidth: isSel ? 2.5 : 1))
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                    }
                    .padding(16)
                    .background(LinearGradient(colors: [.clear, .black.opacity(0.92)], startPoint: .top, endPoint: .bottom))
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItemGroup(placement: .navigationBarTrailing) {
                Button {
                    gyroEnabled.toggle()
                    if gyroEnabled { gyro.start() } else { gyro.stop() }
                } label: {
                    Image(systemName: "gyroscope")
                        .foregroundColor(gyroEnabled ? AppColors.cyan : .white.opacity(0.6))
                }
                if let lm = active, let url = URL(string: "https://maps.google.com/?q=\(lm.latitude),\(lm.longitude)") {
                    Button {
                        openURL(url)
                    } label: {
                        Image(systemName: "map").foregroundColor(.white)
                    }
                }
            }
        }
        .onAppear {
            if current == nil {
                current = initialLandmark ?? store.landmarks.first
            }
            if let lm = active { unlock(lm) }
            if gyroEnabled { gyro.start() }
            DispatchQueue.main.asyncAfter(deadline: .now() + 3.5) {
                withAnimation { showHint = false }
            }
        }
        .onDisappear {
            gyro.stop()
        }
    }

    private func unlock(_ lm: Landmark) {
        if store.unlockStamp(landmark: lm, source: .roam360) {
            stampBanner = "🏆 \(store.strings.collectedStampPrefix) \(lm.name)"
            DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) {
                withAnimation { stampBanner = nil }
            }
        }
    }
}

struct PassportView: View {
    @EnvironmentObject private var store: AppStore
    @State private var openPanorama = false

    private let columns = [
        GridItem(.flexible(), spacing: 14),
        GridItem(.flexible(), spacing: 14)
    ]

    var body: some View {
        let strings = store.strings
        Group {
            if store.stamps.isEmpty {
                VStack(spacing: 14) {
                    Text("📖").font(.system(size: 58))
                    Text(strings.emptyPassportTitle)
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AppColors.textPrimary)
                    Text(strings.emptyPassportBody)
                        .font(.system(size: 13))
                        .foregroundColor(AppColors.textSecondary)
                        .multilineTextAlignment(.center)
                    Button {
                        openPanorama = true
                    } label: {
                        Label(strings.explore360, systemImage: "view.3d")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.black)
                            .padding(.horizontal, 18)
                            .padding(.vertical, 12)
                            .background(AppColors.cyan)
                            .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                    .padding(.top, 6)
                }
                .padding(24)
            } else {
                ScrollView {
                    LazyVGrid(columns: columns, spacing: 14) {
                        ForEach(store.stamps) { stamp in
                            VStack(alignment: .leading, spacing: 0) {
                                Circle()
                                    .fill(AppColors.cyan.opacity(0.12))
                                    .frame(width: 48, height: 48)
                                    .overlay(Text(stamp.source.emoji).font(.system(size: 24)))
                                Spacer()
                                Text(stamp.title)
                                    .font(.system(size: 14, weight: .bold))
                                    .foregroundColor(AppColors.textPrimary)
                                    .lineLimit(2)
                                Text(stamp.city)
                                    .font(.system(size: 12))
                                    .foregroundColor(AppColors.textSecondary)
                                Spacer()
                                HStack {
                                    Text(stamp.unlockedAt, style: .date)
                                        .font(.system(size: 10))
                                        .foregroundColor(AppColors.textMuted)
                                    Spacer()
                                    Text("×\(stamp.visitCount)")
                                        .font(.system(size: 11, weight: .bold))
                                        .foregroundColor(AppColors.emerald)
                                        .padding(.horizontal, 7)
                                        .padding(.vertical, 2)
                                        .background(AppColors.emerald.opacity(0.15))
                                        .clipShape(Capsule())
                                }
                            }
                            .padding(14)
                            .frame(height: 185)
                            .background(LinearGradient(colors: [AppColors.surfaceCard, AppColors.surfaceLight], startPoint: .topLeading, endPoint: .bottomTrailing))
                            .clipShape(RoundedRectangle(cornerRadius: 20))
                            .overlay(RoundedRectangle(cornerRadius: 20).stroke(AppColors.cyan.opacity(0.25), lineWidth: 1.5))
                        }
                    }
                    .padding(16)
                }
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.landmarkPassport)
        .navigationBarTitleDisplayMode(.inline)
        .navigationDestination(isPresented: $openPanorama) {
            Panorama360View(initialLandmark: nil)
        }
    }
}
