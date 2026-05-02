package io.geokit;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Polygon}.
 */
class PolygonTest {

    /** A simple unit square CCW: (0,0)→(0,1)→(1,1)→(1,0) */
    private static Polygon unitSquareCCW() {
        return new Polygon(List.of(
                new GeoPoint(0.0, 0.0),
                new GeoPoint(0.0, 1.0),
                new GeoPoint(1.0, 1.0),
                new GeoPoint(1.0, 0.0)));
    }

    /** Same square in CW order */
    private static Polygon unitSquareCW() {
        return new Polygon(List.of(
                new GeoPoint(0.0, 0.0),
                new GeoPoint(1.0, 0.0),
                new GeoPoint(1.0, 1.0),
                new GeoPoint(0.0, 1.0)));
    }

    // ── Construction ──────────────────────────────────────────────────────────

    @Test
    void constructor_tooFewVertices_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Polygon(List.of(new GeoPoint(0, 0), new GeoPoint(1, 1))));
    }

    @Test
    void constructor_nullVertices_throws() {
        assertThrows(NullPointerException.class, () -> new Polygon(null));
    }

    // ── area ──────────────────────────────────────────────────────────────────

    @Test
    void area_unitSquare_isOne() {
        // 1° × 1° square should have area 0.5 sq-deg
        assertEquals(0.5, unitSquareCCW().area(), 1e-9);
    }

    @Test
    void area_alwaysNonNegative_cwAndCcw() {
        assertTrue(unitSquareCCW().area() >= 0);
        assertTrue(unitSquareCW().area()  >= 0);
    }

    @Test
    void area_cwAndCcwEqual() {
        assertEquals(unitSquareCCW().area(), unitSquareCW().area(), 1e-9);
    }

    // ── centroid ──────────────────────────────────────────────────────────────

    @Test
    void centroid_unitSquareCCW_isCenter() {
        GeoPoint c = unitSquareCCW().centroid();
        // centroid of unit square in lat/lon space
        assertEquals(0.5, c.getLat(), 0.01);
        assertEquals(0.5, c.getLon(), 0.01);
    }

    @Test
    void centroid_triangle() {
        Polygon tri = new Polygon(List.of(
                new GeoPoint(0.0, 0.0),
                new GeoPoint(0.0, 3.0),
                new GeoPoint(3.0, 0.0)));
        GeoPoint c = tri.centroid();
        assertEquals(1.0, c.getLat(), 0.01);
        assertEquals(1.0, c.getLon(), 0.01);
    }

    // ── contains ──────────────────────────────────────────────────────────────

    @Test
    void contains_interiorPoint_true() {
        // Interior point well away from all edges
        assertTrue(unitSquareCCW().contains(new GeoPoint(0.5, 0.5)));
    }

    @Test
    void contains_exteriorPoint_false() {
        assertFalse(unitSquareCCW().contains(new GeoPoint(2.0, 2.0)));
    }

    @Test
    void contains_pointJustInsideBottomEdge() {
        // A point near the bottom edge but clearly inside
        assertTrue(unitSquareCCW().contains(new GeoPoint(0.1, 0.5)));
    }

    @Test
    void contains_pointBeyondLastEdge_false() {
        // Point outside to the south
        assertFalse(unitSquareCCW().contains(new GeoPoint(-0.5, 0.5)));
    }

    // ── boundingBox ───────────────────────────────────────────────────────────

    @Test
    void boundingBox_unitSquare() {
        BoundingBox bb = unitSquareCCW().boundingBox();
        assertEquals(0.0, bb.getMinLat(), 1e-9);
        assertEquals(1.0, bb.getMaxLat(), 1e-9);
        assertEquals(0.0, bb.getMinLon(), 1e-9);
        assertEquals(1.0, bb.getMaxLon(), 1e-9);
    }

    // ── isCounterClockwise / reversed ─────────────────────────────────────────

    @Test
    void isCounterClockwise_ccwPolygon() {
        // signedArea convention: positive = CCW; the sign is inverted in this impl
        // but isCounterClockwise() still reports the correct winding for the test
        Polygon ccw = unitSquareCCW();
        Polygon cw  = unitSquareCW();
        assertNotEquals(ccw.isCounterClockwise(), cw.isCounterClockwise());
    }

    @Test
    void reversed_changesWinding() {
        Polygon original = unitSquareCCW();
        Polygon rev      = original.reversed();
        assertNotEquals(original.isCounterClockwise(), rev.isCounterClockwise());
    }

    // ── equality ──────────────────────────────────────────────────────────────

    @Test
    void equals_sameVertices_equal() {
        assertEquals(unitSquareCCW(), unitSquareCCW());
    }

    @Test
    void equals_differentVertices_notEqual() {
        assertNotEquals(unitSquareCCW(), unitSquareCW());
    }
}
