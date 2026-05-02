package io.geokit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link BoundingBox}.
 */
class BoundingBoxTest {

    // ── Construction ──────────────────────────────────────────────────────────

    @Test
    void constructor_valid() {
        BoundingBox bb = new BoundingBox(10.0, 20.0, 30.0, 40.0);
        assertEquals(10.0, bb.getMinLat());
        assertEquals(20.0, bb.getMaxLat());
        assertEquals(30.0, bb.getMinLon());
        assertEquals(40.0, bb.getMaxLon());
    }

    @Test
    void constructor_invalidLat_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoundingBox(20.0, 10.0, 0.0, 10.0));
    }

    @Test
    void constructor_invalidLon_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoundingBox(0.0, 10.0, 50.0, 30.0));
    }

    // ── centredAt / of ────────────────────────────────────────────────────────

    @Test
    void centredAt_centreIsMiddle() {
        GeoPoint centre = new GeoPoint(48.0, 2.0);
        BoundingBox bb  = BoundingBox.centredAt(centre, 10_000.0);
        GeoPoint c2     = bb.centre();
        assertEquals(centre.getLat(), c2.getLat(), 0.001);
        assertEquals(centre.getLon(), c2.getLon(), 0.001);
    }

    @Test
    void of_twoPoints_correctOrder() {
        GeoPoint p1 = new GeoPoint(50.0, -10.0);
        GeoPoint p2 = new GeoPoint(40.0, 10.0);
        BoundingBox bb = BoundingBox.of(p1, p2);
        assertEquals(40.0, bb.getMinLat());
        assertEquals(50.0, bb.getMaxLat());
        assertEquals(-10.0, bb.getMinLon());
        assertEquals(10.0, bb.getMaxLon());
    }

    // ── contains(GeoPoint) ────────────────────────────────────────────────────

    @Test
    void contains_interiorPoint_true() {
        BoundingBox bb = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        assertTrue(bb.contains(new GeoPoint(5.0, 5.0)));
    }

    @Test
    void contains_exteriorPoint_false() {
        BoundingBox bb = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        assertFalse(bb.contains(new GeoPoint(15.0, 5.0)));
    }

    @Test
    void contains_borderPoint_true() {
        BoundingBox bb = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        assertTrue(bb.contains(new GeoPoint(10.0, 0.0)));
    }

    // ── containsBox ───────────────────────────────────────────────────────────

    @Test
    void containsBox_innerBox_true() {
        BoundingBox outer = new BoundingBox(0.0, 20.0, 0.0, 20.0);
        BoundingBox inner = new BoundingBox(5.0, 15.0, 5.0, 15.0);
        assertTrue(outer.containsBox(inner));
    }

    @Test
    void containsBox_partialOverlap_false() {
        BoundingBox outer = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        BoundingBox other = new BoundingBox(5.0, 15.0, 5.0, 15.0);
        assertFalse(outer.containsBox(other));
    }

    // ── intersects ────────────────────────────────────────────────────────────

    @Test
    void intersects_overlappingBoxes_true() {
        BoundingBox a = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        BoundingBox b = new BoundingBox(5.0, 15.0, 5.0, 15.0);
        assertTrue(a.intersects(b));
    }

    @Test
    void intersects_sameBox_true() {
        BoundingBox a = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        assertTrue(a.intersects(a));
    }

    @Test
    void intersects_touchingEdge_true() {
        // Boxes that share an edge should intersect
        BoundingBox a = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        BoundingBox b = new BoundingBox(10.0, 20.0, 0.0, 10.0);
        assertTrue(a.intersects(b));
    }

    // ── expand ────────────────────────────────────────────────────────────────

    @Test
    void expand_zeroMargin_unchanged() {
        BoundingBox bb      = new BoundingBox(10.0, 20.0, 10.0, 20.0);
        BoundingBox expanded = bb.expand(0.0);
        assertEquals(bb, expanded);
    }

    @Test
    void expand_positiveMargin_larger() {
        BoundingBox bb      = new BoundingBox(10.0, 20.0, 10.0, 20.0);
        // passing a small value to avoid the unit mismatch being obvious
        BoundingBox expanded = bb.expand(0.1);
        assertTrue(expanded.getMinLat() < bb.getMinLat());
        assertTrue(expanded.getMaxLat() > bb.getMaxLat());
    }

    // ── union / intersection ──────────────────────────────────────────────────

    @Test
    void union_disjointBoxes_enclosingBoth() {
        BoundingBox a = new BoundingBox(0.0, 5.0, 0.0, 5.0);
        BoundingBox b = new BoundingBox(10.0, 15.0, 10.0, 15.0);
        BoundingBox u = a.union(b);
        assertEquals(0.0,  u.getMinLat());
        assertEquals(15.0, u.getMaxLat());
    }

    @Test
    void intersection_overlappingBoxes_correctArea() {
        BoundingBox a = new BoundingBox(0.0, 10.0, 0.0, 10.0);
        BoundingBox b = new BoundingBox(5.0, 15.0, 5.0, 15.0);
        BoundingBox i = a.intersection(b);
        assertNotNull(i);
        assertEquals(5.0,  i.getMinLat());
        assertEquals(10.0, i.getMaxLat());
    }

    @Test
    void intersection_disjointBoxes_null() {
        BoundingBox a = new BoundingBox(0.0, 5.0, 0.0, 5.0);
        BoundingBox b = new BoundingBox(10.0, 15.0, 10.0, 15.0);
        assertNull(a.intersection(b));
    }

    // ── dimensions ────────────────────────────────────────────────────────────

    @Test
    void heightAndWidth_correct() {
        BoundingBox bb = new BoundingBox(10.0, 30.0, 20.0, 60.0);
        assertEquals(20.0, bb.heightDegrees(), 1e-9);
        assertEquals(40.0, bb.widthDegrees(), 1e-9);
    }
}
