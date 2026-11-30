import Combine
import CoreLocation
import CoreMotion
import Foundation
import ImageIO
import Photos
import SwiftUI
import UIKit

enum WatermarkStyle: String, CaseIterable, Identifiable {
    case classic = "Classic"
    case modern = "Modern"
    case cyberHud = "Cyber HUD"

    var id: String { rawValue }
}

final class LocationCompassService: NSObject, ObservableObject, CLLocationManagerDelegate {
    @Published var coordinate: CLLocationCoordinate2D?
    @Published var headingDegrees: Double?
    @Published var headingAvailable: Bool = CLLocationManager.headingAvailable()
    @Published var authorizationStatus: CLAuthorizationStatus

    private let manager = CLLocationManager()
    private var filteredHeading: Double?
    private let alpha = 0.12

    override init() {
        self.authorizationStatus = manager.authorizationStatus
        super.init()
        manager.delegate = self
        manager.desiredAccuracy = kCLLocationAccuracyBest
        manager.headingFilter = 1
    }

    func requestAndStartLocation() {
        if manager.authorizationStatus == .notDetermined {
            manager.requestWhenInUseAuthorization()
        }
        manager.startUpdatingLocation()
    }

    func startCompass() {
        headingAvailable = CLLocationManager.headingAvailable()
        if headingAvailable {
            manager.startUpdatingHeading()
        }
    }

    func stopCompass() {
        manager.stopUpdatingHeading()
    }

    func reverseGeocode(lat: Double, lng: Double) async -> String {
        let loc = CLLocation(latitude: lat, longitude: lng)
        do {
            let placemarks = try await CLGeocoder().reverseGeocodeLocation(loc)
            if let p = placemarks.first {
                let parts = [p.thoroughfare ?? p.name, p.locality, p.country]
                    .compactMap { $0?.trimmingCharacters(in: .whitespacesAndNewlines) }
                    .filter { !$0.isEmpty }
                if !parts.isEmpty {
                    return Array(NSOrderedSet(array: parts)).compactMap { $0 as? String }.joined(separator: ", ")
                }
            }
        } catch {}
        return CoordFormatter.format(latitude: lat, longitude: lng)
    }

    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        authorizationStatus = manager.authorizationStatus
        if authorizationStatus == .authorizedWhenInUse || authorizationStatus == .authorizedAlways {
            manager.startUpdatingLocation()
        }
    }

    func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        if let latest = locations.last {
            coordinate = latest.coordinate
        }
    }

    func locationManager(_ manager: CLLocationManager, didUpdateHeading newHeading: CLHeading) {
        let raw = newHeading.trueHeading >= 0 ? newHeading.trueHeading : newHeading.magneticHeading
        let normalized = (raw.truncatingRemainder(dividingBy: 360) + 360).truncatingRemainder(dividingBy: 360)
        if let prev = filteredHeading {
            var delta = normalized - prev
            if delta > 180 { delta -= 360 }
            if delta < -180 { delta += 360 }
            let next = ((prev + alpha * delta).truncatingRemainder(dividingBy: 360) + 360)
                .truncatingRemainder(dividingBy: 360)
            filteredHeading = next
            headingDegrees = next
        } else {
            filteredHeading = normalized
            headingDegrees = normalized
        }
    }
}

final class MotionGyroService: ObservableObject {
    @Published var yawDelta: CGFloat = 0
    @Published var pitchDelta: CGFloat = 0
    private let motionManager = CMMotionManager()

    func start() {
        guard motionManager.isGyroAvailable else { return }
        motionManager.gyroUpdateInterval = 1.0 / 30.0
        motionManager.startGyroUpdates(to: .main) { [weak self] data, _ in
            guard let data else { return }
            self?.yawDelta = CGFloat(data.rotationRate.y) * 8.0
            self?.pitchDelta = CGFloat(data.rotationRate.x) * 5.0
        }
    }

    func stop() {
        motionManager.stopGyroUpdates()
    }
}

enum GpsPhotoSaver {
    static func renderAndSavePhoto(
        image: UIImage,
        lines: [String],
        style: WatermarkStyle,
        coordinate: CLLocationCoordinate2D?,
        address: String,
        coords: String,
        persistence: PersistenceStore
    ) async -> PhotoRecord? {
        let rendered = drawWatermark(on: image, lines: lines, style: style)
        guard let jpegData = embedExifGps(image: rendered, coordinate: coordinate) ?? rendered.jpegData(compressionQuality: 0.92) else {
            return nil
        }

        let timestamp = Date()
        let fileName = "roamcam_\(Int(timestamp.timeIntervalSince1970 * 1000)).jpg"
        let fileURL = persistence.photosDirectory.appendingPathComponent(fileName)
        try? jpegData.write(to: fileURL, options: .atomic)

        await saveDataToPhotosAlbum(jpegData, albumName: "RoamCam")

        return PhotoRecord(
            id: UUID().uuidString,
            fileName: fileName,
            address: address,
            coordinates: coords,
            latitude: coordinate?.latitude,
            longitude: coordinate?.longitude,
            capturedAt: timestamp,
            overlayStyle: style.rawValue
        )
    }

    static func saveRemoteSnapshot(urlString: String) async -> Bool {
        guard let url = URL(string: urlString),
              let (data, _) = try? await URLSession.shared.data(from: url) else {
            return false
        }
        return await saveDataToPhotosAlbum(data, albumName: "RoamCam")
    }

    private static func drawWatermark(on image: UIImage, lines: [String], style: WatermarkStyle) -> UIImage {
        guard !lines.isEmpty else { return image }
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1.0
        let renderer = UIGraphicsImageRenderer(size: image.size, format: format)
        return renderer.image { ctx in
            image.draw(in: CGRect(origin: .zero, size: image.size))

            let scale = max(0.8, image.size.width / 1080.0)
            let fontSize = 28.0 * scale
            let pad = 22.0 * scale
            let margin = 30.0 * scale
            let font = UIFont.systemFont(ofSize: fontSize, weight: .bold)

            let textColor: UIColor = (style == .cyberHud)
                ? UIColor(red: 0, green: 229 / 255.0, blue: 1.0, alpha: 1.0)
                : .white

            let shadow = NSShadow()
            if style == .modern {
                shadow.shadowColor = UIColor.black
                shadow.shadowBlurRadius = 6 * scale
                shadow.shadowOffset = CGSize(width: 0, height: 2 * scale)
            }

            let attrs: [NSAttributedString.Key: Any] = [
                .font: font,
                .foregroundColor: textColor,
                .shadow: shadow
            ]

            let lineHeights = lines.map { ($0 as NSString).size(withAttributes: attrs) }
            let maxWidth = min(image.size.width - margin * 2, (lineHeights.map(\.width).max() ?? 200) + pad * 2)
            let totalTextHeight = lineHeights.reduce(0) { $0 + $1.height + 6 * scale }
            let boxRect = CGRect(x: margin, y: margin, width: maxWidth, height: totalTextHeight + pad * 1.5)

            if style != .modern {
                let corner = (style == .cyberHud) ? 12.0 * scale : 20.0 * scale
                let path = UIBezierPath(roundedRect: boxRect, cornerRadius: corner)
                UIColor(red: 8 / 255.0, green: 13 / 255.0, blue: 26 / 255.0, alpha: 0.6).setFill()
                path.fill()

                let borderColor = (style == .cyberHud)
                    ? UIColor(red: 0, green: 229 / 255.0, blue: 1.0, alpha: 1.0)
                    : UIColor.white.withAlphaComponent(0.2)
                borderColor.setStroke()
                path.lineWidth = (style == .cyberHud) ? 2.5 * scale : 1.5 * scale
                path.stroke()
            }

            var currentY = boxRect.minY + pad
            for (index, line) in lines.enumerated() {
                (line as NSString).draw(at: CGPoint(x: boxRect.minX + pad, y: currentY), withAttributes: attrs)
                currentY += lineHeights[index].height + 6 * scale
            }
        }
    }

    private static func embedExifGps(image: UIImage, coordinate: CLLocationCoordinate2D?) -> Data? {
        guard let rawData = image.jpegData(compressionQuality: 0.92),
              let source = CGImageSourceCreateWithData(rawData as CFData, nil),
              let uti = CGImageSourceGetType(source),
              let coordinate else {
            return nil
        }

        let mutableData = NSMutableData()
        guard let dest = CGImageDestinationCreateWithData(mutableData, uti, 1, nil) else { return nil }

        var properties = (CGImageSourceCopyPropertiesAtIndex(source, 0, nil) as? [String: Any]) ?? [:]
        let gpsDict: [String: Any] = [
            kCGImagePropertyGPSLatitude as String: abs(coordinate.latitude),
            kCGImagePropertyGPSLatitudeRef as String: coordinate.latitude >= 0 ? "N" : "S",
            kCGImagePropertyGPSLongitude as String: abs(coordinate.longitude),
            kCGImagePropertyGPSLongitudeRef as String: coordinate.longitude >= 0 ? "E" : "W"
        ]
        properties[kCGImagePropertyGPSDictionary as String] = gpsDict

        CGImageDestinationAddImageFromSource(dest, source, 0, properties as CFDictionary)
        guard CGImageDestinationFinalize(dest) else { return nil }
        return mutableData as Data
    }

    @discardableResult
    private static func saveDataToPhotosAlbum(_ data: Data, albumName: String) async -> Bool {
        let status = await PHPhotoLibrary.requestAuthorization(for: .addOnly)
        guard status == .authorized || status == .limited else { return false }

        return await withCheckedContinuation { continuation in
            PHPhotoLibrary.shared().performChanges({
                let request = PHAssetCreationRequest.forAsset()
                request.addResource(with: .photo, data: data, options: nil)
            }) { success, _ in
                continuation.resume(returning: success)
            }
        }
    }
}
