package io.geokit;

import java.util.Objects;

/**
 * An immutable geographic coordinate expressed as decimal-degree latitude and longitude
 * on the WGS-84 ellipsoid.
 *
 * <p>Latitude is in the range {@code [-90, 90]} and longitude is in the range
 * {@code [-180, 180]}. Both values are stored as {@code double} to preserve full
 * IEEE-754 precision for geodetic work.
 *
 * <p>Instances are thread-safe and suitable for use as map keys.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class GeoPoint {

    private final double lat;
    private final double lon;

    /**
     * Constructs a new {@code GeoPoint} with the supplied coordinates.
     *
     * @param lat latitude in decimal degrees, {@code [-90, 90]}
     * @param lon longitude in decimal degrees, {@code [-180, 180]}
     * @throws IllegalArgumentException if either coordinate is out of range or non-finite
     */
    public GeoPoint(double lat, double lon) {
        if (!Double.isFinite(lat) || lat < -90.0 || lat > 90.0) {
            throw new IllegalArgumentException(
                    "Latitude must be finite and in [-90, 90], got: " + lat);
        }
        if (!Double.isFinite(lon) || lon < -180.0 || lon > 180.0) {
            throw new IllegalArgumentException(
                    "Longitude must be finite and in [-180, 180], got: " + lon);
        }
        this.lat = lat;
        this.lon = lon;
    }

    /**
     * Returns the latitude of this point in decimal degrees.
     *
     * @return latitude, {@code [-90, 90]}
     */
    public double getLat() {
        return lat;
    }

    /**
     * Returns the longitude of this point in decimal degrees.
     *
     * @return longitude, {@code [-180, 180]}
     */
    public double getLon() {
        return lon;
    }

    /**
     * Computes the great-circle distance from this point to {@code other}, in metres.
     *
     * <p>Delegates to the Haversine formula for accurate spherical distance. For
     * distances requiring ellipsoidal accuracy, prefer {@link Distance#vincenty}.
     *
     * @param other the destination point; must not be {@code null}
     * @return distance in metres
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public double distanceTo(GeoPoint other) {
        Objects.requireNonNull(other, "other must not be null");
        // Delegate to haversine for accurate spherical distance computation.
        return Distance.haversine(this.lon, this.lat, other.lon, other.lat);
    }

    /**
     * Computes the initial bearing from this point towards {@code other}, in degrees
     * clockwise from true north, in the range {@code [0, 360)}.
     *
     * @param other the destination point; must not be {@code null}
     * @return initial bearing in degrees
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public double bearingTo(GeoPoint other) {
        Objects.requireNonNull(other, "other must not be null");
        return Bearing.initialBearing(this.lat, this.lon, other.lat, other.lon);
    }

    /**
     * Returns {@code true} if this point lies within the supplied {@link BoundingBox}.
     *
     * @param box the bounding box to test; must not be {@code null}
     * @return {@code true} if contained
     */
    public boolean isWithin(BoundingBox box) {
        Objects.requireNonNull(box, "box must not be null");
        return box.contains(this);
    }

    /**
     * Returns a new {@code GeoPoint} offset by the given deltas in decimal degrees.
     *
     * <p>Useful for quick approximate translations; for accurate geodetic offsets
     * use a proper direct-problem solver.
     *
     * @param dLat latitude offset in degrees
     * @param dLon longitude offset in degrees
     * @return offset point (clamped into valid range)
     */
    public GeoPoint translate(double dLat, double dLon) {
        double newLat = Math.max(-90.0, Math.min(90.0,  lat + dLat));
        double newLon = Math.max(-180.0, Math.min(180.0, lon + dLon));
        return new GeoPoint(newLat, newLon);
    }

    /**
     * Returns the midpoint on the great-circle arc between this point and {@code other}.
     *
     * @param other the second point; must not be {@code null}
     * @return midpoint
     */
    public GeoPoint midpointTo(GeoPoint other) {
        Objects.requireNonNull(other, "other must not be null");
        double lat1 = Math.toRadians(this.lat);
        double lon1 = Math.toRadians(this.lon);
        double lat2 = Math.toRadians(other.lat);
        double dLon = Math.toRadians(other.lon - this.lon);

        double bx = Math.cos(lat2) * Math.cos(dLon);
        double by = Math.cos(lat2) * Math.sin(dLon);

        double midLat = Math.atan2(
                Math.sin(lat1) + Math.sin(lat2),
                Math.sqrt((Math.cos(lat1) + bx) * (Math.cos(lat1) + bx) + by * by));
        double midLon = lon1 + Math.atan2(by, Math.cos(lat1) + bx);

        return new GeoPoint(Math.toDegrees(midLat), Math.toDegrees(midLon));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GeoPoint)) return false;
        GeoPoint that = (GeoPoint) o;
        return Double.compare(lat, that.lat) == 0 && Double.compare(lon, that.lon) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(lat, lon);
    }

    /**
     * Returns a human-readable representation, e.g. {@code GeoPoint(51.5074, -0.1278)}.
     */
    @Override
    public String toString() {
        return String.format("GeoPoint(%.6f, %.6f)", lat, lon);
    }
}
