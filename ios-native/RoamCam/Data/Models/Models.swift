import Foundation

struct Webcam: Identifiable, Codable, Hashable {
    let id: String
    let title: String
    let city: String
    let country: String
    let latitude: Double
    let longitude: Double
    let thumbnailUrl: String
    let streamUrl: String
    let category: String
    let isHot: Bool
    let timezone: String
}

struct Landmark: Identifiable, Codable, Hashable {
    let id: String
    let name: String
    let city: String
    let country: String
    let latitude: Double
    let longitude: Double
    let category: String
    let thumbnailUrl: String
    let panorama360Url: String
    let badgeIcon: String
    let description: String
}

enum StampSource: String, Codable {
    case liveWebcamView
    case gpsCameraCapture
    case roam360
    case manualDiscovery

    var emoji: String {
        switch self {
        case .liveWebcamView: return "📡"
        case .gpsCameraCapture: return "📸"
        case .roam360: return "🌐"
        case .manualDiscovery: return "🔎"
        }
    }
}

struct PassportStamp: Identifiable, Codable, Equatable {
    var id: String { landmarkId }
    let landmarkId: String
    let title: String
    let city: String
    let country: String
    let unlockedAt: Date
    let source: StampSource
    let badgeIcon: String
    let visitCount: Int
}

struct PhotoRecord: Identifiable, Codable, Equatable {
    let id: String
    let fileName: String
    let address: String
    let coordinates: String
    let latitude: Double?
    let longitude: Double?
    let capturedAt: Date
    let overlayStyle: String
}
