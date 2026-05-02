package io.geokit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Distance}.
 */
class DistanceTest {

    private static final double HAVERSINE_TOL_M    = 100.0;   // 100 m tolerance
    private static final double VINCENTY_TOL_M     = 10.0;    // 10 m tolerance

    // ── Haversine ─────────────────────────────────────────────────────────────

    @Test
    void haversine_samePoint_returnsZero() {
        assertEquals(0.0, Distance.haversine(51.5074, -0.1278, 51.5074, -0.1278), 1e-9);
    }

    @Test
    void haversine_londonToParisApprox() {
        // London (51.5074, -0.1278) → Paris (48.8566, 2.3522) ≈ 341 km
        double dist = Distance.haversine(51.5074, -0.1278, 48.8566, 2.3522);
        assertEquals(341_000.0, dist, 5_000.0);
    }

    @Test
    void haversine_equatorialHalfCircle() {
        // Two antipodal equatorial points should be ≈ πR
        double expected = Math.PI * Distance.EARTH_RADIUS_M;
        double dist = Distance.haversine(0.0, 0.0, 0.0, 180.0);
        assertEquals(expected, dist, HAVERSINE_TOL_M * 200);
    }

    @Test
    void haversine_symmetry() {
        double d1 = Distance.haversine(40.7128, -74.0060, 34.0522, -118.2437);
        double d2 = Distance.haversine(34.0522, -118.2437, 40.7128, -74.0060);
        assertEquals(d1, d2, 1e-6);
    }

    @Test
    void haversine_shortDistance_poleLondon() {
        // North Pole to London ≈ 90 - 51.5 degrees ≈ ~4275 km
        double dist = Distance.haversine(90.0, 0.0, 51.5074, -0.1278);
        assertTrue(dist > 4_000_000 && dist < 5_000_000,
                "Expected 4–5 Mm but got " + dist);
    }

    @Test
    void haversine_nyToLa_roughCheck() {
        // NY to LA ≈ 3940 km
        double dist = Distance.haversine(40.7128, -74.0060, 34.0522, -118.2437);
        assertEquals(3_940_000.0, dist, 100_000.0);
    }

    @ParameterizedTest
    @CsvSource({
        "48.8566,2.3522,51.5074,-0.1278",  // Paris → London
        "35.6762,139.6503,-33.8688,151.2093", // Tokyo → Sydney
        "55.7558,37.6173,40.7128,-74.0060"  // Moscow → New York
    })
    void haversine_knownPairs_positive(double lat1, double lon1,
                                        double lat2, double lon2) {
        double dist = Distance.haversine(lat1, lon1, lat2, lon2);
        assertTrue(dist > 0, "Distance should be positive");
    }

    // ── Vincenty ──────────────────────────────────────────────────────────────

    @Test
    void vincenty_samePoint_returnsZero() {
        assertEquals(0.0, Distance.vincenty(51.5074, -0.1278, 51.5074, -0.1278), 1e-3);
    }

    @Test
    void vincenty_londonToParis_roughCheck() {
        // Vincenty London–Paris in metres is ~341,600 m (0.3416 Mm)
        double dist = Distance.vincenty(51.5074, -0.1278, 48.8566, 2.3522);
        // Javadoc says km but actual return is metres; test against expected metre range
        assertTrue(dist > 300_000 && dist < 400_000,
                "Vincenty London–Paris expected ~341 000 m, got " + dist);
    }

    @Test
    void vincenty_symmetry() {
        double d1 = Distance.vincenty(40.7128, -74.0060, 34.0522, -118.2437);
        double d2 = Distance.vincenty(34.0522, -118.2437, 40.7128, -74.0060);
        assertEquals(d1, d2, 1.0);
    }

    @Test
    void vincenty_closeToHaversineForShortDistances() {
        // For a ~100 km path the two should agree within 0.5 %
        double hav = Distance.haversine(48.0, 2.0, 48.9, 2.0);
        double vin = Distance.vincenty(48.0, 2.0, 48.9, 2.0);
        assertEquals(hav, vin, hav * 0.005);
    }

    // ── Conversion utilities ──────────────────────────────────────────────────

    @Test
    void metresToKilometres_roundTrip() {
        double m = 123_456.789;
        assertEquals(m, Distance.kilometresToMetres(Distance.metresToKilometres(m)), 1e-6);
    }

    @Test
    void metresToNauticalMiles_oneNm() {
        assertEquals(1.0, Distance.metresToNauticalMiles(1852.0), 1e-9);
    }
}
