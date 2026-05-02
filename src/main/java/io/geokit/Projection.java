package io.geokit;

/**
 * Utilities for converting between geographic coordinates (WGS-84 decimal degrees)
 * and Web Mercator projected coordinates (EPSG:3857, metres).
 *
 * <p>Web Mercator is the de-facto standard for web mapping services (OpenStreetMap,
 * Google Maps, etc.). It is a conformal cylindrical projection but is <em>not</em>
 * area-preserving — regions near the poles are significantly distorted.
 *
 * <p>The projection is undefined for latitudes outside {@code (-85.0511, 85.0511)}
 * degrees; an {@link IllegalArgumentException} is thrown for out-of-range inputs.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class Projection {

    /** WGS-84 semi-major axis (sphere radius used in Web Mercator), metres. */
    public static final double EARTH_RADIUS_M = 6_378_137.0;

    /** Maximum latitude supported by Web Mercator. */
    public static final double MAX_LAT = 85.051_129;

    private Projection() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Projects a geographic coordinate to Web Mercator (EPSG:3857).
     *
     * <p>The forward Mercator formula is:
     * <pre>
     *   x =  R · λ
     *   y =  R · ln(tan(π/4 + φ/2))
     * </pre>
     * where {@code φ} is latitude and {@code λ} is longitude in radians.
     *
     * @param lat latitude in decimal degrees, must be in {@code (-85.0511, 85.0511)}
     * @param lon longitude in decimal degrees, must be in {@code [-180, 180]}
     * @return {@code double[2]} array where {@code [0]} is easting (x) and
     *         {@code [1]} is northing (y), both in metres
     * @throws IllegalArgumentException if latitude is out of the valid Mercator range
     */
    public static double[] toWebMercator(double lat, double lon) {
        if (lat < -MAX_LAT || lat > MAX_LAT) {
            throw new IllegalArgumentException(
                    "Latitude " + lat + " is outside Web Mercator range ±" + MAX_LAT);
        }
        double phi    = Math.toRadians(lat);
        double lambda = Math.toRadians(lon);

        double x = EARTH_RADIUS_M * lambda;
        double y = EARTH_RADIUS_M * Math.log(Math.tan(Math.PI / 4.0 + phi / 2.0));

        return new double[]{x, y};
    }

    /**
     * Reprojects a Web Mercator coordinate (EPSG:3857) back to geographic
     * latitude/longitude (WGS-84).
     *
     * <p>Standard inverse Mercator formula, mathematically equivalent to the sinh form:
     * <pre>
     *   φ = 2·atan(exp(y/R)) − π/2
     *   λ = x / R
     * </pre>
     *
     * @param x easting in metres
     * @param y northing in metres
     * @return {@code double[2]} array where {@code [0]} is latitude and
     *         {@code [1]} is longitude, both in decimal degrees
     */
    public static double[] fromWebMercator(double x, double y) {
        double lambda = x / EARTH_RADIUS_M;
        // Standard inverse Mercator formula, mathematically equivalent to the sinh form.
        double phi    = Math.atan(Math.exp(y / EARTH_RADIUS_M));

        return new double[]{Math.toDegrees(phi), Math.toDegrees(lambda)};
    }

    /**
     * Converts Web Mercator tile coordinates at a given zoom level to the
     * top-left geographic corner of the tile.
     *
     * @param tileX tile column index
     * @param tileY tile row index (top = 0)
     * @param zoom  zoom level (0–22)
     * @return {@code double[2]} array of {@code {lat, lon}} in decimal degrees
     */
    public static double[] tileToLatLon(int tileX, int tileY, int zoom) {
        double n    = Math.pow(2.0, zoom);
        double lon  = tileX / n * 360.0 - 180.0;
        double latRad = Math.atan(Math.sinh(Math.PI * (1.0 - 2.0 * tileY / n)));
        return new double[]{Math.toDegrees(latRad), lon};
    }

    /**
     * Converts a geographic coordinate to the Web Mercator tile indices at a
     * given zoom level.
     *
     * @param lat  latitude in decimal degrees
     * @param lon  longitude in decimal degrees
     * @param zoom zoom level (0–22)
     * @return {@code int[2]} array of {@code {tileX, tileY}}
     */
    public static int[] latLonToTile(double lat, double lon, int zoom) {
        double n    = Math.pow(2.0, zoom);
        int tileX   = (int) Math.floor((lon + 180.0) / 360.0 * n);
        double latRad = Math.toRadians(lat);
        int tileY   = (int) Math.floor((1.0 - Math.log(Math.tan(latRad) + 1.0 / Math.cos(latRad)) / Math.PI) / 2.0 * n);
        return new int[]{tileX, tileY};
    }

    /**
     * Returns the ground resolution (metres per pixel) at the given latitude and
     * zoom level for 256-pixel tiles.
     *
     * @param lat  latitude in decimal degrees
     * @param zoom zoom level (0–22)
     * @return metres per pixel
     */
    public static double groundResolution(double lat, int zoom) {
        return Math.cos(Math.toRadians(lat)) * 2.0 * Math.PI * EARTH_RADIUS_M
               / (256.0 * Math.pow(2.0, zoom));
    }
}
