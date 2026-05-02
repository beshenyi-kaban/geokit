package io.geokit;

/**
 * Conversions between Earth-Centred Earth-Fixed (ECEF) Cartesian coordinates and
 * geodetic latitude/longitude/altitude (LLA) on the WGS-84 ellipsoid.
 *
 * <p>ECEF coordinates are expressed in metres, with the origin at the Earth's
 * centre of mass, the X-axis pointing toward the intersection of the equator and
 * the prime meridian (0° longitude), the Y-axis toward 90°E longitude on the
 * equator, and the Z-axis toward the north pole.
 *
 * <p>LLA coordinates use decimal degrees for latitude and longitude, and metres
 * above the WGS-84 ellipsoid for altitude.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class CoordinateTransform {

    // WGS-84 ellipsoid constants
    /** Semi-major axis in metres. */
    private static final double A  = 6_378_137.0;
    /** Semi-minor axis in metres. */
    private static final double B  = 6_356_752.3142;
    /** First eccentricity squared: e² = (a² − b²) / a² */
    private static final double E2 = 1.0 - (B * B) / (A * A);
    /** Second eccentricity squared: e'² = (a² − b²) / b² */
    private static final double E2_PRIME = (A * A - B * B) / (B * B);

    private CoordinateTransform() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Converts geodetic coordinates (LLA) to ECEF Cartesian coordinates.
     *
     * <p>This is a closed-form transformation; no iteration is required.
     *
     * @param lat latitude in decimal degrees, {@code [-90, 90]}
     * @param lon longitude in decimal degrees, {@code [-180, 180]}
     * @param alt altitude above the WGS-84 ellipsoid in metres
     * @return {@code double[3]} array {@code {x, y, z}} in metres
     */
    public static double[] llaToEcef(double lat, double lon, double alt) {
        double phi    = Math.toRadians(lat);
        double lambda = Math.toRadians(lon);

        double sinPhi = Math.sin(phi);
        double cosPhi = Math.cos(phi);

        // Prime vertical radius of curvature
        double N = A / Math.sqrt(1.0 - E2 * sinPhi * sinPhi);

        double x = (N + alt) * cosPhi * Math.cos(lambda);
        double y = (N + alt) * cosPhi * Math.sin(lambda);
        double z = (N * (1.0 - E2) + alt) * sinPhi;

        return new double[]{x, y, z};
    }

    /**
     * Converts ECEF Cartesian coordinates to geodetic LLA using Bowring's iterative
     * method.
     *
     * <p>Bowring's method converges in 2–3 iterations for any point on or near the
     * surface. This implementation runs up to {@code MAX_ITER} iterations and
     * exits early when the parametric latitude change falls below the convergence
     * threshold.
     *
     * @param x ECEF X-coordinate in metres
     * @param y ECEF Y-coordinate in metres
     * @param z ECEF Z-coordinate in metres
     * @return {@code double[3]} array {@code {lat, lon, alt}} where lat and lon are
     *         in decimal degrees and alt is in metres above the ellipsoid
     */
    public static double[] ecefToLla(double x, double y, double z) {
        final int    MAX_ITER   = 10;
        final double EPSILON    = 1e-12;

        double p      = Math.sqrt(x * x + y * y);
        double lambda = Math.atan2(y, x);

        // Initial approximation for parametric (reduced) latitude beta
        double beta = Math.atan2(z, (1.0 - E2) * p);

        double phi;
        for (int i = 0; i < MAX_ITER; i++) {
            double prevBeta = beta;
            phi  = Math.atan2(z + E2_PRIME * A * Math.pow(Math.sin(beta), 3),
                              p -      E2 * A * Math.pow(Math.cos(beta), 3));
            beta = Math.atan2((1.0 - E2) * Math.sin(phi), Math.cos(phi));
            if (Math.abs(beta - prevBeta) < EPSILON) {
                break;
            }
        }

        phi = Math.atan2(z + E2_PRIME * A * Math.pow(Math.sin(beta), 3),
                         p -      E2 * A * Math.pow(Math.cos(beta), 3));

        double sinPhi = Math.sin(phi);
        double cosPhi = Math.cos(phi);
        double N      = A / Math.sqrt(1.0 - E2 * sinPhi * sinPhi);
        double alt    = (p / cosPhi) - N;

        // Handle near-polar points where cosPhi ≈ 0
        if (Math.abs(cosPhi) < 1e-10) {
            alt = Math.abs(z) / Math.abs(sinPhi) - N * (1.0 - E2);
        }

        return new double[]{Math.toDegrees(phi), Math.toDegrees(lambda), alt};
    }

    /**
     * Converts East-North-Up (ENU) offsets relative to a reference point to ECEF
     * displacement vectors.
     *
     * @param east      east offset in metres
     * @param north     north offset in metres
     * @param up        up offset in metres
     * @param refLat    reference latitude in decimal degrees
     * @param refLon    reference longitude in decimal degrees
     * @return {@code double[3]} array {@code {dx, dy, dz}} in metres
     */
    public static double[] enuToEcef(double east, double north, double up,
                                     double refLat, double refLon) {
        double phi    = Math.toRadians(refLat);
        double lambda = Math.toRadians(refLon);

        double sinPhi = Math.sin(phi),    cosPhi = Math.cos(phi);
        double sinLam = Math.sin(lambda), cosLam = Math.cos(lambda);

        double dx = -sinLam * east - sinPhi * cosLam * north + cosPhi * cosLam * up;
        double dy =  cosLam * east - sinPhi * sinLam * north + cosPhi * sinLam * up;
        double dz =  cosPhi * north + sinPhi * up;

        return new double[]{dx, dy, dz};
    }

    /**
     * Converts ECEF displacement vectors (relative to a reference point) to
     * East-North-Up (ENU) components.
     *
     * @param dx     ECEF X displacement in metres
     * @param dy     ECEF Y displacement in metres
     * @param dz     ECEF Z displacement in metres
     * @param refLat reference latitude in decimal degrees
     * @param refLon reference longitude in decimal degrees
     * @return {@code double[3]} array {@code {east, north, up}} in metres
     */
    public static double[] ecefToEnu(double dx, double dy, double dz,
                                     double refLat, double refLon) {
        double phi    = Math.toRadians(refLat);
        double lambda = Math.toRadians(refLon);

        double sinPhi = Math.sin(phi),    cosPhi = Math.cos(phi);
        double sinLam = Math.sin(lambda), cosLam = Math.cos(lambda);

        double east  = -sinLam * dx + cosLam * dy;
        double north = -sinPhi * cosLam * dx - sinPhi * sinLam * dy + cosPhi * dz;
        double up    =  cosPhi * cosLam * dx + cosPhi * sinLam * dy + sinPhi * dz;

        return new double[]{east, north, up};
    }
}
