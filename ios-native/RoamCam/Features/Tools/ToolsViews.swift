import AVFoundation
import Combine
import MapKit
import SwiftUI
import UIKit

struct ToolsView: View {
    @EnvironmentObject private var store: AppStore

    private let columns = [
        GridItem(.flexible(), spacing: 14),
        GridItem(.flexible(), spacing: 14)
    ]

    var body: some View {
        let strings = store.strings
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    NavigationLink {
                        TrafficMapView()
                    } label: {
                        HStack(spacing: 16) {
                            Image(systemName: "car.2.fill")
                                .font(.system(size: 38))
                                .foregroundColor(.white)
                            VStack(alignment: .leading, spacing: 4) {
                                Text(strings.liveTraffic)
                                    .font(.system(size: 20, weight: .bold))
                                    .foregroundColor(.white)
                                Text(strings.liveTrafficSub)
                                    .font(.system(size: 12.5))
                                    .foregroundColor(.white.opacity(0.8))
                                Text(strings.openTrafficMap)
                                    .font(.system(size: 12.5, weight: .bold))
                                    .foregroundColor(AppColors.liveRed)
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 8)
                                    .background(Color.white)
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                                    .padding(.top, 4)
                            }
                            Spacer()
                        }
                        .padding(18)
                        .background(
                            LinearGradient(
                                colors: [AppColors.liveRed.opacity(0.75), AppColors.hotOrange.opacity(0.65)],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .clipShape(RoundedRectangle(cornerRadius: 22))
                    }
                    .buttonStyle(.plain)

                    LazyVGrid(columns: columns, spacing: 14) {
                        NavigationLink { GpsCameraView() } label: {
                            toolGridCard(icon: "camera.fill", color: AppColors.cyan, title: strings.gpsCamera, subtitle: strings.gpsCameraSub)
                        }
                        .buttonStyle(.plain)

                        NavigationLink { CompassView() } label: {
                            toolGridCard(icon: "safari.fill", color: AppColors.emerald, title: strings.digitalCompass, subtitle: strings.digitalCompassSub)
                        }
                        .buttonStyle(.plain)

                        NavigationLink { DistanceView() } label: {
                            toolGridCard(icon: "point.topleft.down.curvedto.point.bottomright.up.fill", color: AppColors.purpleGlow, title: strings.distanceCalc, subtitle: strings.distanceCalcSub)
                        }
                        .buttonStyle(.plain)

                        NavigationLink { PhotoHistoryView() } label: {
                            toolGridCard(icon: "photo.on.rectangle.angled", color: AppColors.hotOrange, title: strings.photoHistory, subtitle: strings.photoHistorySub)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(16)
            }
            .background(AppColors.background.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    HStack(spacing: 0) {
                        Text(strings.geoToolkit1).foregroundColor(AppColors.textPrimary)
                        Text(strings.geoToolkit2).foregroundColor(AppColors.cyan)
                    }
                    .font(.system(size: 22, weight: .heavy))
                }
            }
        }
    }

    private func toolGridCard(icon: String, color: Color, title: String, subtitle: String) -> some View {
        GlassCard(padding: 18) {
            VStack(alignment: .leading, spacing: 0) {
                RoundedRectangle(cornerRadius: 14)
                    .fill(color.opacity(0.16))
                    .frame(width: 48, height: 48)
                    .overlay(Image(systemName: icon).font(.system(size: 24)).foregroundColor(color))
                Spacer()
                Text(title)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(AppColors.textPrimary)
                Text(subtitle)
                    .font(.system(size: 11.5))
                    .foregroundColor(AppColors.textSecondary)
                    .lineLimit(2)
                    .padding(.top, 3)
            }
            .frame(maxWidth: .infinity, minHeight: 136, maxHeight: 136, alignment: .leading)
        }
    }
}

final class CameraSessionController: NSObject, ObservableObject, AVCapturePhotoCaptureDelegate {
    @Published var isAuthorized = false
    @Published var isUnavailable = false
    @Published var isTaking = false

    let session = AVCaptureSession()
    private let photoOutput = AVCapturePhotoOutput()
    private var currentPosition: AVCaptureDevice.Position = .back
    private var flashOn = false
    private var onCaptured: ((UIImage?) -> Void)?

    func configure() {
        switch AVCaptureDevice.authorizationStatus(for: .video) {
        case .authorized:
            isAuthorized = true
            setupSession()
        case .notDetermined:
            AVCaptureDevice.requestAccess(for: .video) { [weak self] granted in
                DispatchQueue.main.async {
                    self?.isAuthorized = granted
                    if granted { self?.setupSession() }
                }
            }
        default:
            isAuthorized = false
        }
    }

    func flipCamera() {
        currentPosition = (currentPosition == .back) ? .front : .back
        setupSession()
    }

    func toggleFlash() -> Bool {
        flashOn.toggle()
        return flashOn
    }

    func capturePhoto(completion: @escaping (UIImage?) -> Void) {
        guard session.isRunning, !isTaking else { return }
        isTaking = true
        onCaptured = completion
        let settings = AVCapturePhotoSettings()
        if photoOutput.supportedFlashModes.contains(flashOn ? .on : .off) {
            settings.flashMode = flashOn ? .on : .off
        }
        photoOutput.capturePhoto(with: settings, delegate: self)
    }

    func photoOutput(_ output: AVCapturePhotoOutput, didFinishProcessingPhoto photo: AVCapturePhoto, error: Error?) {
        DispatchQueue.main.async { [weak self] in
            self?.isTaking = false
            let img = photo.fileDataRepresentation().flatMap { UIImage(data: $0) }
            self?.onCaptured?(img)
            self?.onCaptured = nil
        }
    }

    func stop() {
        if session.isRunning {
            DispatchQueue.global(qos: .userInitiated).async { [weak self] in
                self?.session.stopRunning()
            }
        }
    }

    private func setupSession() {
        DispatchQueue.global(qos: .userInitiated).async { [weak self] in
            guard let self else { return }
            self.session.beginConfiguration()
            self.session.sessionPreset = .photo
            self.session.inputs.forEach { self.session.removeInput($0) }

            guard let device = AVCaptureDevice.default(.builtInWideAngleCamera, for: .video, position: self.currentPosition),
                  let input = try? AVCaptureDeviceInput(device: device),
                  self.session.canAddInput(input) else {
                self.session.commitConfiguration()
                DispatchQueue.main.async { self.isUnavailable = true }
                return
            }

            self.session.addInput(input)
            if self.session.outputs.isEmpty, self.session.canAddOutput(self.photoOutput) {
                self.session.addOutput(self.photoOutput)
            }
            self.session.commitConfiguration()
            if !self.session.isRunning {
                self.session.startRunning()
            }
        }
    }
}

private struct CameraPreviewView: UIViewRepresentable {
    let session: AVCaptureSession

    func makeUIView(context: Context) -> PreviewUIView {
        let v = PreviewUIView()
        v.previewLayer.session = session
        v.previewLayer.videoGravity = .resizeAspectFill
        return v
    }

    func updateUIView(_ uiView: PreviewUIView, context: Context) {
        uiView.previewLayer.session = session
    }

    final class PreviewUIView: UIView {
        override class var layerClass: AnyClass { AVCaptureVideoPreviewLayer.self }
        var previewLayer: AVCaptureVideoPreviewLayer { layer as! AVCaptureVideoPreviewLayer }
    }
}

struct GpsCameraView: View {
    @EnvironmentObject private var store: AppStore
    @EnvironmentObject private var locationService: LocationCompassService
    @StateObject private var camera = CameraSessionController()

    @State private var style: WatermarkStyle = .classic
    @State private var flashOn = false
    @State private var showAddress = true
    @State private var showTime = true
    @State private var showDate = true
    @State private var showCoords = true

    @State private var address = ""
    @State private var coords = ""
    @State private var now = Date()
    @State private var savedBanner: String?

    var body: some View {
        let strings = store.strings
        let lines = buildLines(strings: strings)

        ZStack {
            Color.black.ignoresSafeArea()

            if camera.isAuthorized && !camera.isUnavailable {
                CameraPreviewView(session: camera.session).ignoresSafeArea()
            } else {
                VStack(spacing: 12) {
                    Image(systemName: "camera.fill").font(.system(size: 56)).foregroundColor(AppColors.textMuted)
                    Text(strings.cameraUnavailable).foregroundColor(AppColors.textSecondary)
                }
            }

            VStack(alignment: .leading) {
                HStack {
                    Menu {
                        ForEach(WatermarkStyle.allCases) { item in
                            Button(item.rawValue) { style = item }
                        }
                    } label: {
                        Label(style.rawValue, systemImage: "slider.horizontal.3")
                            .font(.system(size: 12.5, weight: .bold))
                            .foregroundColor(AppColors.cyan)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(Color.black.opacity(0.55))
                            .clipShape(Capsule())
                            .overlay(Capsule().stroke(AppColors.cyan.opacity(0.5), lineWidth: 1))
                    }

                    Spacer()

                    Button {
                        flashOn = camera.toggleFlash()
                    } label: {
                        Image(systemName: flashOn ? "bolt.fill" : "bolt.slash.fill")
                            .foregroundColor(.white)
                            .padding(10)
                            .background(Color.black.opacity(0.5))
                            .clipShape(Circle())
                    }

                    Button {
                        camera.flipCamera()
                    } label: {
                        Image(systemName: "arrow.triangle.2.circlepath.camera.fill")
                            .foregroundColor(.white)
                            .padding(10)
                            .background(Color.black.opacity(0.5))
                            .clipShape(Circle())
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)

                if !lines.isEmpty {
                    watermarkPreview(lines: lines)
                        .padding(.horizontal, 16)
                        .padding(.top, 12)
                }

                Spacer()

                if let banner = savedBanner {
                    Text(banner)
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                        .background(AppColors.emerald)
                        .clipShape(Capsule())
                        .frame(maxWidth: .infinity)
                        .padding(.bottom, 8)
                }

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        toggleChip(strings.addressLabel, isOn: $showAddress)
                        toggleChip(strings.timeLabel, isOn: $showTime)
                        toggleChip(strings.dateLabel, isOn: $showDate)
                        toggleChip(strings.coordsLabel, isOn: $showCoords)
                    }
                    .padding(.horizontal, 16)
                }
                .padding(.bottom, 18)

                HStack {
                    Spacer()
                    Button {
                        camera.capturePhoto { img in
                            guard let img else { return }
                            Task {
                                if let rec = await GpsPhotoSaver.renderAndSavePhoto(
                                    image: img,
                                    lines: lines,
                                    style: style,
                                    coordinate: locationService.coordinate,
                                    address: address,
                                    coords: coords,
                                    persistence: store.persistence
                                ) {
                                    store.addPhotoRecord(rec)
                                    savedBanner = "📸 \(strings.photoSavedGallery)"
                                    DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) {
                                        savedBanner = nil
                                    }
                                }
                            }
                        }
                    } label: {
                        ZStack {
                            Circle()
                                .stroke(Color.white, lineWidth: 3)
                                .frame(width: 76, height: 76)
                            Circle()
                                .fill(camera.isTaking ? AppColors.cyan.opacity(0.7) : Color.white)
                                .frame(width: 60, height: 60)
                        }
                    }
                    .disabled(camera.isTaking || !camera.isAuthorized)
                    Spacer()
                }
                .padding(.bottom, 20)
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            address = strings.fetchingLocation
            camera.configure()
            locationService.requestAndStartLocation()
            if let coord = locationService.coordinate {
                updateLocation(coord)
            }
        }
        .onDisappear {
            camera.stop()
        }
        .onChange(of: locationService.coordinate?.latitude) { _ in
            if let coord = locationService.coordinate {
                updateLocation(coord)
            }
        }
        .onReceive(Timer.publish(every: 1, on: .main, in: .common).autoconnect()) { tick in
            now = tick
        }
    }

    private func updateLocation(_ coord: CLLocationCoordinate2D) {
        coords = CoordFormatter.format(latitude: coord.latitude, longitude: coord.longitude)
        Task {
            address = await locationService.reverseGeocode(lat: coord.latitude, lng: coord.longitude)
        }
    }

    private func buildLines(strings: AppStrings) -> [String] {
        let timeFmt = DateFormatter()
        timeFmt.dateFormat = "HH:mm:ss"
        let dateFmt = DateFormatter()
        dateFmt.dateFormat = "dd/MM/yyyy"

        var out: [String] = []
        if showAddress && !address.isEmpty { out.append("📍 \(address)") }
        if showTime { out.append("🕐 \(timeFmt.string(from: now))") }
        if showDate { out.append("📅 \(dateFmt.string(from: now))") }
        if showCoords && !coords.isEmpty { out.append("🛰️ \(coords)") }
        return out
    }

    @ViewBuilder
    private func watermarkPreview(lines: [String]) -> some View {
        let textColor = (style == .cyberHud) ? AppColors.cyan : AppColors.textPrimary
        VStack(alignment: .leading, spacing: 3) {
            ForEach(lines, id: \.self) { line in
                Text(line)
                    .font(.system(size: 12.5, weight: .semibold))
                    .foregroundColor(textColor)
                    .shadow(color: style == .modern ? .black : .clear, radius: 4)
            }
        }
        .padding(style == .modern ? 4 : 12)
        .background(style == .modern ? Color.clear : Color.black.opacity(0.55))
        .clipShape(RoundedRectangle(cornerRadius: style == .cyberHud ? 8 : 12))
        .overlay(
            RoundedRectangle(cornerRadius: style == .cyberHud ? 8 : 12)
                .stroke(
                    style == .cyberHud ? AppColors.cyan : (style == .classic ? Color.white.opacity(0.15) : Color.clear),
                    lineWidth: style == .cyberHud ? 1.4 : 1
                )
        )
    }

    private func toggleChip(_ title: String, isOn: Binding<Bool>) -> some View {
        Button {
            isOn.wrappedValue.toggle()
        } label: {
            Text(title)
                .font(.system(size: 12, weight: .bold))
                .foregroundColor(isOn.wrappedValue ? .black : .white.opacity(0.75))
                .padding(.horizontal, 12)
                .padding(.vertical, 6)
                .background(isOn.wrappedValue ? AppColors.cyan.opacity(0.85) : Color.black.opacity(0.55))
                .clipShape(Capsule())
                .overlay(Capsule().stroke(isOn.wrappedValue ? AppColors.cyan : Color.white.opacity(0.25), lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}

struct PhotoHistoryView: View {
    @EnvironmentObject private var store: AppStore

    var body: some View {
        let strings = store.strings
        Group {
            if store.photoHistory.isEmpty {
                VStack(spacing: 12) {
                    Image(systemName: "photo.on.rectangle.angled")
                        .font(.system(size: 54))
                        .foregroundColor(AppColors.textMuted)
                    Text(strings.noPhotosYet)
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AppColors.textPrimary)
                    Text(strings.noPhotosSub)
                        .font(.system(size: 13))
                        .foregroundColor(AppColors.textSecondary)
                        .multilineTextAlignment(.center)
                    NavigationLink {
                        GpsCameraView()
                    } label: {
                        Label(strings.openCamera, systemImage: "camera.fill")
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
                    LazyVStack(spacing: 12) {
                        ForEach(store.photoHistory) { rec in
                            let fileURL = store.persistence.photosDirectory.appendingPathComponent(rec.fileName)
                            GlassCard(padding: 12) {
                                HStack(spacing: 12) {
                                    if let img = UIImage(contentsOfFile: fileURL.path) {
                                        Image(uiImage: img)
                                            .resizable()
                                            .scaledToFill()
                                            .frame(width: 74, height: 74)
                                            .clipShape(RoundedRectangle(cornerRadius: 14))
                                    } else {
                                        RoundedRectangle(cornerRadius: 14)
                                            .fill(AppColors.surfaceLight)
                                            .frame(width: 74, height: 74)
                                    }
                                    VStack(alignment: .leading, spacing: 3) {
                                        Text(rec.address.isEmpty ? rec.coordinates : rec.address)
                                            .font(.system(size: 14, weight: .bold))
                                            .foregroundColor(AppColors.textPrimary)
                                            .lineLimit(1)
                                        if !rec.coordinates.isEmpty {
                                            Text(rec.coordinates)
                                                .font(.system(size: 12))
                                                .foregroundColor(AppColors.cyan)
                                        }
                                        HStack(spacing: 4) {
                                            Text(rec.capturedAt, style: .date)
                                            Text("• \(rec.overlayStyle)")
                                        }
                                        .font(.system(size: 11.5))
                                        .foregroundColor(AppColors.textSecondary)
                                    }
                                    Spacer()
                                    if FileManager.default.fileExists(atPath: fileURL.path) {
                                        ShareLink(item: fileURL) {
                                            Image(systemName: "square.and.arrow.up")
                                                .foregroundColor(AppColors.cyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .padding(16)
                }
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.photoHistory)
        .navigationBarTitleDisplayMode(.inline)
    }
}

struct CompassView: View {
    @EnvironmentObject private var store: AppStore
    @EnvironmentObject private var locationService: LocationCompassService

    var body: some View {
        let strings = store.strings
        let coordsText: String = {
            if let c = locationService.coordinate {
                return CoordFormatter.format(latitude: c.latitude, longitude: c.longitude)
            }
            return strings.acquiringGps
        }()

        VStack(spacing: 24) {
            if !locationService.headingAvailable {
                VStack(spacing: 12) {
                    Image(systemName: "location.slash.fill").font(.system(size: 56)).foregroundColor(AppColors.textMuted)
                    Text(strings.compassUnavailable).font(.system(size: 16)).foregroundColor(AppColors.textSecondary)
                    Text(strings.compassNoMagnetometer).font(.system(size: 13)).foregroundColor(AppColors.textMuted)
                }
            } else {
                let heading = locationService.headingDegrees ?? 0.0
                ZStack {
                    Canvas { gc, size in
                        let cx = size.width / 2
                        let cy = size.height / 2
                        let radius = min(cx, cy) - 8

                        gc.stroke(Path(ellipseIn: CGRect(x: cx - radius, y: cy - radius, width: radius * 2, height: radius * 2)), with: .color(AppColors.borderSubtle), lineWidth: 2)
                        gc.stroke(Path(ellipseIn: CGRect(x: cx - radius + 18, y: cy - radius + 18, width: (radius - 18) * 2, height: (radius - 18) * 2)), with: .color(AppColors.cyan.opacity(0.35)), lineWidth: 1.2)

                        for deg in stride(from: 0, to: 360, by: 5) {
                            let isCardinal = deg % 90 == 0
                            let isMajor = deg % 45 == 0
                            let len: Double = isCardinal ? 18 : (isMajor ? 12 : 6)
                            let rad = (Double(deg) - heading) * .pi / 180
                            var p = Path()
                            p.move(to: CGPoint(x: cx + (radius - 4) * sin(rad), y: cy - (radius - 4) * cos(rad)))
                            p.addLine(to: CGPoint(x: cx + (radius - 4 - len) * sin(rad), y: cy - (radius - 4 - len) * cos(rad)))
                            gc.stroke(p, with: .color(isCardinal ? AppColors.cyan : AppColors.textMuted.opacity(0.6)), lineWidth: isCardinal ? 2.5 : 1.2)
                        }

                        var northNeedle = Path()
                        northNeedle.move(to: CGPoint(x: cx, y: cy))
                        northNeedle.addLine(to: CGPoint(x: cx, y: cy - (radius - 50)))
                        gc.stroke(northNeedle, with: .color(AppColors.emerald), style: StrokeStyle(lineWidth: 3.5, lineCap: .round))

                        var southNeedle = Path()
                        southNeedle.move(to: CGPoint(x: cx, y: cy))
                        southNeedle.addLine(to: CGPoint(x: cx, y: cy + (radius - 50) * 0.6))
                        gc.stroke(southNeedle, with: .color(AppColors.liveRed), style: StrokeStyle(lineWidth: 3.5, lineCap: .round))

                        gc.fill(Path(ellipseIn: CGRect(x: cx - 5, y: cy - 5, width: 10, height: 10)), with: .color(AppColors.emerald))
                    }

                    ForEach([("N", 0.0, true), ("E", 90.0, false), ("S", 180.0, false), ("W", 270.0, false)], id: \.0) { label, deg, isNorth in
                        let rad = (deg - heading) * .pi / 180
                        let r: Double = 102
                        Text(label)
                            .font(.system(size: isNorth ? 16 : 14, weight: isNorth ? .black : .bold))
                            .foregroundColor(isNorth ? AppColors.emerald : AppColors.textPrimary)
                            .offset(x: r * sin(rad), y: -r * cos(rad))
                    }

                    VStack(spacing: 2) {
                        Text(CoordFormatter.formatHeading(heading))
                            .font(.system(size: 22, weight: .bold))
                            .foregroundColor(AppColors.textPrimary)
                        Text(strings.magneticNorth)
                            .font(.system(size: 12))
                            .foregroundColor(AppColors.textSecondary)
                    }
                }
                .frame(width: 280, height: 280)

                HStack(spacing: 8) {
                    Image(systemName: "location.fill").foregroundColor(AppColors.cyan)
                    Text(coordsText)
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundColor(AppColors.textPrimary)
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 12)
                .background(AppColors.surfaceCard)
                .clipShape(RoundedRectangle(cornerRadius: 18))
                .overlay(RoundedRectangle(cornerRadius: 18).stroke(AppColors.borderSubtle, lineWidth: 1))

                HStack(spacing: 8) {
                    Image(systemName: "info.circle").foregroundColor(AppColors.hotOrange)
                    Text(strings.compassCalibrationTip)
                        .font(.system(size: 11.5))
                        .foregroundColor(AppColors.textSecondary)
                }
                .padding(12)
                .background(AppColors.hotOrange.opacity(0.1))
                .clipShape(RoundedRectangle(cornerRadius: 14))
                .overlay(RoundedRectangle(cornerRadius: 14).stroke(AppColors.hotOrange.opacity(0.3), lineWidth: 1))
                .padding(.horizontal, 28)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.digitalCompass)
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            locationService.requestAndStartLocation()
            locationService.startCompass()
        }
        .onDisappear {
            locationService.stopCompass()
        }
    }
}

struct DistanceView: View {
    @EnvironmentObject private var store: AppStore
    @EnvironmentObject private var locationService: LocationCompassService

    @State private var points: [GeoPoint] = []
    @State private var inMiles: Bool = false

    var body: some View {
        let strings = store.strings
        let totalKm = HaversineCalc.routeDistanceKm(points)
        let distText = points.count < 2 ? "—" : HaversineCalc.format(totalKm, inMiles: inMiles, decimals: 2)

        VStack(spacing: 0) {
            ZStack(alignment: .top) {
                DistanceMapRepresentable(points: points) { tapped in
                    points.append(tapped)
                }
                .preferredColorScheme(.dark)

                if points.isEmpty {
                    Text(strings.tapMapHint)
                        .font(.system(size: 12.5))
                        .foregroundColor(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(Color.black.opacity(0.72))
                        .clipShape(Capsule())
                        .padding(.top, 12)
                }
            }

            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(strings.totalDistance).font(.system(size: 12)).foregroundColor(AppColors.textSecondary)
                    Text(distText).font(.system(size: 28, weight: .black)).foregroundColor(AppColors.cyan)
                    Text("\(points.count) \(strings.pointsSuffix)").font(.system(size: 12)).foregroundColor(AppColors.textMuted)
                }
                Spacer()
                Button {
                    if let c = locationService.coordinate {
                        points.append(GeoPoint(latitude: c.latitude, longitude: c.longitude))
                    }
                } label: {
                    Label(strings.addCurrentLocation, systemImage: "location.fill")
                        .font(.system(size: 12.5, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 12)
                        .background(AppColors.cyan)
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                }
            }
            .padding(16)
            .background(AppColors.surface)
        }
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.distanceCalculator)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItemGroup(placement: .navigationBarTrailing) {
                Button(inMiles ? "mi → km" : "km → mi") {
                    inMiles.toggle()
                }
                .foregroundColor(AppColors.cyan)
                if !points.isEmpty {
                    Button(strings.clear) { points.removeAll() }
                        .foregroundColor(AppColors.liveRed)
                }
            }
        }
        .onAppear {
            inMiles = store.useMiles
            locationService.requestAndStartLocation()
        }
    }
}

private struct DistanceMapRepresentable: UIViewRepresentable {
    let points: [GeoPoint]
    let onTap: (GeoPoint) -> Void

    func makeCoordinator() -> Coordinator { Coordinator(onTap: onTap) }

    func makeUIView(context: Context) -> MKMapView {
        let map = MKMapView()
        map.delegate = context.coordinator
        map.setRegion(
            MKCoordinateRegion(
                center: CLLocationCoordinate2D(latitude: 21.0285, longitude: 105.8542),
                span: MKCoordinateSpan(latitudeDelta: 12, longitudeDelta: 12)
            ),
            animated: false
        )
        let tap = UITapGestureRecognizer(target: context.coordinator, action: #selector(Coordinator.handleTap(_:)))
        map.addGestureRecognizer(tap)
        return map
    }

    func updateUIView(_ uiView: MKMapView, context: Context) {
        uiView.removeOverlays(uiView.overlays)
        uiView.removeAnnotations(uiView.annotations)

        let coords = points.map { CLLocationCoordinate2D(latitude: $0.latitude, longitude: $0.longitude) }
        if coords.count >= 2 {
            uiView.addOverlay(MKPolyline(coordinates: coords, count: coords.count))
        }
        for (idx, coord) in coords.enumerated() {
            let ann = MKPointAnnotation()
            ann.coordinate = coord
            ann.title = "#\(idx + 1)"
            uiView.addAnnotation(ann)
        }
    }

    final class Coordinator: NSObject, MKMapViewDelegate {
        let onTap: (GeoPoint) -> Void
        init(onTap: @escaping (GeoPoint) -> Void) { self.onTap = onTap }

        @objc func handleTap(_ gesture: UITapGestureRecognizer) {
            guard let map = gesture.view as? MKMapView else { return }
            let pt = gesture.location(in: map)
            let coord = map.convert(pt, toCoordinateFrom: map)
            onTap(GeoPoint(latitude: coord.latitude, longitude: coord.longitude))
        }

        func mapView(_ mapView: MKMapView, rendererFor overlay: MKOverlay) -> MKOverlayRenderer {
            if let poly = overlay as? MKPolyline {
                let r = MKPolylineRenderer(polyline: poly)
                r.strokeColor = UIColor(red: 0, green: 229 / 255.0, blue: 1, alpha: 1)
                r.lineWidth = 3
                return r
            }
            return MKOverlayRenderer(overlay: overlay)
        }
    }
}

struct TrafficMapView: View {
    @EnvironmentObject private var store: AppStore
    @Environment(\.openURL) private var openURL

    var body: some View {
        let strings = store.strings
        VStack(spacing: 0) {
            TrafficMKMapRepresentable()
                .preferredColorScheme(.dark)

            HStack(spacing: 10) {
                Image(systemName: "info.circle").foregroundColor(AppColors.textMuted)
                Text(strings.trafficHint)
                    .font(.system(size: 12))
                    .foregroundColor(AppColors.textSecondary)
                Spacer()
                Button {
                    if let url = URL(string: "https://www.google.com/maps/@?api=1&map_action=map&layer=traffic") {
                        openURL(url)
                    }
                } label: {
                    Text(strings.openTraffic)
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .background(AppColors.liveRed)
                        .clipShape(RoundedRectangle(cornerRadius: 10))
                }
            }
            .padding(14)
            .background(AppColors.surface)
        }
        .background(AppColors.background.ignoresSafeArea())
        .navigationTitle(strings.liveTrafficMap)
        .navigationBarTitleDisplayMode(.inline)
    }
}

private struct TrafficMKMapRepresentable: UIViewRepresentable {
    func makeUIView(context: Context) -> MKMapView {
        let map = MKMapView()
        map.showsTraffic = true
        map.setRegion(
            MKCoordinateRegion(
                center: CLLocationCoordinate2D(latitude: 21.0285, longitude: 105.8542),
                span: MKCoordinateSpan(latitudeDelta: 6, longitudeDelta: 6)
            ),
            animated: false
        )
        return map
    }

    func updateUIView(_ uiView: MKMapView, context: Context) {}
}
