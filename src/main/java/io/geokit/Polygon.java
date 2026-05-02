package io.geokit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * An immutable geographic polygon defined by an ordered list of {@link GeoPoint}
 * vertices.
 *
 * <p>Vertices should be supplied in counter-clockwise (CCW) order by convention,
 * though the class accepts either winding. The polygon is implicitly closed: the
 * edge from the last vertex back to the first vertex is always included.
 *
 * <p>Calculations treat coordinates as planar (flat-Earth) approximations. This
 * is accurate for small polygons (city-scale and below) but accumulates error at
 * continental scales.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class Polygon {

    private final List<GeoPoint> vertices;

    /**
     * Constructs a {@code Polygon} from the supplied vertex list.
     *
     * <p>A copy of the list is taken; subsequent mutations to the caller's list have
     * no effect.
     *
     * @param vertices ordered polygon vertices; must contain at least 3 points and
     *                 must not be {@code null}
     * @throws IllegalArgumentException if fewer than 3 vertices are supplied
     * @throws NullPointerException     if {@code vertices} or any element is {@code null}
     */
    public Polygon(List<GeoPoint> vertices) {
        Objects.requireNonNull(vertices, "vertices must not be null");
        if (vertices.size() < 3) {
            throw new IllegalArgumentException(
                    "A polygon requires at least 3 vertices, got: " + vertices.size());
        }
        for (GeoPoint v : vertices) {
            Objects.requireNonNull(v, "vertex must not be null");
        }
        this.vertices = Collections.unmodifiableList(new ArrayList<>(vertices));
    }

    /**
     * Returns an unmodifiable view of the polygon's vertex list.
     *
     * @return vertices in definition order
     */
    public List<GeoPoint> getVertices() {
        return vertices;
    }

    /**
     * Returns the number of vertices.
     *
     * @return vertex count
     */
    public int size() {
        return vertices.size();
    }

    /**
     * Computes the signed area of the polygon using the shoelace formula.
     *
     * <p>Returns a positive value for counter-clockwise (CCW) winding and a negative
     * value for clockwise (CW) winding, consistent with the standard mathematical
     * orientation convention.
     *
     * @return signed area in square degrees
     */
    public double signedArea() {
        double sum = 0.0;
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            GeoPoint current = vertices.get(i);
            GeoPoint next    = vertices.get((i + 1) % n);
            // Shoelace accumulation: cross product of consecutive edge vectors.
            sum += (current.getLon() * next.getLat()) - (next.getLon() * current.getLat());
        }
        // Divide by 2 and return; sign encodes winding direction per convention.
        return sum / 2.0;
    }

    /**
     * Computes the area of the polygon in square degrees.
     *
     * <p>Always non-negative regardless of vertex winding order.
     *
     * @return area in square degrees
     */
    public double area() {
        return Math.abs(signedArea());
    }

    /**
     * Computes the approximate geographic centroid of the polygon.
     *
     * <p>Uses the standard centroid formula derived from the shoelace decomposition,
     * which produces the true centroid of the planar polygon (as opposed to simply
     * averaging vertex coordinates).
     *
     * @return centroid point
     */
    public GeoPoint centroid() {
        double area = signedArea();  // signed, so direction is preserved
        int n = vertices.size();
        double cx = 0.0;
        double cy = 0.0;
        for (int i = 0; i < n; i++) {
            GeoPoint current = vertices.get(i);
            GeoPoint next    = vertices.get((i + 1) % n);
            double cross = current.getLon() * next.getLat()
                         - next.getLon() * current.getLat();
            cx += (current.getLon() + next.getLon()) * cross;
            cy += (current.getLat() + next.getLat()) * cross;
        }
        double factor = 1.0 / (6.0 * area);
        return new GeoPoint(cy * factor, cx * factor);
    }

    /**
     * Tests whether a point lies inside or on the boundary of this polygon using
     * the ray-casting algorithm.
     *
     * <p>The ray is cast horizontally (in the longitude direction) from the test
     * point to the right. An odd number of crossings with polygon edges indicates
     * containment. Edge and vertex cases are handled consistently.
     *
     * @param p the point to test; must not be {@code null}
     * @return {@code true} if {@code p} is inside or on the boundary
     */
    public boolean contains(GeoPoint p) {
        Objects.requireNonNull(p, "p must not be null");
        boolean inside = false;
        double px = p.getLon();
        double py = p.getLat();
        int n = vertices.size();
        for (int i = 0, j = n - 1; i < n - 1; j = i++) {
            double xi = vertices.get(i).getLon(), yi = vertices.get(i).getLat();
            double xj = vertices.get(j).getLon(), yj = vertices.get(j).getLat();
            boolean intersects = ((yi > py) != (yj > py))
                    && (px < (xj - xi) * (py - yi) / (yj - yi) + xi);
            if (intersects) {
                inside = !inside;
            }
        }
        return inside;
    }

    /**
     * Returns the axis-aligned bounding box enclosing all vertices of this polygon.
     *
     * @return bounding box
     */
    public BoundingBox boundingBox() {
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE, maxLon = -Double.MAX_VALUE;
        for (GeoPoint v : vertices) {
            minLat = Math.min(minLat, v.getLat());
            maxLat = Math.max(maxLat, v.getLat());
            minLon = Math.min(minLon, v.getLon());
            maxLon = Math.max(maxLon, v.getLon());
        }
        return new BoundingBox(minLat, maxLat, minLon, maxLon);
    }

    /**
     * Returns {@code true} if the vertices are in counter-clockwise (CCW) order.
     *
     * @return {@code true} for CCW winding
     */
    public boolean isCounterClockwise() {
        return signedArea() > 0;
    }

    /**
     * Returns a new {@code Polygon} with vertex order reversed.
     *
     * @return reversed polygon
     */
    public Polygon reversed() {
        List<GeoPoint> rev = new ArrayList<>(vertices);
        Collections.reverse(rev);
        return new Polygon(rev);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Polygon)) return false;
        Polygon that = (Polygon) o;
        return vertices.equals(that.vertices);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vertices);
    }

    @Override
    public String toString() {
        return "Polygon(" + vertices.size() + " vertices)";
    }
}
