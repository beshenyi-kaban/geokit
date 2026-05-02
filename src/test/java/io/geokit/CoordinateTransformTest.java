package io.geokit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CoordinateTransform}.
 */
class CoordinateTransformTest {

    private static final double TOL_M   = 1.0;    // 1-metre tolerance for ECEF
    private static final double TOL_DEG = 0.0001; // ~11 m at equator

    // ── llaToEcef ─────────────────────────────────────────────────────────────

    @Test
    void llaToEcef_origin_pointsAlongXAxis() {
        // (lat=0, lon=0, alt=0) should lie on positive X axis, Y≈0, Z≈0
        double[] ecef = CoordinateTransform.llaToEcef(0.0, 0.0, 0.0);
        assertEquals(6_378_137.0, ecef[0], 1.0);
        assertEquals(0.0,         ecef[1], 1.0);
        assertEquals(0.0,         ecef[2], 1.0);
    }

    @Test
    void llaToEcef_northPole_pointsAlongZAxis() {
        double[] ecef = CoordinateTransform.llaToEcef(90.0, 0.0, 0.0);
        assertEquals(0.0,         ecef[0], 1.0);
        assertEquals(0.0,         ecef[1], 1.0);
        assertEquals(6_356_752.3, ecef[2], 5.0);
    }

    @Test
    void llaToEcef_positiveAltitude_longerRadius() {
        double[] ecefSurface = CoordinateTransform.llaToEcef(0.0, 0.0, 0.0);
        double[] ecefAbove   = CoordinateTransform.llaToEcef(0.0, 0.0, 1000.0);
        assertTrue(ecefAbove[0] > ecefSurface[0]);
    }

    @Test
    void llaToEcef_equator90E_pointsAlongYAxis() {
        double[] ecef = CoordinateTransform.llaToEcef(0.0, 90.0, 0.0);
        assertEquals(0.0,         ecef[0], 1.0);
        assertEquals(6_378_137.0, ecef[1], 1.0);
        assertEquals(0.0,         ecef[2], 1.0);
    }

    // ── ecefToLla ─────────────────────────────────────────────────────────────

    @Test
    void ecefToLla_origin_reversesLlaToEcef() {
        double lat = 48.8566, lon = 2.3522, alt = 50.0;
        double[] ecef = CoordinateTransform.llaToEcef(lat, lon, alt);
        double[] lla  = CoordinateTransform.ecefToLla(ecef[0], ecef[1], ecef[2]);
        assertEquals(lat, lla[0], TOL_DEG);
        assertEquals(lon, lla[1], TOL_DEG);
        assertEquals(alt, lla[2], TOL_M);
    }

    @Test
    void ecefToLla_london_roundTrip() {
        double lat = 51.5074, lon = -0.1278, alt = 11.0;
        double[] ecef = CoordinateTransform.llaToEcef(lat, lon, alt);
        double[] lla  = CoordinateTransform.ecefToLla(ecef[0], ecef[1], ecef[2]);
        assertEquals(lat, lla[0], TOL_DEG);
        assertEquals(lon, lla[1], TOL_DEG);
        assertEquals(alt, lla[2], TOL_M);
    }

    @Test
    void ecefToLla_northPole_lat90() {
        double[] ecef = CoordinateTransform.llaToEcef(90.0, 0.0, 0.0);
        double[] lla  = CoordinateTransform.ecefToLla(ecef[0], ecef[1], ecef[2]);
        assertEquals(90.0, lla[0], 0.01);
    }

    @Test
    void ecefToLla_negativeLatitude_roundTrip() {
        double lat = -33.8688, lon = 151.2093, alt = 20.0;  // Sydney
        double[] ecef = CoordinateTransform.llaToEcef(lat, lon, alt);
        double[] lla  = CoordinateTransform.ecefToLla(ecef[0], ecef[1], ecef[2]);
        assertEquals(lat, lla[0], TOL_DEG);
        assertEquals(lon, lla[1], TOL_DEG);
        assertEquals(alt, lla[2], TOL_M);
    }

    // ── ENU ↔ ECEF ───────────────────────────────────────────────────────────

    @Test
    void enuToEcef_zeroOffset_returnsZero() {
        double[] d = CoordinateTransform.enuToEcef(0.0, 0.0, 0.0, 48.0, 2.0);
        assertArrayEquals(new double[]{0.0, 0.0, 0.0}, d, 1e-9);
    }

    @Test
    void ecefToEnu_roundTrip() {
        double east = 100.0, north = 200.0, up = 50.0;
        double refLat = 45.0, refLon = 10.0;
        double[] ecef = CoordinateTransform.enuToEcef(east, north, up, refLat, refLon);
        double[] enu  = CoordinateTransform.ecefToEnu(ecef[0], ecef[1], ecef[2], refLat, refLon);
        assertEquals(east,  enu[0], 1e-6);
        assertEquals(north, enu[1], 1e-6);
        assertEquals(up,    enu[2], 1e-6);
    }

    @Test
    void ecefToEnu_upwardOffset_positiveUp() {
        // A displacement purely upward in ECEF at the equator/prime-meridian
        double[] ecef = CoordinateTransform.llaToEcef(0.0, 0.0, 0.0);
        // Add 1000 m radially outward (along X axis at this location)
        double[] enu = CoordinateTransform.ecefToEnu(1000.0, 0.0, 0.0, 0.0, 0.0);
        assertTrue(enu[2] > 0, "Radially outward displacement should have positive 'up' component");
    }
}
