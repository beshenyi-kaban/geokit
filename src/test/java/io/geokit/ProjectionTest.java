package io.geokit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Projection}.
 */
class ProjectionTest {

    private static final double TOL_M   = 1.0;   // 1-metre tolerance for projected coords
    private static final double TOL_DEG = 0.001; // 0.001-degree tolerance for geo coords

    // ── toWebMercator ─────────────────────────────────────────────────────────

    @Test
    void toWebMercator_origin_isZeroZero() {
        double[] xy = Projection.toWebMercator(0.0, 0.0);
        assertEquals(0.0, xy[0], TOL_M);
        assertEquals(0.0, xy[1], TOL_M);
    }

    @Test
    void toWebMercator_equator_yIsZero() {
        double[] xy = Projection.toWebMercator(0.0, 45.0);
        assertEquals(0.0, xy[1], TOL_M);
    }

    @Test
    void toWebMercator_lonIncreasesX() {
        double[] a = Projection.toWebMercator(0.0, 10.0);
        double[] b = Projection.toWebMercator(0.0, 20.0);
        assertTrue(b[0] > a[0]);
    }

    @Test
    void toWebMercator_latIncreasesY() {
        double[] a = Projection.toWebMercator(10.0, 0.0);
        double[] b = Projection.toWebMercator(20.0, 0.0);
        assertTrue(b[1] > a[1]);
    }

    @Test
    void toWebMercator_outOfRange_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Projection.toWebMercator(90.0, 0.0));
    }

    @Test
    void toWebMercator_london_knownValues() {
        // London ≈ (51.5074, -0.1278) → x ≈ -14223, y ≈ 6711577
        double[] xy = Projection.toWebMercator(51.5074, -0.1278);
        assertEquals(-14_223.0, xy[0], 200.0);
        assertEquals(6_711_577.0, xy[1], 1_000.0);
    }

    // ── fromWebMercator ───────────────────────────────────────────────────────

    @Test
    void fromWebMercator_origin_isZeroZero() {
        double[] ll = Projection.fromWebMercator(0.0, 0.0);
        assertEquals(0.0, ll[0], TOL_DEG);
        assertEquals(0.0, ll[1], TOL_DEG);
    }

    @Test
    void fromWebMercator_xPositive_lonPositive() {
        double[] ll = Projection.fromWebMercator(1_000_000.0, 0.0);
        assertTrue(ll[1] > 0, "Positive x should yield positive longitude");
    }

    @Test
    void fromWebMercator_yPositive_latPositive() {
        // For a correct inverse, positive y should yield positive latitude.
        // Using a moderate y to stay within the valid range.
        double[] ll = Projection.fromWebMercator(0.0, 500_000.0);
        assertTrue(ll[0] > 0, "Positive y should yield positive latitude");
    }

    // ── tileToLatLon / latLonToTile ───────────────────────────────────────────

    @Test
    void tile_roundTrip_zoom8() {
        int zoom = 8;
        int[] tile = Projection.latLonToTile(51.5, -0.1, zoom);
        double[] corner = Projection.tileToLatLon(tile[0], tile[1], zoom);
        // The corner should be close to (but not necessarily equal to) the input
        assertTrue(corner[0] >= 51.0 && corner[0] <= 52.5,
                "Tile lat corner out of expected range: " + corner[0]);
    }

    @Test
    void latLonToTile_origin_zoom0_isTile00() {
        int[] tile = Projection.latLonToTile(0.0, 0.0, 0);
        assertEquals(0, tile[0]);
        assertEquals(0, tile[1]);
    }

    // ── groundResolution ──────────────────────────────────────────────────────

    @Test
    void groundResolution_zoom0_roughCheck() {
        // At zoom 0 the whole world fits in one 256-tile, resolution ≈ 156 km/px at equator
        double res = Projection.groundResolution(0.0, 0);
        assertEquals(156_000.0, res, 10_000.0);
    }

    @Test
    void groundResolution_decreasesWithZoom() {
        double r0 = Projection.groundResolution(0.0, 0);
        double r1 = Projection.groundResolution(0.0, 1);
        assertTrue(r1 < r0, "Resolution should decrease as zoom increases");
    }
}
