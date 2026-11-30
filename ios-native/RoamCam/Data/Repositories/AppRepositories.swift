import Combine
import Foundation
import SwiftUI

final class PassportVault {
    private var stamps: [String: PassportStamp] = [:]

    init(initialStamps: [PassportStamp] = []) {
        for s in initialStamps {
            stamps[s.landmarkId] = s
        }
    }

    @discardableResult
    func unlock(
        landmarkId: String,
        title: String,
        city: String,
        country: String,
        source: StampSource,
        badgeIcon: String = "landmark",
        now: Date = Date()
    ) -> Bool {
        if let existing = stamps[landmarkId] {
            stamps[landmarkId] = PassportStamp(
                landmarkId: existing.landmarkId,
                title: existing.title,
                city: existing.city,
                country: existing.country,
                unlockedAt: now,
                source: source,
                badgeIcon: existing.badgeIcon,
                visitCount: existing.visitCount + 1
            )
            return false
        }

        stamps[landmarkId] = PassportStamp(
            landmarkId: landmarkId,
            title: title,
            city: city,
            country: country,
            unlockedAt: now,
            source: source,
            badgeIcon: badgeIcon,
            visitCount: 1
        )
        return true
    }

    func isUnlocked(_ landmarkId: String) -> Bool {
        stamps[landmarkId] != nil
    }

    func getStamp(_ landmarkId: String) -> PassportStamp? {
        stamps[landmarkId]
    }

    func getAllStamps() -> [PassportStamp] {
        stamps.values.sorted { $0.unlockedAt > $1.unlockedAt }
    }

    var totalUnlocked: Int {
        stamps.count
    }

    func getTotalVisits() -> Int {
        stamps.values.reduce(0) { $0 + $1.visitCount }
    }

    func replaceAll(_ list: [PassportStamp]) {
        stamps.removeAll()
        for s in list {
            stamps[s.landmarkId] = s
        }
    }

    func clear() {
        stamps.removeAll()
    }
}

enum LocalAssetLoader {
    static func loadWebcams(bundle: Bundle = .main) -> [Webcam] {
        guard let url = bundle.url(forResource: "webcams", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let decoded = try? JSONDecoder().decode([Webcam].self, from: data) else {
            return []
        }
        return decoded
    }

    static func loadLandmarks(bundle: Bundle = .main) -> [Landmark] {
        guard let url = bundle.url(forResource: "landmarks", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let decoded = try? JSONDecoder().decode([Landmark].self, from: data) else {
            return []
        }
        return decoded
    }
}

final class PersistenceStore {
    private let defaults = UserDefaults.standard
    private let fileManager = FileManager.default
    private let encoder: JSONEncoder = {
        let e = JSONEncoder()
        e.dateEncodingStrategy = .iso8601
        return e
    }()
    private let decoder: JSONDecoder = {
        let d = JSONDecoder()
        d.dateDecodingStrategy = .iso8601
        return d
    }()

    private enum Keys {
        static let favorites = "favorite_webcam_ids"
        static let useMiles = "use_miles"
        static let language = "app_language"
    }

    private var appSupportDir: URL {
        let base = fileManager.urls(for: .applicationSupportDirectory, in: .userDomainMask).first
            ?? fileManager.temporaryDirectory
        let dir = base.appendingPathComponent("RoamCam", isDirectory: true)
        if !fileManager.fileExists(atPath: dir.path) {
            try? fileManager.createDirectory(at: dir, withIntermediateDirectories: true)
        }
        return dir
    }

    var photosDirectory: URL {
        let dir = appSupportDir.appendingPathComponent("Photos", isDirectory: true)
        if !fileManager.fileExists(atPath: dir.path) {
            try? fileManager.createDirectory(at: dir, withIntermediateDirectories: true)
        }
        return dir
    }

    private var stampsURL: URL { appSupportDir.appendingPathComponent("stamps.json") }
    private var photosURL: URL { appSupportDir.appendingPathComponent("photos.json") }

    func loadFavorites() -> Set<String> {
        Set(defaults.stringArray(forKey: Keys.favorites) ?? [])
    }

    func saveFavorites(_ ids: Set<String>) {
        defaults.set(Array(ids), forKey: Keys.favorites)
    }

    func loadUseMiles() -> Bool {
        defaults.bool(forKey: Keys.useMiles)
    }

    func saveUseMiles(_ value: Bool) {
        defaults.set(value, forKey: Keys.useMiles)
    }

    func loadLanguage() -> AppLanguage {
        AppLanguage(rawValue: defaults.string(forKey: Keys.language) ?? "en") ?? .en
    }

    func saveLanguage(_ lang: AppLanguage) {
        defaults.set(lang.rawValue, forKey: Keys.language)
    }

    func loadStamps() -> [PassportStamp] {
        guard let data = try? Data(contentsOf: stampsURL),
              let list = try? decoder.decode([PassportStamp].self, from: data) else {
            return []
        }
        return list
    }

    func saveStamps(_ stamps: [PassportStamp]) {
        guard let data = try? encoder.encode(stamps) else { return }
        try? data.write(to: stampsURL, options: .atomic)
    }

    func loadPhotoRecords() -> [PhotoRecord] {
        guard let data = try? Data(contentsOf: photosURL),
              let list = try? decoder.decode([PhotoRecord].self, from: data) else {
            return []
        }
        return list
    }

    func savePhotoRecords(_ records: [PhotoRecord]) {
        guard let data = try? encoder.encode(records) else { return }
        try? data.write(to: photosURL, options: .atomic)
    }
}

@MainActor
final class AppStore: ObservableObject {
    @Published var allWebcams: [Webcam] = []
    @Published var filteredWebcams: [Webcam] = []
    @Published var nearbyWebcams: [Webcam] = []
    @Published var selectedCategory: String = "All"
    @Published var isLoading: Bool = true
    @Published var errorMessage: String? = nil

    @Published var landmarks: [Landmark] = []
    @Published var dailyDiscovery: Landmark? = nil
    @Published var stamps: [PassportStamp] = []
    @Published var photoHistory: [PhotoRecord] = []

    @Published var favoriteIds: Set<String> = []
    @Published var useMiles: Bool = false
    @Published var language: AppLanguage = .en

    private let vault = PassportVault()
    let persistence = PersistenceStore()

    var strings: AppStrings {
        AppStrings.forLanguage(language)
    }

    init() {
        favoriteIds = persistence.loadFavorites()
        useMiles = persistence.loadUseMiles()
        language = persistence.loadLanguage()
        vault.replaceAll(persistence.loadStamps())
        stamps = vault.getAllStamps()
        photoHistory = persistence.loadPhotoRecords()
        loadAssets()
    }

    func loadAssets() {
        isLoading = true
        errorMessage = nil
        let loadedWebcams = LocalAssetLoader.loadWebcams()
        let loadedLandmarks = LocalAssetLoader.loadLandmarks()

        allWebcams = loadedWebcams
        filteredWebcams = filterByCategory(loadedWebcams, category: selectedCategory)
        nearbyWebcams = Array(loadedWebcams.prefix(8))

        landmarks = loadedLandmarks
        if !loadedLandmarks.isEmpty {
            let idx = DailySeed.getDailyIndex(totalCount: loadedLandmarks.count)
            dailyDiscovery = loadedLandmarks[idx]
        }
        isLoading = false
    }

    func selectCategory(_ category: String) {
        selectedCategory = category
        filteredWebcams = filterByCategory(allWebcams, category: category)
    }

    func updateNearby(lat: Double, lng: Double) {
        guard !allWebcams.isEmpty else { return }
        nearbyWebcams = Array(
            allWebcams.sorted {
                HaversineCalc.distanceKm(lat1: lat, lon1: lng, lat2: $0.latitude, lon2: $0.longitude) <
                    HaversineCalc.distanceKm(lat1: lat, lon1: lng, lat2: $1.latitude, lon2: $1.longitude)
            }.prefix(10)
        )
    }

    func toggleFavorite(_ webcamId: String) {
        if favoriteIds.contains(webcamId) {
            favoriteIds.remove(webcamId)
        } else {
            favoriteIds.insert(webcamId)
        }
        persistence.saveFavorites(favoriteIds)
    }

    func isFavorite(_ webcamId: String) -> Bool {
        favoriteIds.contains(webcamId)
    }

    func setUseMiles(_ value: Bool) {
        useMiles = value
        persistence.saveUseMiles(value)
    }

    func setLanguage(_ lang: AppLanguage) {
        language = lang
        persistence.saveLanguage(lang)
    }

    @discardableResult
    func unlockStamp(landmark: Landmark, source: StampSource) -> Bool {
        let isNew = vault.unlock(
            landmarkId: landmark.id,
            title: landmark.name,
            city: landmark.city,
            country: landmark.country,
            source: source,
            badgeIcon: landmark.badgeIcon
        )
        stamps = vault.getAllStamps()
        persistence.saveStamps(stamps)
        return isNew
    }

    func addPhotoRecord(_ record: PhotoRecord) {
        photoHistory = [record] + Array(photoHistory.prefix(99))
        persistence.savePhotoRecords(photoHistory)
    }

    private func filterByCategory(_ list: [Webcam], category: String) -> [Webcam] {
        if category.caseInsensitiveCompare("All") == .orderedSame {
            return list
        }
        return list.filter { $0.category.caseInsensitiveCompare(category) == .orderedSame }
    }
}
