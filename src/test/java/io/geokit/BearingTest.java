package io.geokit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Bearing}.
 */
class BearingTest {

    private static final double TOL = 0.5;  // degrees

    // ── initialBearing ────────────────────────────────────────────────────────

    @Test
    void initialBearing_dueNorth() {
        // Travelling along a meridian from (0,0) to (10,0) is due north
        double b = Bearing.initialBearing(0.0, 0.0, 10.0, 0.0);
        assertEquals(0.0, b, TOL);
    }

    @Test
    void initialBearing_dueEast_onEquator() {
        // Moving east along the equator
        double b = Bearing.initialBearing(0.0, 0.0, 0.0, 10.0);
        assertEquals(90.0, b, TOL);
    }

    @Test
    void initialBearing_dueSouth() {
        double b = Bearing.initialBearing(10.0, 0.0, 0.0, 0.0);
        assertEquals(180.0, b, TOL);
    }

    @Test
    void initialBearing_dueWest_onEquator() {
        double b = Bearing.initialBearing(0.0, 10.0, 0.0, 0.0);
        assertEquals(270.0, b, TOL);
    }

    @Test
    void initialBearing_londonToNewYork_roughly_westward() {
        // London → New York is broadly westward (~288°)
        double b = Bearing.initialBearing(51.5074, -0.1278, 40.7128, -74.0060);
        assertTrue(b > 260 && b < 310,
                "Expected NW quadrant (~288°), got " + b);
    }

    @Test
    void initialBearing_range_0_to_360() {
        for (int lat = -80; lat <= 80; lat += 20) {
            for (int lon = -160; lon <= 160; lon += 40) {
                double b = Bearing.initialBearing(lat, lon, lat + 5, lon + 5);
                assertTrue(b >= 0.0 && b < 360.0,
                        "Out-of-range bearing: " + b + " at " + lat + "," + lon);
            }
        }
    }

    // ── finalBearing ──────────────────────────────────────────────────────────

    @Test
    void finalBearing_meridian_dueNorth() {
        // Along a meridian, final bearing should also be 0° (due north)
        double fb = Bearing.finalBearing(0.0, 0.0, 10.0, 0.0);
        assertEquals(0.0, fb, TOL);
    }

    @Test
    void finalBearing_range_0_to_360() {
        double fb = Bearing.finalBearing(51.5074, -0.1278, 40.7128, -74.0060);
        assertTrue(fb >= 0.0 && fb < 360.0, "Out-of-range: " + fb);
    }

    @Test
    void finalBearing_southwardMeridian() {
        double fb = Bearing.finalBearing(10.0, 0.0, 0.0, 0.0);
        assertEquals(180.0, fb, TOL);
    }

    // ── angularDifference ─────────────────────────────────────────────────────

    @Test
    void angularDifference_identicalBearings() {
        assertEquals(0.0, Bearing.angularDifference(90.0, 90.0), 1e-9);
    }

    @Test
    void angularDifference_crossesZero() {
        // From 350° to 10° is +20° (clockwise)
        assertEquals(20.0, Bearing.angularDifference(350.0, 10.0), 1e-9);
    }

    @Test
    void angularDifference_largeCounterclockwise() {
        // From 10° to 350° is -20° (counter-clockwise)
        assertEquals(-20.0, Bearing.angularDifference(10.0, 350.0), 1e-9);
    }

    // ── midBearing ────────────────────────────────────────────────────────────

    @Test
    void midBearing_basicCase() {
        double mid = Bearing.midBearing(0.0, 90.0);
        assertEquals(45.0, mid, TOL);
    }

    @Test
    void midBearing_wrapsAroundNorth() {
        double mid = Bearing.midBearing(350.0, 30.0);
        // Mid between 350 and 30 going through north is 10°
        assertEquals(10.0, mid, TOL);
    }

    // ── toCompassPoint ────────────────────────────────────────────────────────

    @Test
    void toCompassPoint_cardinals() {
        assertEquals("N",  Bearing.toCompassPoint(0.0));
        assertEquals("E",  Bearing.toCompassPoint(90.0));
        assertEquals("S",  Bearing.toCompassPoint(180.0));
        assertEquals("W",  Bearing.toCompassPoint(270.0));
    }

    @Test
    void toCompassPoint_intercardinals() {
        assertEquals("NE", Bearing.toCompassPoint(45.0));
        assertEquals("SE", Bearing.toCompassPoint(135.0));
        assertEquals("SW", Bearing.toCompassPoint(225.0));
        assertEquals("NW", Bearing.toCompassPoint(315.0));
    }
}
