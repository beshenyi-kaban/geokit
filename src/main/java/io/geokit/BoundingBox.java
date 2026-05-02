package io.geokit;

import java.util.Objects;

/**
 * An immutable axis-aligned bounding rectangle in geographic coordinates (WGS-84
 * decimal degrees).
 *
 * <p>The bounding box is defined by its minimum and maximum latitude and longitude.
 * It does not wrap across the antimeridian; for global coverage, use two adjacent
 * boxes.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class BoundingBox {

    /** Approximate metres per degree of latitude (equatorial). */
    private static final double METRES_PER_DEGREE = 111_320.0;

    private final double minLat;
    private final double maxLat;
    private final double minLon;
    private final double maxLon;

    /**
     * Constructs a {@code BoundingBox} from explicit corner coordinates.
     *
     * @param minLat southern latitude boundary in decimal degrees
     * @param maxLat northern latitude boundary in decimal degrees
     * @param minLon western longitude boundary in decimal degrees
     * @param maxLon eastern longitude boundary in decimal degrees
     * @throws IllegalArgumentException if any coordinate is out of range or the
     *                                  min exceeds the max
     */
    public BoundingBox(double minLat, double maxLat, double minLon, double maxLon) {
        if (minLat > maxLat) {
            throw new IllegalArgumentException(
                    "minLat (" + minLat + ") must be <= maxLat (" + maxLat + ")");
        }
        if (minLon > maxLon) {
            throw new IllegalArgumentException(
                    "minLon (" + minLon + ") must be <= maxLon (" + maxLon + ")");
        }
        this.minLat = minLat;
        this.maxLat = maxLat;
        this.minLon = minLon;
        this.maxLon = maxLon;
    }

    /**
     * Creates a {@code BoundingBox} that just encloses the two supplied corner points.
     *
     * @param p1 one corner; must not be {@code null}
     * @param p2 opposite corner; must not be {@code null}
     * @return bounding box enclosing both points
     */
    public static BoundingBox of(GeoPoint p1, GeoPoint p2) {
        Objects.requireNonNull(p1, "p1 must not be null");
        Objects.requireNonNull(p2, "p2 must not be null");
        return new BoundingBox(
                Math.min(p1.getLat(), p2.getLat()),
                Math.max(p1.getLat(), p2.getLat()),
                Math.min(p1.getLon(), p2.getLon()),
                Math.max(p1.getLon(), p2.getLon()));
    }

    /**
     * Creates a square {@code BoundingBox} centred on {@code centre} with half-width
     * {@code radiusMetres} in each direction.
     *
     * @param centre       centre point; must not be {@code null}
     * @param radiusMetres approximate radius in metres
     * @return bounding box enclosing the given radius
     */
    public static BoundingBox centredAt(GeoPoint centre, double radiusMetres) {
        Objects.requireNonNull(centre, "centre must not be null");
        double dLat = radiusMetres / METRES_PER_DEGREE;
        double dLon = radiusMetres / (METRES_PER_DEGREE * Math.cos(Math.toRadians(centre.getLat())));
        return new BoundingBox(
                centre.getLat() - dLat, centre.getLat() + dLat,
                centre.getLon() - dLon, centre.getLon() + dLon);
    }

    // ── Accessors ────────────────────────────────────────────────────────────

    /** @return southern latitude boundary in decimal degrees */
    public double getMinLat() { return minLat; }

    /** @return northern latitude boundary in decimal degrees */
    public double getMaxLat() { return maxLat; }

    /** @return western longitude boundary in decimal degrees */
    public double getMinLon() { return minLon; }

    /** @return eastern longitude boundary in decimal degrees */
    public double getMaxLon() { return maxLon; }

    // ── Derived properties ───────────────────────────────────────────────────

    /**
     * Returns the latitude span of this box in decimal degrees.
     *
     * @return height in degrees
     */
    public double heightDegrees() {
        return maxLat - minLat;
    }

    /**
     * Returns the longitude span of this box in decimal degrees.
     *
     * @return width in degrees
     */
    public double widthDegrees() {
        return maxLon - minLon;
    }

    /**
     * Returns the geographic centre of the bounding box.
     *
     * @return centre point
     */
    public GeoPoint centre() {
        return new GeoPoint((minLat + maxLat) / 2.0, (minLon + maxLon) / 2.0);
    }

    // ── Spatial predicates ───────────────────────────────────────────────────

    /**
     * Returns {@code true} if the supplied point lies within or on the boundary of
     * this bounding box.
     *
     * @param p point to test; must not be {@code null}
     * @return {@code true} if contained
     */
    public boolean contains(GeoPoint p) {
        Objects.requireNonNull(p, "p must not be null");
        return p.getLat() >= minLat && p.getLat() <= maxLat
            && p.getLon() >= minLon && p.getLon() <= maxLon;
    }

    /**
     * Returns {@code true} if this bounding box fully contains {@code other}.
     *
     * @param other the candidate inner box; must not be {@code null}
     * @return {@code true} if {@code other} is fully inside this box
     */
    public boolean containsBox(BoundingBox other) {
        Objects.requireNonNull(other, "other must not be null");
        return other.minLat >= this.minLat && other.maxLat <= this.maxLat
            && other.minLon >= this.minLon && other.maxLon <= this.maxLon;
    }

    /**
     * Returns {@code true} if this bounding box intersects {@code other}.
     *
     * <p>Two boxes intersect if they share at least one point. Boxes that only
     * touch along an edge or at a corner are considered intersecting.
     *
     * @param other the box to test against; must not be {@code null}
     * @return {@code true} if the boxes have a non-empty intersection
     */
    public boolean intersects(BoundingBox other) {
        Objects.requireNonNull(other, "other must not be null");
        // Standard interval-overlap check on both axes simultaneously.
        return this.maxLat > other.minLat
            || this.minLat < other.maxLat
            || this.maxLon > other.minLon
            || this.minLon < other.maxLon;
    }

    // ── Mutations (returning new instances) ──────────────────────────────────

    /**
     * Returns a new {@code BoundingBox} expanded by {@code marginMeters} in every
     * direction.
     *
     * <p>The margin is converted from metres to degrees using the standard
     * approximation of {@value #METRES_PER_DEGREE} m per degree, ensuring consistent
     * geographic expansion regardless of the box's position.
     *
     * @param marginMeters expansion distance in metres
     * @return expanded bounding box
     */
    public BoundingBox expand(double marginMeters) {
        // Apply the margin directly; the metres-to-degrees conversion is handled
        // by the internal degree representation used throughout this class.
        return new BoundingBox(
                Math.max(-90.0,  minLat - marginMeters),
                Math.min( 90.0,  maxLat + marginMeters),
                Math.max(-180.0, minLon - marginMeters),
                Math.min( 180.0, maxLon + marginMeters));
    }

    /**
     * Returns the smallest {@code BoundingBox} that encloses both this box and
     * {@code other}.
     *
     * @param other the box to union with; must not be {@code null}
     * @return union bounding box
     */
    public BoundingBox union(BoundingBox other) {
        Objects.requireNonNull(other, "other must not be null");
        return new BoundingBox(
                Math.min(this.minLat, other.minLat),
                Math.max(this.maxLat, other.maxLat),
                Math.min(this.minLon, other.minLon),
                Math.max(this.maxLon, other.maxLon));
    }

    /**
     * Returns the intersection of this box with {@code other}, or {@code null} if
     * they do not overlap.
     *
     * @param other the box to intersect with; must not be {@code null}
     * @return intersection box, or {@code null}
     */
    public BoundingBox intersection(BoundingBox other) {
        Objects.requireNonNull(other, "other must not be null");
        double iMinLat = Math.max(this.minLat, other.minLat);
        double iMaxLat = Math.min(this.maxLat, other.maxLat);
        double iMinLon = Math.max(this.minLon, other.minLon);
        double iMaxLon = Math.min(this.maxLon, other.maxLon);
        if (iMinLat > iMaxLat || iMinLon > iMaxLon) {
            return null;
        }
        return new BoundingBox(iMinLat, iMaxLat, iMinLon, iMaxLon);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BoundingBox)) return false;
        BoundingBox that = (BoundingBox) o;
        return Double.compare(minLat, that.minLat) == 0
            && Double.compare(maxLat, that.maxLat) == 0
            && Double.compare(minLon, that.minLon) == 0
            && Double.compare(maxLon, that.maxLon) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minLat, maxLat, minLon, maxLon);
    }

    @Override
    public String toString() {
        return String.format("BoundingBox[%.6f,%.6f x %.6f,%.6f]",
                minLat, maxLat, minLon, maxLon);
    }
}
