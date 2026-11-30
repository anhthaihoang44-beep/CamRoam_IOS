import Combine
import MapKit
import SwiftUI
import WebKit

private let webcamCategories = ["All", "Skyline", "Beach", "Traffic", "Historic", "Mountain", "Nature"]

struct LiveView: View {
    @EnvironmentObject private var store: AppStore
    @EnvironmentObject private var locationService: LocationCompassService
    @State private var showMap = false
    @State private var showSettings = false

    var body: some View {
        NavigationStack {
            ZStack {
                AppColors.background.ignoresSafeArea()

                if store.isLoading {
                    ScrollView {
                        VStack(spacing: 18) {
                            SkeletonBox(height: 185, cornerRadius: 24)
                            SkeletonBox(height: 28, cornerRadius: 10)
                            SkeletonBox(height: 185, cornerRadius: 20)
                            SkeletonBox(height: 185, cornerRadius: 20)
                        }
                        .padding(16)
                    }
                } else {
                    ScrollView {
                        VStack(alignment: .leading, spacing: 18) {
                            HeroGlobeBannerView(strings: store.strings) {
                                showMap = true
                            }

                            SectionHeaderView(title: store.strings.liveWorldwide, seeAll: store.strings.seeAll) {
                                showMap = true
                            }

                            webcamHorizontalRow(Array(store.allWebcams.prefix(15)))

                            SectionHeaderView(title: store.strings.liveNearYou, seeAll: store.strings.seeAll) {
                                showMap = true
                            }

                            webcamHorizontalRow(store.nearbyWebcams)

                            Text(store.strings.exploreCategories)
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(AppColors.textPrimary)
                                .padding(.horizontal, 16)

                            CategoryChipsView(
                                categories: webcamCategories,
                                selectedCategory: store.selectedCategory,
                                onSelect: { store.selectCategory($0) }
                            )

                            webcamHorizontalRow(store.filteredWebcams)
                        }
                        .padding(.bottom, 28)
                    }
                    .refreshable {
                        store.loadAssets()
                    }
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    HStack(spacing: 8) {
                        Circle()
                            .fill(AppColors.cyanGradient)
                            .frame(width: 32, height: 32)
                            .overlay(
                                Image(systemName: "globe.americas.fill")
                                    .font(.system(size: 16, weight: .semibold))
                                    .foregroundColor(.black)
                            )
                        HStack(spacing: 0) {
                            Text("Roam")
                                .foregroundColor(AppColors.textPrimary)
                            Text("Cam")
                                .foregroundColor(AppColors.cyan)
                        }
                        .font(.system(size: 22, weight: .heavy))
                    }
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        showSettings = true
                    } label: {
                        Image(systemName: "gearshape")
                            .foregroundColor(AppColors.textPrimary)
                    }
                }
            }
            .navigationDestination(isPresented: $showMap) {
                GlobalMapView()
            }
            .navigationDestination(isPresented: $showSettings) {
                SettingsView()
            }
            .navigationDestination(for: Webcam.self) { cam in
                WebcamPlayerView(initialWebcam: cam)
            }
        }
        .onAppear {
            locationService.requestAndStartLocation()
        }
        .onChange(of: locationService.coordinate?.latitude) { _ in
            if let coord = locationService.coordinate {
                store.updateNearby(lat: coord.latitude, lng: coord.longitude)
            }
        }
    }

    @ViewBuilder
    private func webcamHorizontalRow(_ items: [Webcam]) -> some View {
        ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(spacing: 14) {
                ForEach(items) { cam in
                    NavigationLink(value: cam) {
                        WebcamCardView(
                            webcam: cam,
                            isFavorite: store.isFavorite(cam.id),
                            onToggleFavorite: { store.toggleFavorite(cam.id) }
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
        }
    }
}

private struct HeroGlobeBannerView: View {
    let strings: AppStrings
    let onExploreMap: () -> Void
    @State private var spin = false

    var body: some View {
        HStack(alignment: .center, spacing: 12) {
            VStack(alignment: .leading, spacing: 10) {
                HStack(spacing: 6) {
                    LiveBadge(compact: true, fontSize: 10)
                    Text(strings.liveHeroBadge)
                        .font(.system(size: 10.5, weight: .semibold))
                        .foregroundColor(AppColors.cyan)
                        .lineLimit(1)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(AppColors.cyan.opacity(0.15))
                        .clipShape(Capsule())
                }
                HStack(spacing: 0) {
                    Text(strings.liveHeroTitle1).foregroundColor(AppColors.textPrimary)
                    Text(strings.liveHeroTitle2).foregroundColor(AppColors.cyan)
                }
                .font(.system(size: 21, weight: .heavy))

                Text(strings.liveHeroSubtitle)
                    .font(.system(size: 12.5))
                    .foregroundColor(AppColors.textSecondary)

                Button(action: onExploreMap) {
                    Label(strings.exploreMap, systemImage: "map.fill")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 10)
                        .background(AppColors.cyan)
                        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                }
                .padding(.top, 4)
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            ZStack {
                Circle()
                    .fill(
                        RadialGradient(
                            colors: [AppColors.cyan.opacity(0.32), AppColors.purpleGlow.opacity(0.15), .clear],
                            center: .center,
                            startRadius: 5,
                            endRadius: 54
                        )
                    )
                    .frame(width: 104, height: 104)
                Circle()
                    .fill(LinearGradient(colors: [Color(hex: 0x0D253F), Color(hex: 0x144D6B)], startPoint: .topLeading, endPoint: .bottomTrailing))
                    .frame(width: 74, height: 74)
                    .overlay(Circle().stroke(AppColors.cyan.opacity(0.4), lineWidth: 1.5))
                    .overlay(
                        Image(systemName: "globe")
                            .font(.system(size: 40, weight: .light))
                            .foregroundColor(AppColors.cyan)
                    )
            }
            .rotationEffect(.degrees(spin ? 360 : 0))
            .onAppear {
                withAnimation(.linear(duration: 24).repeatForever(autoreverses: false)) {
                    spin = true
                }
            }
        }
        .padding(18)
        .background(LinearGradient(colors: [Color(hex: 0x0F1E36), Color(hex: 0x0A1324)], startPoint: .topLeading, endPoint: .bottomTrailing))
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .stroke(AppColors.cyan.opacity(0.25), lineWidth: 1.2)
        )
        .padding(.horizontal, 16)
        .padding(.top, 8)
    }
}

private struct SectionHeaderView: View {
    let title: String
    let seeAll: String
    let action: () -> Void

    var body: some View {
        HStack {
            Text(title)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(AppColors.textPrimary)
            Spacer()
            Button(action: action) {
                HStack(spacing: 4) {
                    Text(seeAll)
                    Image(systemName: "chevron.right")
                        .font(.system(size: 11, weight: .bold))
                }
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(AppColors.cyan)
            }
        }
        .padding(.horizontal, 16)
    }
}

struct WebcamCardView: View {
    let webcam: Webcam
    let isFavorite: Bool
    let onToggleFavorite: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack(alignment: .topLeading) {
                AsyncImage(url: URL(string: webcam.thumbnailUrl)) { phase in
                    switch phase {
                    case .success(let image):
                        image.resizable().scaledToFill()
                    default:
                        Rectangle().fill(AppColors.surfaceLight)
                    }
                }
                .frame(width: 220, height: 122)
                .clipped()
                .overlay(alignment: .bottom) {
                    LinearGradient(
                        colors: [.clear, AppColors.surfaceCard.opacity(0.9)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                    .frame(height: 30)
                }

                HStack {
                    LiveBadge(compact: true, fontSize: 10)
                    if webcam.isHot {
                        HotBadge(fontSize: 10)
                    }
                    Spacer()
                    Button(action: onToggleFavorite) {
                        Image(systemName: isFavorite ? "heart.fill" : "heart")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundColor(isFavorite ? AppColors.liveRed : .white)
                            .padding(6)
                            .background(Color.black.opacity(0.45))
                            .clipShape(Circle())
                    }
                }
                .padding(8)
            }

            VStack(alignment: .leading, spacing: 3) {
                Text(webcam.title)
                    .font(.system(size: 13.5, weight: .bold))
                    .foregroundColor(AppColors.textPrimary)
                    .lineLimit(1)
                HStack(spacing: 4) {
                    Image(systemName: "mappin.and.ellipse")
                        .font(.system(size: 11))
                        .foregroundColor(AppColors.cyan)
                    Text("\(webcam.city), \(webcam.country)")
                        .font(.system(size: 11.5))
                        .foregroundColor(AppColors.textSecondary)
                        .lineLimit(1)
                }
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
        }
        .frame(width: 220, height: 186)
        .background(AppColors.surfaceCard)
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(AppColors.borderSubtle, lineWidth: 1)
        )
    }
}

struct GlobalMapView: View {
    @EnvironmentObject private var store: AppStore
    @State private var selected: Webcam?
    @State private var region = MKCoordinateRegion(
        center: CLLocationCoordinate2D(latitude: 20, longitude: 0),
        span: MKCoordinateSpan(latitudeDelta: 80, longitudeDelta: 120)
    )

    var body: some View {
        VStack(spacing: 0) {
            ZStack(alignment: .top) {
                Map(coordinateRegion: $region, annotationItems: store.allWebcams) { cam in
                    MapAnnotation(coordinate: CLLocationCoordinate2D(latitude: cam.latitude, longitude: cam.longitude)) {
                        let isSel = selected?.id == cam.id
                        Button {
                            selected = cam
                            withAnimation {
                                region = MKCoordinateRegion(
                                    center: CLLocationCoordinate2D(latitude: cam.latitude, longitude: cam.longitude),
                                    span: MKCoordinateSpan(latitudeDelta: 8, longitudeDelta: 8)
                                )
                            }
                        } label: {
                            AsyncImage(url: URL(string: cam.thumbnailUrl)) { phase in
                                switch phase {
                                case .success(let image):
                                    image.resizable().scaledToFill()
                                default:
                                    Color(hex: 0x162238)
                                }
                            }
                            .frame(width: isSel ? 46 : 34, height: isSel ? 46 : 34)
                            .clipShape(Circle())
                            .overlay(
                                Circle()
                                    .stroke(isSel ? AppColors.cyan : AppColors.liveRed, lineWidth: isSel ? 3 : 2)
                            )
                            .shadow(color: (isSel ? AppColors.cyan : AppColors.liveRed).opacity(0.6), radius: 6)
                        }
                    }
                }
                .preferredColorScheme(.dark)

                if let cam = selected {
                    HStack(spacing: 12) {
                        AsyncImage(url: URL(string: cam.thumbnailUrl)) { phase in
                            if case .success(let img) = phase {
                                img.resizable().scaledToFill()
                            } else {
                                AppColors.surfaceLight
                            }
                        }
                        .frame(width: 50, height: 50)
                        .clipShape(RoundedRectangle(cornerRadius: 12))

                        VStack(alignment: .leading, spacing: 2) {
                            Text(cam.title)
                                .font(.system(size: 14, weight: .bold))
                                .foregroundColor(AppColors.textPrimary)
                                .lineLimit(1)
                            Text("\(cam.city), \(cam.country)")
                                .font(.system(size: 12))
                                .foregroundColor(AppColors.textSecondary)
                        }
                        Spacer()
                        NavigationLink {
                            WebcamPlayerView(initialWebcam: cam)
                        } label: {
                            Text(store.strings.openPlayer)
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(.black)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 8)
                                .background(AppColors.cyan)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                        }
                    }
                    .padding(12)
                    .background(AppColors.surfaceCard.opacity(0.95))
                    .clipShape(RoundedRectangle(cornerRadius: 18))
                    .overlay(RoundedRectangle(cornerRadius: 18).stroke(AppColors.cyan.opacity(0.4), lineWidth: 1))
                    .padding(12)
                }
            }

            VStack(alignment: .leading, spacing: 8) {
                HStack(spacing: 8) {
                    Circle().fill(AppColors.liveRed).frame(width: 8, height: 8)
                    Text("\(store.allWebcams.count) \(store.strings.activeFeeds)")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(AppColors.textPrimary)
                }
                .padding(.horizontal, 16)

                ScrollView(.horizontal, showsIndicators: false) {
                    LazyHStack(spacing: 10) {
                        ForEach(store.allWebcams) { cam in
                            let isSel = selected?.id == cam.id
                            Button {
                                selected = cam
                                withAnimation {
                                    region = MKCoordinateRegion(
                                        center: CLLocationCoordinate2D(latitude: cam.latitude, longitude: cam.longitude),
                                        span: MKCoordinateSpan(latitudeDelta: 8, longitudeDelta: 8)
                                    )
                                }
                            } label: {
                                ZStack(alignment: .bottomLeading) {
                                    AsyncImage(url: URL(string: cam.thumbnailUrl)) { phase in
                                        if case .success(let img) = phase {
                                            img.resizable().scaledToFill()
                                        } else {
                                            AppColors.surfaceLight
                                        }
                                    }
                                    .frame(width: 136, height: 84)
                                    .clipped()
                                    .overlay(Color.black.opacity(0.35))

                                    VStack(alignment: .leading, spacing: 1) {
                                        Text(cam.title)
                                            .font(.system(size: 11, weight: .bold))
                                            .foregroundColor(.white)
                                            .lineLimit(1)
                                        Text(cam.city)
                                            .font(.system(size: 10))
                                            .foregroundColor(.white.opacity(0.75))
                                    }
                                    .padding(8)
                                }
                                .frame(width: 136, height: 84)
                                .clipShape(RoundedRectangle(cornerRadius: 14))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 14)
                                        .stroke(isSel ? AppColors.cyan : AppColors.borderSubtle, lineWidth: isSel ? 2 : 1)
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                }
                .frame(height: 88)
            }
            .padding(.vertical, 12)
            .background(AppColors.surface)
        }
        .background(AppColors.background)
        .navigationTitle(store.strings.globalStreetWebcams)
        .navigationBarTitleDisplayMode(.inline)
    }
}

struct WebcamPlayerView: View {
    @EnvironmentObject private var store: AppStore
    @Environment(\.openURL) private var openURL

    let initialWebcam: Webcam
    @State private var currentCam: Webcam
    @State private var showInAppStream = false
    @State private var now = Date()
    @State private var zoomScale: CGFloat = 1.0
    @State private var statusMessage: String?

    init(initialWebcam: Webcam) {
        self.initialWebcam = initialWebcam
        _currentCam = State(initialValue: initialWebcam)
    }

    var body: some View {
        let strings = store.strings
        let isFav = store.isFavorite(currentCam.id)
        let viewerCount = 800 + abs(currentCam.id.hashValue) % 1400
        let localTime = formattedLocalTime(timezoneId: currentCam.timezone, date: now)

        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                ZStack {
                    Color.black
                    if showInAppStream, let url = URL(string: currentCam.streamUrl) {
                        WebStreamRepresentable(url: url)
                        VStack {
                            HStack {
                                Spacer()
                                Button {
                                    showInAppStream = false
                                } label: {
                                    Image(systemName: "xmark")
                                        .foregroundColor(.white)
                                        .padding(10)
                                        .background(Color.black.opacity(0.7))
                                        .clipShape(Circle())
                                }
                                .padding(10)
                            }
                            Spacer()
                        }
                    } else {
                        AsyncImage(url: URL(string: currentCam.thumbnailUrl)) { phase in
                            if case .success(let img) = phase {
                                img.resizable().scaledToFill()
                            } else {
                                AppColors.surfaceLight
                            }
                        }
                        .frame(maxWidth: .infinity, minHeight: 250, maxHeight: 250)
                        .scaleEffect(zoomScale)
                        .clipped()
                        .gesture(
                            MagnificationGesture()
                                .onChanged { val in
                                    zoomScale = min(max(1.0, val), 3.5)
                                }
                        )
                        .onTapGesture(count: 2) {
                            withAnimation {
                                zoomScale = zoomScale > 1.2 ? 1.0 : 2.2
                            }
                        }

                        VStack {
                            HStack {
                                LiveBadge()
                                HStack(spacing: 4) {
                                    Image(systemName: "eye.fill").font(.system(size: 11))
                                    Text("\(viewerCount) \(strings.watchingSuffix)").font(.system(size: 11, weight: .semibold))
                                }
                                .foregroundColor(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 4)
                                .background(Color.black.opacity(0.65))
                                .clipShape(Capsule())

                                Spacer()

                                Text("1080p HD • 60 FPS")
                                    .font(.system(size: 10.5, weight: .bold))
                                    .foregroundColor(AppColors.cyan)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 4)
                                    .background(Color.black.opacity(0.65))
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                            }
                            .padding(12)
                            Spacer()
                        }

                        Button {
                            showInAppStream = true
                        } label: {
                            HStack(spacing: 6) {
                                Image(systemName: "play.fill").foregroundColor(AppColors.cyan)
                                Text(strings.watchLiveStream)
                                    .font(.system(size: 13.5, weight: .bold))
                                    .foregroundColor(.white)
                            }
                            .padding(.horizontal, 18)
                            .padding(.vertical, 11)
                            .background(Color.black.opacity(0.72))
                            .clipShape(Capsule())
                            .overlay(Capsule().stroke(AppColors.cyan, lineWidth: 1.5))
                        }

                        VStack {
                            Spacer()
                            HStack {
                                Circle().fill(AppColors.emerald).frame(width: 6, height: 6)
                                Text("REC • \(localTime)")
                                    .font(.system(size: 11, weight: .semibold, design: .monospaced))
                                    .foregroundColor(.white.opacity(0.8))
                                Spacer()
                                Text(strings.doubleTapHint)
                                    .font(.system(size: 10))
                                    .foregroundColor(.white.opacity(0.45))
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(LinearGradient(colors: [.clear, .black.opacity(0.8)], startPoint: .top, endPoint: .bottom))
                        }
                    }
                }
                .frame(height: 250)

                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        LiveBadge()
                        if currentCam.isHot { HotBadge() }
                        Spacer()
                        Text(currentCam.category)
                            .font(.system(size: 11.5, weight: .bold))
                            .foregroundColor(AppColors.cyan)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .background(AppColors.cyan.opacity(0.12))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(AppColors.cyan.opacity(0.3), lineWidth: 1))
                    }

                    Text(currentCam.title)
                        .font(.system(size: 22, weight: .heavy))
                        .foregroundColor(AppColors.textPrimary)

                    HStack(spacing: 4) {
                        Image(systemName: "mappin.and.ellipse").foregroundColor(AppColors.cyan)
                        Text("\(currentCam.city), \(currentCam.country)")
                            .foregroundColor(AppColors.textSecondary)
                    }
                    .font(.system(size: 14))

                    HStack(spacing: 10) {
                        Button {
                            if let url = URL(string: currentCam.streamUrl) {
                                openURL(url)
                            }
                        } label: {
                            Label(strings.watchLive, systemImage: "safari.fill")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(.black)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                                .background(AppColors.cyan)
                                .clipShape(RoundedRectangle(cornerRadius: 14))
                        }

                        Button {
                            Task {
                                let ok = await GpsPhotoSaver.saveRemoteSnapshot(urlString: currentCam.thumbnailUrl)
                                statusMessage = ok ? strings.snapshotSaved : strings.unableOpenStream
                            }
                        } label: {
                            Label(strings.snapshot, systemImage: "camera")
                                .font(.system(size: 12.5, weight: .semibold))
                                .foregroundColor(.white)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 12)
                                .background(AppColors.surfaceCard)
                                .clipShape(RoundedRectangle(cornerRadius: 14))
                                .overlay(RoundedRectangle(cornerRadius: 14).stroke(AppColors.borderSubtle, lineWidth: 1))
                        }

                        Button {
                            if let url = URL(string: "https://maps.google.com/?q=\(currentCam.latitude),\(currentCam.longitude)") {
                                openURL(url)
                            }
                        } label: {
                            Label(strings.map, systemImage: "map")
                                .font(.system(size: 12.5, weight: .semibold))
                                .foregroundColor(.white)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 12)
                                .background(AppColors.surfaceCard)
                                .clipShape(RoundedRectangle(cornerRadius: 14))
                                .overlay(RoundedRectangle(cornerRadius: 14).stroke(AppColors.borderSubtle, lineWidth: 1))
                        }
                    }

                    if let msg = statusMessage {
                        Text(msg)
                            .font(.system(size: 12.5, weight: .semibold))
                            .foregroundColor(AppColors.emerald)
                    }

                    GlassCard {
                        VStack(spacing: 12) {
                            specRow(icon: "clock.fill", label: strings.localTime, value: localTime)
                            Divider().background(Color.white.opacity(0.1))
                            specRow(icon: "globe", label: strings.gpsCoordinates, value: CoordFormatter.format(latitude: currentCam.latitude, longitude: currentCam.longitude))
                            Divider().background(Color.white.opacity(0.1))
                            specRow(icon: "antenna.radiowaves.left.and.right", label: strings.cameraStatus, value: strings.onlineSignal, valueColor: AppColors.emerald)
                        }
                    }

                    Text(strings.featuredLiveWebcams)
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(AppColors.textPrimary)
                        .padding(.top, 6)
                }
                .padding(16)

                ScrollView(.horizontal, showsIndicators: false) {
                    LazyHStack(spacing: 12) {
                        ForEach(store.allWebcams) { cam in
                            let isCurr = cam.id == currentCam.id
                            Button {
                                currentCam = cam
                                showInAppStream = false
                                zoomScale = 1.0
                            } label: {
                                ZStack(alignment: .bottomLeading) {
                                    AsyncImage(url: URL(string: cam.thumbnailUrl)) { phase in
                                        if case .success(let img) = phase {
                                            img.resizable().scaledToFill()
                                        } else {
                                            AppColors.surfaceLight
                                        }
                                    }
                                    .frame(width: 140, height: 140)
                                    .clipped()
                                    .overlay(Color.black.opacity(0.35))

                                    VStack(alignment: .leading) {
                                        Text(cam.title).font(.system(size: 11, weight: .bold)).foregroundColor(.white).lineLimit(1)
                                        Text(cam.city).font(.system(size: 9.5)).foregroundColor(.white.opacity(0.75))
                                    }
                                    .padding(8)
                                }
                                .frame(width: 140, height: 140)
                                .clipShape(RoundedRectangle(cornerRadius: 14))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 14)
                                        .stroke(isCurr ? AppColors.cyan : AppColors.borderSubtle, lineWidth: isCurr ? 2 : 1)
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                }
                .padding(.bottom, 32)
            }
        }
        .background(Color(hex: 0x070B14))
        .navigationTitle(currentCam.city)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItemGroup(placement: .navigationBarTrailing) {
                Button {
                    store.toggleFavorite(currentCam.id)
                } label: {
                    Image(systemName: isFav ? "heart.fill" : "heart")
                        .foregroundColor(isFav ? AppColors.liveRed : .white)
                }
                if let url = URL(string: currentCam.streamUrl) {
                    ShareLink(
                        item: url,
                        message: Text("Watch live: \(currentCam.title) (\(currentCam.city), \(currentCam.country)) on RoamCam")
                    ) {
                        Image(systemName: "square.and.arrow.up")
                            .foregroundColor(.white)
                    }
                }
            }
        }
        .onReceive(Timer.publish(every: 1, on: .main, in: .common).autoconnect()) { tick in
            now = tick
        }
    }

    private func specRow(icon: String, label: String, value: String, valueColor: Color = AppColors.textPrimary) -> some View {
        HStack {
            Image(systemName: icon).foregroundColor(AppColors.cyan).font(.system(size: 15))
            Text(label).font(.system(size: 13)).foregroundColor(AppColors.textSecondary)
            Spacer()
            Text(value).font(.system(size: 13, weight: .semibold)).foregroundColor(valueColor)
        }
    }

    private func formattedLocalTime(timezoneId: String, date: Date) -> String {
        let tz = TimeZone(identifier: timezoneId) ?? .current
        let fmt = DateFormatter()
        fmt.timeZone = tz
        fmt.dateFormat = "HH:mm:ss"
        let hours = tz.secondsFromGMT(for: date) / 3600
        let sign = hours >= 0 ? "+\(hours)" : "\(hours)"
        return "\(fmt.string(from: date)) (UTC\(sign))"
    }
}

private struct WebStreamRepresentable: UIViewRepresentable {
    let url: URL

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.load(URLRequest(url: url))
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {
        if uiView.url != url {
            uiView.load(URLRequest(url: url))
        }
    }
}
