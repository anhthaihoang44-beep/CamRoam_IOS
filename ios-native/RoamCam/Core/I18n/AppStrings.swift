import Foundation

enum AppLanguage: String, CaseIterable, Identifiable, Codable {
    case en
    case vi

    var id: String { rawValue }

    var displayName: String {
        switch self {
        case .en: return "English"
        case .vi: return "Tiếng Việt"
        }
    }
}

struct AppStrings {
    let tabLive: String
    let tabRoam: String
    let tabTools: String
    let settingsTitle: String
    let liveHeroBadge: String
    let liveHeroTitle1: String
    let liveHeroTitle2: String
    let liveHeroSubtitle: String
    let exploreMap: String
    let liveWorldwide: String
    let liveNearYou: String
    let seeAll: String
    let exploreCategories: String
    let globalStreetWebcams: String
    let activeFeeds: String
    let openPlayer: String
    let watchingSuffix: String
    let watchLiveStream: String
    let watchLive: String
    let snapshot: String
    let map: String
    let localTime: String
    let gpsCoordinates: String
    let cameraStatus: String
    let onlineSignal: String
    let featuredLiveWebcams: String
    let doubleTapHint: String
    let snapshotSaved: String
    let unableOpenStream: String
    let exploreRoam1: String
    let exploreRoam2: String
    let streetView: String
    let streetViewSub: String
    let earth3d: String
    let earth3dSub: String
    let launchGlobe: String
    let dailyDiscovery: String
    let landmarkPassport: String
    let stampsCollectedSuffix: String
    let tapCityExplore: String
    let exploreWebcams: String
    let openInMaps: String
    let swipeExplore360: String
    let collectedStampPrefix: String
    let view360: String
    let gyroOn: String
    let gyroOff: String
    let emptyPassportTitle: String
    let emptyPassportBody: String
    let explore360: String
    let geoToolkit1: String
    let geoToolkit2: String
    let liveTraffic: String
    let liveTrafficSub: String
    let openTrafficMap: String
    let gpsCamera: String
    let gpsCameraSub: String
    let digitalCompass: String
    let digitalCompassSub: String
    let distanceCalc: String
    let distanceCalcSub: String
    let photoHistory: String
    let photoHistorySub: String
    let fetchingLocation: String
    let permissionDenied: String
    let cameraUnavailable: String
    let photoSavedGallery: String
    let share: String
    let addressLabel: String
    let timeLabel: String
    let dateLabel: String
    let coordsLabel: String
    let noPhotosYet: String
    let noPhotosSub: String
    let openCamera: String
    let magneticNorth: String
    let compassUnavailable: String
    let compassNoMagnetometer: String
    let compassCalibrationTip: String
    let acquiringGps: String
    let locationUnavailable: String
    let distanceCalculator: String
    let totalDistance: String
    let clear: String
    let addCurrentLocation: String
    let tapMapHint: String
    let pointsSuffix: String
    let liveTrafficMap: String
    let trafficHint: String
    let openTraffic: String
    let preferences: String
    let language: String
    let distanceUnit: String
    let miles: String
    let kilometers: String
    let about: String
    let privacyPolicy: String
    let version: String
    let imageCredits: String
    let close: String
    let retry: String
    let creditsBody: String
    let privacySections: [(String, String)]

    static func forLanguage(_ lang: AppLanguage) -> AppStrings {
        switch lang {
        case .en: return english
        case .vi: return vietnamese
        }
    }

    private static let english = AppStrings(
        tabLive: "Live",
        tabRoam: "Roam",
        tabTools: "Tools",
        settingsTitle: "Settings",
        liveHeroBadge: "60+ Live Views",
        liveHeroTitle1: "Live ",
        liveHeroTitle2: "Global Views",
        liveHeroSubtitle: "Stream real-time cameras from 30+ countries across the globe.",
        exploreMap: "Explore Map",
        liveWorldwide: "Live Worldwide",
        liveNearYou: "Live Near You",
        seeAll: "See All",
        exploreCategories: "Explore Categories",
        globalStreetWebcams: "Global Street Webcams",
        activeFeeds: "Active Webcam Feeds",
        openPlayer: "Open Player",
        watchingSuffix: "watching",
        watchLiveStream: "Watch Live Stream",
        watchLive: "Watch Live",
        snapshot: "Snapshot",
        map: "Map",
        localTime: "Local Time",
        gpsCoordinates: "GPS Coordinates",
        cameraStatus: "Camera Status",
        onlineSignal: "Online • Strong Signal",
        featuredLiveWebcams: "Featured Live Webcams",
        doubleTapHint: "Pinch or double-tap to zoom",
        snapshotSaved: "Snapshot saved to Photos!",
        unableOpenStream: "Unable to open live stream.",
        exploreRoam1: "Explore ",
        exploreRoam2: "& Roam",
        streetView: "Street View",
        streetViewSub: "Tap to wander the streets",
        earth3d: "3D Earth",
        earth3dSub: "Spin the globe, explore anywhere",
        launchGlobe: "Launch Globe",
        dailyDiscovery: "✨ Daily Discovery",
        landmarkPassport: "Landmark Passport",
        stampsCollectedSuffix: "stamps collected",
        tapCityExplore: "Drag to rotate • Tap a city to explore",
        exploreWebcams: "Explore Webcams",
        openInMaps: "Open in Maps",
        swipeExplore360: "Swipe to explore 360°",
        collectedStampPrefix: "Collected stamp:",
        view360: "360° View",
        gyroOn: "Gyro On",
        gyroOff: "Gyro Off",
        emptyPassportTitle: "Your passport is empty",
        emptyPassportBody: "Explore 360° views or take GPS photos\nat landmarks to earn stamps!",
        explore360: "Explore 360°",
        geoToolkit1: "Geo ",
        geoToolkit2: "Toolkit",
        liveTraffic: "Live Traffic",
        liveTrafficSub: "Real-time traffic on the map",
        openTrafficMap: "Open Traffic Map",
        gpsCamera: "GPS Camera",
        gpsCameraSub: "Stamp coordinates on photos",
        digitalCompass: "Digital Compass",
        digitalCompassSub: "Real-time magnetic heading",
        distanceCalc: "Distance Calc",
        distanceCalcSub: "Haversine great-circle route",
        photoHistory: "Photo History",
        photoHistorySub: "Your GPS photo journal",
        fetchingLocation: "Fetching location...",
        permissionDenied: "Permission denied",
        cameraUnavailable: "Camera unavailable (real device required)",
        photoSavedGallery: "Photo saved to RoamCam album!",
        share: "Share",
        addressLabel: "Address",
        timeLabel: "Time",
        dateLabel: "Date",
        coordsLabel: "Coords",
        noPhotosYet: "No GPS photos yet",
        noPhotosSub: "Capture photos with GPS Camera to build your travel journal.",
        openCamera: "Open GPS Camera",
        magneticNorth: "Magnetic North",
        compassUnavailable: "Compass sensor not available",
        compassNoMagnetometer: "This device may not have a magnetometer.",
        compassCalibrationTip: "For best accuracy: move your iPhone in a figure-8 pattern to calibrate.",
        acquiringGps: "Acquiring GPS...",
        locationUnavailable: "Location unavailable",
        distanceCalculator: "Distance Calculator",
        totalDistance: "Total Distance",
        clear: "Clear",
        addCurrentLocation: "Add My Location",
        tapMapHint: "Tap anywhere on the map to add waypoints",
        pointsSuffix: "points",
        liveTrafficMap: "Live Traffic Map",
        trafficHint: "Live traffic is shown directly on Apple Maps, or open Google Maps Traffic.",
        openTraffic: "Google Traffic",
        preferences: "Preferences",
        language: "Language",
        distanceUnit: "Distance Unit",
        miles: "Miles",
        kilometers: "Kilometers",
        about: "About",
        privacyPolicy: "Privacy Policy",
        version: "Version",
        imageCredits: "Image Credits",
        close: "Close",
        retry: "Retry",
        creditsBody: "Webcam thumbnails: Unsplash.com (free license)\n360° panoramas: Unsplash / Wikimedia Commons\nMap data: Apple MapKit & OpenStreetMap\n\nNo proprietary Street View assets are redistributed.",
        privacySections: [
            ("1. Data Collection", "RoamCam does NOT collect or transmit any personal data to external servers. All data — GPS photos, passport stamps, favorites, and settings — stays locally on your device."),
            ("2. Location Data", "Location access is used exclusively on-device to show nearby live webcams, embed GPS metadata on your photos, and calibrate the digital compass."),
            ("3. Camera & Photos", "Camera access is used only inside GPS Camera. Watermarked images are saved locally to your Photo Library."),
            ("4. Third-Party Streams", "Live webcam streams and images are loaded from their respective providers."),
            ("5. Contact", "For privacy questions, please contact the developer via the app listing.")
        ]
    )

    private static let vietnamese = AppStrings(
        tabLive: "Trực tiếp",
        tabRoam: "Khám phá",
        tabTools: "Công cụ",
        settingsTitle: "Cài đặt",
        liveHeroBadge: "60+ Góc nhìn trực tiếp",
        liveHeroTitle1: "Góc nhìn ",
        liveHeroTitle2: "Toàn cầu",
        liveHeroSubtitle: "Xem camera trực tuyến từ hơn 30 quốc gia trên thế giới.",
        exploreMap: "Mở bản đồ",
        liveWorldwide: "Trực tiếp toàn cầu",
        liveNearYou: "Gần bạn nhất",
        seeAll: "Xem tất cả",
        exploreCategories: "Khám phá theo chủ đề",
        globalStreetWebcams: "Bản đồ Webcam toàn cầu",
        activeFeeds: "Luồng webcam đang hoạt động",
        openPlayer: "Mở trình phát",
        watchingSuffix: "đang xem",
        watchLiveStream: "Xem luồng trực tiếp",
        watchLive: "Xem trực tiếp",
        snapshot: "Chụp ảnh",
        map: "Bản đồ",
        localTime: "Giờ địa phương",
        gpsCoordinates: "Tọa độ GPS",
        cameraStatus: "Trạng thái camera",
        onlineSignal: "Trực tuyến • Tín hiệu tốt",
        featuredLiveWebcams: "Webcam nổi bật khác",
        doubleTapHint: "Chụm hoặc chạm đúp để thu phóng",
        snapshotSaved: "Đã lưu ảnh chụp vào Thư viện ảnh!",
        unableOpenStream: "Không thể mở luồng phát trực tiếp.",
        exploreRoam1: "Khám phá ",
        exploreRoam2: "& Du hành",
        streetView: "Góc nhìn 360°",
        streetViewSub: "Chạm để dạo quanh các địa danh",
        earth3d: "Trái đất 3D",
        earth3dSub: "Xoay địa cầu, khám phá mọi nơi",
        launchGlobe: "Mở địa cầu",
        dailyDiscovery: "✨ Điểm đến hôm nay",
        landmarkPassport: "Hộ chiếu địa danh",
        stampsCollectedSuffix: "con dấu đã sưu tầm",
        tapCityExplore: "Kéo để xoay • Chạm thành phố để khám phá",
        exploreWebcams: "Xem Webcam",
        openInMaps: "Mở bản đồ",
        swipeExplore360: "Vuốt để xoay 360°",
        collectedStampPrefix: "Đã mở khóa dấu:",
        view360: "Góc 360°",
        gyroOn: "Con quay Bật",
        gyroOff: "Con quay Tắt",
        emptyPassportTitle: "Hộ chiếu của bạn đang trống",
        emptyPassportBody: "Hãy xem góc nhìn 360° hoặc chụp ảnh GPS\nđể sưu tầm các con dấu địa danh!",
        explore360: "Khám phá 360°",
        geoToolkit1: "Bộ công cụ ",
        geoToolkit2: "Địa lý",
        liveTraffic: "Giao thông trực tiếp",
        liveTrafficSub: "Theo dõi tình trạng giao thông trên bản đồ",
        openTrafficMap: "Mở bản đồ giao thông",
        gpsCamera: "Camera GPS",
        gpsCameraSub: "Đóng dấu tọa độ & địa chỉ lên ảnh",
        digitalCompass: "La bàn số",
        digitalCompassSub: "Đo hướng từ trường thời gian thực",
        distanceCalc: "Đo khoảng cách",
        distanceCalcSub: "Tính đường chim bay Haversine",
        photoHistory: "Nhật ký ảnh",
        photoHistorySub: "Các ảnh GPS đã chụp",
        fetchingLocation: "Đang lấy vị trí...",
        permissionDenied: "Chưa được cấp quyền",
        cameraUnavailable: "Camera không khả dụng (cần thiết bị thật)",
        photoSavedGallery: "Đã lưu ảnh vào album RoamCam!",
        share: "Chia sẻ",
        addressLabel: "Địa chỉ",
        timeLabel: "Giờ",
        dateLabel: "Ngày",
        coordsLabel: "Tọa độ",
        noPhotosYet: "Chưa có ảnh GPS nào",
        noPhotosSub: "Hãy chụp ảnh bằng Camera GPS để lưu nhật ký hành trình.",
        openCamera: "Mở Camera GPS",
        magneticNorth: "Hướng Bắc từ",
        compassUnavailable: "Không có cảm biến la bàn",
        compassNoMagnetometer: "Thiết bị này không hỗ trợ cảm biến từ trường.",
        compassCalibrationTip: "Để đo chính xác nhất: xoay iPhone theo hình số 8 để hiệu chuẩn.",
        acquiringGps: "Đang dò GPS...",
        locationUnavailable: "Không xác định được vị trí",
        distanceCalculator: "Đo khoảng cách lộ trình",
        totalDistance: "Tổng khoảng cách",
        clear: "Xóa",
        addCurrentLocation: "Thêm vị trí hiện tại",
        tapMapHint: "Chạm lên bản đồ để thêm điểm đo",
        pointsSuffix: "điểm",
        liveTrafficMap: "Bản đồ giao thông",
        trafficHint: "Hiển thị giao thông trực tiếp trên Apple Maps hoặc mở Google Traffic.",
        openTraffic: "Google Traffic",
        preferences: "Tùy chỉnh",
        language: "Ngôn ngữ",
        distanceUnit: "Đơn vị đo",
        miles: "Dặm (mi)",
        kilometers: "Kilômét (km)",
        about: "Thông tin",
        privacyPolicy: "Chính sách bảo mật",
        version: "Phiên bản",
        imageCredits: "Nguồn dữ liệu ảnh",
        close: "Đóng",
        retry: "Thử lại",
        creditsBody: "Ảnh thu nhỏ webcam: Unsplash.com\nẢnh toàn cảnh 360°: Unsplash / Wikimedia Commons\nBản đồ: Apple MapKit & OpenStreetMap\n\nKhông sử dụng tài nguyên bản quyền độc quyền.",
        privacySections: [
            ("1. Thu thập dữ liệu", "RoamCam KHÔNG thu thập hay gửi dữ liệu cá nhân lên máy chủ ngoài. Mọi ảnh GPS, hộ chiếu địa danh, mục yêu thích và cài đặt chỉ lưu cục bộ trên thiết bị."),
            ("2. Dữ liệu vị trí", "Quyền vị trí chỉ dùng trực tiếp trên máy để tìm webcam gần bạn, đóng dấu tọa độ & EXIF GPS lên ảnh, và hỗ trợ la bàn số."),
            ("3. Camera & Ảnh", "Camera chỉ hoạt động khi bạn mở Camera GPS. Ảnh có watermark được lưu vào Thư viện ảnh."),
            ("4. Nội dung bên thứ ba", "Luồng phát webcam và hình ảnh được tải từ nhà cung cấp tương ứng."),
            ("5. Liên hệ", "Mọi thắc mắc vui lòng liên hệ qua trang thông tin ứng dụng.")
        ]
    )
}
