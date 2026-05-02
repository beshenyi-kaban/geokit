/**
 * GeoKit — a lightweight, high-accuracy geospatial library for Java.
 *
 * <p>GeoKit provides a suite of geodetic primitives and algorithms suitable for
 * production mapping, navigation, and spatial-analysis applications. All
 * calculations use WGS-84 reference ellipsoid constants unless otherwise noted.
 *
 * <h2>Core classes</h2>
 * <ul>
 *   <li>{@link io.geokit.GeoPoint}   — immutable geographic coordinate (lat/lon, degrees)</li>
 *   <li>{@link io.geokit.Distance}   — Haversine and Vincenty distance formulas</li>
 *   <li>{@link io.geokit.Bearing}    — initial and final bearing between two points</li>
 *   <li>{@link io.geokit.BoundingBox} — axis-aligned bounding rectangle with spatial predicates</li>
 *   <li>{@link io.geokit.Polygon}    — planar polygon with area, centroid and point-in-polygon test</li>
 *   <li>{@link io.geokit.Projection} — Web Mercator (EPSG:3857) forward and inverse projections</li>
 *   <li>{@link io.geokit.CoordinateTransform} — ECEF ↔ geodetic (LLA) conversion</li>
 * </ul>
 *
 * <h2>Quick start</h2>
 * <pre>{@code
 * GeoPoint london = new GeoPoint(51.5074, -0.1278);
 * GeoPoint paris  = new GeoPoint(48.8566,  2.3522);
 *
 * double km      = london.distanceTo(paris) / 1000.0;
 * double bearing = Bearing.initialBearing(london.getLat(), london.getLon(),
 *                                         paris.getLat(),  paris.getLon());
 * }</pre>
 *
 * @author GeoKit Contributors
 * @version 1.0.0
 */
package io.geokit;
