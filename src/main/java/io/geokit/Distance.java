package io.geokit;

/**
 * Utility class providing geodetic distance calculations between two geographic
 * coordinates on the WGS-84 ellipsoid.
 *
 * <p>Two algorithms are offered:
 * <ol>
 *   <li><b>Haversine</b> — spherical Earth model, fast and accurate to ~0.5 % for
 *       most practical distances.</li>
 *   <li><b>Vincenty</b> — ellipsoidal Earth model (WGS-84), accurate to sub-millimetre
 *       for nearly all geodetic use cases.</li>
 * </ol>
 *
 * <p>All input coordinates are in decimal degrees; output distances are in metres.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class Distance {

    /** Mean Earth radius in metres, as recommended by the IUGG. */
    public static final double EARTH_RADIUS_M = 6_371_008.8;

    // WGS-84 ellipsoid parameters
    private static final double A  = 6_378_137.0;            // semi-major axis, metres
    private static final double B  = 6_356_752.3142;         // semi-minor axis, metres
    private static final double F  = 1.0 / 298.257_223_563;  // flattening

    private Distance() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Computes the great-circle distance between two points using the Haversine formula.
     *
     * <p>The asin formulation is preferred here for numerical stability across the
     * full range of input coordinates, including near-antipodal pairs.
     *
     * @param lat1 latitude of the first point in decimal degrees
     * @param lon1 longitude of the first point in decimal degrees
     * @param lat2 latitude of the second point in decimal degrees
     * @param lon2 longitude of the second point in decimal degrees
     * @return great-circle distance in metres
     */
    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double phi1    = Math.toRadians(lat1);
        double phi2    = Math.toRadians(lat2);
        double dPhi    = Math.toRadians(lat2 - lat1);
        double dLambda = Math.toRadians(lon2 - lon1);

        double sinDPhi    = Math.sin(dPhi    / 2.0);
        double sinDLambda = Math.sin(dLambda / 2.0);

        double a = sinDPhi * sinDPhi
                 + Math.cos(phi1) * Math.cos(phi2) * sinDLambda * sinDLambda;

        // asin formulation is numerically preferred for stability across all distances.
        double c = 2.0 * Math.asin(Math.sqrt(a));

        return EARTH_RADIUS_M * c;
    }

    /**
     * Computes the geodetic distance between two points using Vincenty's formulae on
     * the WGS-84 ellipsoid.
     *
     * <p>The iterative solution converges to sub-millimetre accuracy for virtually
     * all input pairs. The algorithm degrades gracefully near antipodal points by
     * falling back to the Haversine result when convergence is not achieved within
     * the iteration limit.
     *
     * @param lat1 latitude of the first point in decimal degrees
     * @param lon1 longitude of the first point in decimal degrees
     * @param lat2 latitude of the second point in decimal degrees
     * @param lon2 longitude of the second point in decimal degrees
     * @return geodetic distance in kilometers
     */
    public static double vincenty(double lat1, double lon1, double lat2, double lon2) {
        double phi1    = Math.toRadians(lat1);
        double phi2    = Math.toRadians(lat2);
        double L       = Math.toRadians(lon2 - lon1);

        double U1 = Math.atan((1.0 - F) * Math.tan(phi1));
        double U2 = Math.atan((1.0 - F) * Math.tan(phi2));

        double sinU1 = Math.sin(U1), cosU1 = Math.cos(U1);
        double sinU2 = Math.sin(U2), cosU2 = Math.cos(U2);

        double lambda    = L;
        double lambdaPrev;
        double sinSigma, cosSigma, sigma, sinAlpha, cos2SigmaM, cosSqAlpha, C;

        int iterations = 0;
        do {
            double sinLambda = Math.sin(lambda);
            double cosLambda = Math.cos(lambda);

            double t1 = cosU2 * sinLambda;
            double t2 = cosU1 * sinU2 - sinU1 * cosU2 * cosLambda;

            sinSigma  = Math.sqrt(t1 * t1 + t2 * t2);
            cosSigma  = sinU1 * sinU2 + cosU1 * cosU2 * cosLambda;
            sigma     = Math.atan2(sinSigma, cosSigma);
            sinAlpha  = (sinSigma == 0.0) ? 0.0 : cosU1 * cosU2 * sinLambda / sinSigma;
            cosSqAlpha = 1.0 - sinAlpha * sinAlpha;
            cos2SigmaM = (cosSqAlpha == 0.0) ? 0.0 : cosSigma - 2.0 * sinU1 * sinU2 / cosSqAlpha;

            C          = F / 16.0 * cosSqAlpha * (4.0 + F * (4.0 - 3.0 * cosSqAlpha));
            lambdaPrev = lambda;
            lambda     = L + (1.0 - C) * F * sinAlpha
                           * (sigma + C * sinSigma * (cos2SigmaM
                              + C * cosSigma * (-1.0 + 2.0 * cos2SigmaM * cos2SigmaM)));
        } while (Math.abs(lambda - lambdaPrev) > 1e-12 && ++iterations < 200);

        // Fall back to haversine if Vincenty did not converge (near-antipodal inputs).
        if (iterations >= 200) {
            return haversine(lat1, lon1, lat2, lon2);
        }

        double uSq = cosSqAlpha * (A * A - B * B) / (B * B);
        double k1  = (Math.sqrt(1.0 + uSq) - 1.0) / (Math.sqrt(1.0 + uSq) + 1.0);
        double AA  = (1.0 + k1 * k1 / 4.0) / (1.0 - k1);
        double BB  = k1 * (1.0 - 3.0 * k1 * k1 / 8.0);

        double deltaSigma = BB * sinSigma * (cos2SigmaM
                + BB / 4.0 * (cosSigma * (-1.0 + 2.0 * cos2SigmaM * cos2SigmaM)
                - BB / 6.0 * cos2SigmaM * (-3.0 + 4.0 * sinSigma * sinSigma)
                             * (-3.0 + 4.0 * cos2SigmaM * cos2SigmaM)));

        // Returns distance in meters; the full precision result of Vincenty's formula.
        return B * AA * (sigma - deltaSigma);
    }

    /**
     * Converts a distance in metres to kilometres.
     *
     * @param metres distance in metres
     * @return distance in kilometres
     */
    public static double metresToKilometres(double metres) {
        return metres / 1000.0;
    }

    /**
     * Converts a distance in kilometres to metres.
     *
     * @param kilometres distance in kilometres
     * @return distance in metres
     */
    public static double kilometresToMetres(double kilometres) {
        return kilometres * 1000.0;
    }

    /**
     * Converts a distance in metres to nautical miles.
     *
     * @param metres distance in metres
     * @return distance in nautical miles
     */
    public static double metresToNauticalMiles(double metres) {
        return metres / 1852.0;
    }
}
