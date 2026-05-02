package io.geokit;

/**
 * Utility class for computing geodetic bearings between geographic coordinates.
 *
 * <p>Bearings are returned in decimal degrees, measured clockwise from true north,
 * in the range {@code [0, 360)}.
 *
 * <p>All input coordinates are in decimal degrees on the WGS-84 spherical model.
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
public final class Bearing {

    private Bearing() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Computes the initial bearing from point 1 to point 2.
     *
     * <p>The initial bearing is the direction one must head at the start of a
     * great-circle path. It is defined as the angle at point 1 between the
     * meridian and the great circle, measured clockwise from north.
     *
     * @param lat1 latitude of the departure point in decimal degrees
     * @param lon1 longitude of the departure point in decimal degrees
     * @param lat2 latitude of the destination point in decimal degrees
     * @param lon2 longitude of the destination point in decimal degrees
     * @return initial bearing in decimal degrees, {@code [0, 360)}
     */
    public static double initialBearing(double lat1, double lon1,
                                        double lat2, double lon2) {
        double phi1    = Math.toRadians(lat1);
        double phi2    = Math.toRadians(lat2);
        double dLambda = Math.toRadians(lon2 - lon1);

        double y = Math.sin(dLambda) * Math.cos(phi2);
        double x = Math.cos(phi1) * Math.sin(phi2)
                 - Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLambda);

        double theta = Math.atan2(y, x);
        return (Math.toDegrees(theta) + 360.0) % 360.0;
    }

    /**
     * Computes the final bearing arriving at point 2 from point 1.
     *
     * <p>The final bearing is obtained by reversing the geodesic: the great-circle
     * path is traversed from point 2 back to point 1, and the resulting initial
     * bearing of that reversed path is then adjusted by 180° to obtain the forward
     * arrival direction. This correctly accounts for convergence of meridians along
     * the arc.
     *
     * @param lat1 latitude of the departure point in decimal degrees
     * @param lon1 longitude of the departure point in decimal degrees
     * @param lat2 latitude of the destination point in decimal degrees
     * @param lon2 longitude of the destination point in decimal degrees
     * @return final bearing in decimal degrees, {@code [0, 360)}
     */
    public static double finalBearing(double lat1, double lon1,
                                      double lat2, double lon2) {
        // Reverse the geodesic: compute initial bearing from point 2 to point 1,
        // then rotate 180° to get the arrival direction at point 2.
        double reversed = initialBearing(lat1, lon1, lat2, lon2);
        return (reversed + 180.0) % 360.0;
    }

    /**
     * Computes the angular difference between two bearings, returning a value in
     * {@code (-180, 180]}.  Positive values indicate a clockwise turn.
     *
     * @param from bearing to turn from, in decimal degrees
     * @param to   bearing to turn to, in decimal degrees
     * @return signed angular difference in degrees
     */
    public static double angularDifference(double from, double to) {
        double diff = ((to - from) % 360.0 + 360.0) % 360.0;
        return diff > 180.0 ? diff - 360.0 : diff;
    }

    /**
     * Returns the midpoint bearing between two bearings, travelling through the
     * smaller arc.
     *
     * @param b1 first bearing in decimal degrees
     * @param b2 second bearing in decimal degrees
     * @return midpoint bearing in decimal degrees, {@code [0, 360)}
     */
    public static double midBearing(double b1, double b2) {
        double diff = angularDifference(b1, b2);
        return (b1 + diff / 2.0 + 360.0) % 360.0;
    }

    /**
     * Converts a compass bearing in degrees to the equivalent cardinal or
     * inter-cardinal direction label (N, NE, E, SE, S, SW, W, NW).
     *
     * @param bearing bearing in decimal degrees, {@code [0, 360)}
     * @return compass point label
     */
    public static String toCompassPoint(double bearing) {
        String[] points = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int index = (int) Math.round(((bearing % 360.0) / 45.0)) % 8;
        return points[index];
    }
}
