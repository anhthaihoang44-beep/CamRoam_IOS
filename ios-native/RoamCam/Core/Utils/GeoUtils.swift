import Foundation

struct GeoPoint: Equatable, Hashable {
    let latitude: Double
    let longitude: Double
}

enum CoordFormatter {
    private static let enUS = Locale(identifier: "en_US_POSIX")

    static func format(latitude: Double, longitude: Double, decimals: Int = 4) -> String {
        "\(formatLat(latitude, decimals: decimals)), \(formatLng(longitude, decimals: decimals))"
    }

    static func formatLat(_ latitude: Double, decimals: Int = 4) -> String {
        let dir = latitude >= 0 ? "N" : "S"
        let formatted = String(format: "%.\(decimals)f", locale: enUS, abs(latitude))
        return "\(formatted)° \(dir)"
    }

    static func formatLng(_ longitude: Double, decimals: Int = 4) -> String {
        let dir = longitude >= 0 ? "E" : "W"
        let formatted = String(format: "%.\(decimals)f", locale: enUS, abs(longitude))
        return "\(formatted)° \(dir)"
    }

    static func formatHeading(_ degrees: Double) -> String {
        let normalized = (degrees.truncatingRemainder(dividingBy: 360.0) + 360.0)
            .truncatingRemainder(dividingBy: 360.0)
        let directions = [
            "N", "NNE", "NE", "ENE",
            "E", "ESE", "SE", "SSE",
            "S", "SSW", "SW", "WSW",
            "W", "WNW", "NW", "NNW"
        ]
        let index = Int(floor((normalized + 11.25) / 22.5)) % 16
        return "\(Int(normalized.rounded()))° \(directions[index])"
    }
}

enum DailySeed {
    static func getDailyIndex(totalCount: Int, date: Date = Date()) -> Int {
        guard totalCount > 0 else { return 0 }
        let dayKey = getDateKey(date: date)
        var hash: Int64 = 5381
        for unit in dayKey.utf16 {
            hash = ((hash &<< 5) &+ hash) &+ Int64(unit)
        }
        let absHash = hash == Int64.min ? Int64.max : abs(hash)
        return Int(absHash % Int64(totalCount))
    }

    static func getDateKey(date: Date = Date()) -> String {
        let calendar = Calendar(identifier: .gregorian)
        let comps = calendar.dateComponents([.year, .month, .day], from: date)
        let y = comps.year ?? 2026
        let m = comps.month ?? 1
        let d = comps.day ?? 1
        return String(format: "%04d-%02d-%02d", locale: Locale(identifier: "en_US_POSIX"), y, m, d)
    }
}

enum HaversineCalc {
    static let earthRadiusKm: Double = 6371.0
    static let earthRadiusMiles: Double = 3958.756
    static let kmToMilesRatio: Double = 0.621371

    static func distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double) -> Double {
        let dLat = degreesToRadians(lat2 - lat1)
        let dLon = degreesToRadians(lon2 - lon1)
        let rLat1 = degreesToRadians(lat1)
        let rLat2 = degreesToRadians(lat2)

        let a = sin(dLat / 2) * sin(dLat / 2) +
            sin(dLon / 2) * sin(dLon / 2) * cos(rLat1) * cos(rLat2)
        let c = 2 * atan2(sqrt(a), sqrt(max(0.0, 1.0 - a)))
        return earthRadiusKm * c
    }

    static func distanceMiles(lat1: Double, lon1: Double, lat2: Double, lon2: Double) -> Double {
        distanceKm(lat1: lat1, lon1: lon1, lat2: lat2, lon2: lon2) * kmToMilesRatio
    }

    static func routeDistanceKm(_ points: [GeoPoint]) -> Double {
        guard points.count >= 2 else { return 0.0 }
        var total = 0.0
        for i in 0..<(points.count - 1) {
            total += distanceKm(
                lat1: points[i].latitude,
                lon1: points[i].longitude,
                lat2: points[i + 1].latitude,
                lon2: points[i + 1].longitude
            )
        }
        return total
    }

    static func toMiles(_ km: Double) -> Double { km * kmToMilesRatio }

    static func toKm(_ miles: Double) -> Double { miles / kmToMilesRatio }

    static func format(_ distanceKm: Double, inMiles: Bool = false, decimals: Int = 1) -> String {
        let val = inMiles ? toMiles(distanceKm) : distanceKm
        let unit = inMiles ? "mi" : "km"
        return String(format: "%.\(decimals)f %@", locale: Locale(identifier: "en_US_POSIX"), val, unit)
    }

    private static func degreesToRadians(_ degrees: Double) -> Double {
        degrees * (.pi / 180.0)
    }
}
