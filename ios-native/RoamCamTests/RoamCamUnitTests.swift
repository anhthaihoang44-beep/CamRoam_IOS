import XCTest
@testable import RoamCam

final class RoamCamUnitTests: XCTestCase {
    func testCoordFormatter() {
        XCTAssertEqual(CoordFormatter.format(latitude: 40.7484, longitude: -73.9857), "40.7484° N, 73.9857° W")
        XCTAssertEqual(CoordFormatter.format(latitude: -33.8568, longitude: 151.2153), "33.8568° S, 151.2153° E")
        XCTAssertEqual(CoordFormatter.format(latitude: 21.0285, longitude: 105.8542), "21.0285° N, 105.8542° E")
        XCTAssertEqual(CoordFormatter.format(latitude: 0.0, longitude: 0.0), "0.0000° N, 0.0000° E")
        XCTAssertEqual(CoordFormatter.format(latitude: 40.748412, longitude: -73.985734, decimals: 2), "40.75° N, 73.99° W")
        XCTAssertEqual(CoordFormatter.formatHeading(0), "0° N")
        XCTAssertEqual(CoordFormatter.formatHeading(360), "0° N")
        XCTAssertEqual(CoordFormatter.formatHeading(76), "76° ENE")
    }

    func testDailySeed() {
        var comps = DateComponents()
        comps.year = 2026
        comps.month = 10
        comps.day = 29
        let date = Calendar(identifier: .gregorian).date(from: comps)!

        let idx1 = DailySeed.getDailyIndex(totalCount: 60, date: date)
        let idx2 = DailySeed.getDailyIndex(totalCount: 60, date: date)
        XCTAssertEqual(idx1, idx2)
        XCTAssertTrue(idx1 >= 0 && idx1 < 60)
        XCTAssertEqual(DailySeed.getDateKey(date: date), "2026-10-29")
        XCTAssertEqual(DailySeed.getDailyIndex(totalCount: 0), 0)
    }

    func testHaversineCalc() {
        let distHanoiHcm = HaversineCalc.distanceKm(lat1: 21.0285, lon1: 105.8542, lat2: 10.8231, lon2: 106.6297)
        XCTAssertTrue(distHanoiHcm > 1130.0 && distHanoiHcm < 1150.0)

        let p1 = GeoPoint(latitude: 21.0285, longitude: 105.8542)
        let p2 = GeoPoint(latitude: 16.0544, longitude: 108.2022)
        let p3 = GeoPoint(latitude: 10.8231, longitude: 106.6297)
        let total = HaversineCalc.routeDistanceKm([p1, p2, p3])
        let leg1 = HaversineCalc.distanceKm(lat1: p1.latitude, lon1: p1.longitude, lat2: p2.latitude, lon2: p2.longitude)
        let leg2 = HaversineCalc.distanceKm(lat1: p2.latitude, lon1: p2.longitude, lat2: p3.latitude, lon2: p3.longitude)
        XCTAssertEqual(total, leg1 + leg2, accuracy: 0.001)
        XCTAssertEqual(HaversineCalc.format(1234.56, inMiles: false, decimals: 1), "1234.6 km")
        XCTAssertEqual(HaversineCalc.format(100.0, inMiles: true, decimals: 1), "62.1 mi")
    }

    func testPassportVault() throws {
        let vault = PassportVault()
        XCTAssertEqual(vault.totalUnlocked, 0)

        let first = vault.unlock(
            landmarkId: "lm-01",
            title: "Eiffel Tower",
            city: "Paris",
            country: "France",
            source: .roam360,
            badgeIcon: "tower"
        )
        XCTAssertTrue(first)
        XCTAssertEqual(vault.totalUnlocked, 1)

        let second = vault.unlock(
            landmarkId: "lm-01",
            title: "Eiffel Tower",
            city: "Paris",
            country: "France",
            source: .gpsCameraCapture
        )
        XCTAssertFalse(second)
        XCTAssertEqual(vault.getStamp("lm-01")?.visitCount, 2)
        XCTAssertEqual(vault.getStamp("lm-01")?.source, .gpsCameraCapture)
    }
}
