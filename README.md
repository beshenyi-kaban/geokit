# GeoKit

A lightweight, high-accuracy geospatial library for Java 17+.

GeoKit provides a clean, idiomatic API for common geodetic calculations: distances, bearings, bounding-box operations, polygon containment, Web Mercator projection, and ECEF ↔ geodetic coordinate transforms. All calculations use WGS-84 reference ellipsoid constants.

---

## Features

| Class | Description |
|---|---|
| `GeoPoint` | Immutable geographic coordinate (lat/lon, decimal degrees) |
| `Distance` | Haversine (spherical) and Vincenty (ellipsoidal) distance formulas |
| `Bearing` | Initial and final bearings, compass-point labels |
| `BoundingBox` | Axis-aligned bounding rectangle with spatial predicates |
| `Polygon` | Planar polygon — area, centroid, point-in-polygon test |
| `Projection` | Web Mercator (EPSG:3857) forward and inverse projection |
| `CoordinateTransform` | ECEF ↔ LLA conversion with ENU helper transforms |

---

## Requirements

- Java 17 or later
- Maven 3.8+

---

## Build

```bash
mvn clean package
```

Run tests:

```bash
mvn test
```

---

## Quick Start

### Distance between two cities

```java
GeoPoint london = new GeoPoint(51.5074, -0.1278);
GeoPoint paris  = new GeoPoint(48.8566,  2.3522);

// Great-circle distance via Haversine
double metres = london.distanceTo(paris);
System.out.printf("London → Paris: %.1f km%n", metres / 1000.0);

// High-accuracy Vincenty distance
double vincentyM = Distance.vincenty(
        london.getLat(), london.getLon(),
        paris.getLat(),  paris.getLon());
System.out.printf("Vincenty: %.1f m%n", vincentyM);
```

### Initial and final bearing

```java
double initial = Bearing.initialBearing(51.5074, -0.1278, 48.8566, 2.3522);
double finalB  = Bearing.finalBearing (51.5074, -0.1278, 48.8566, 2.3522);

System.out.printf("Initial bearing: %.2f°%n", initial);
System.out.printf("Final bearing:   %.2f°%n", finalB);
System.out.println("Compass: " + Bearing.toCompassPoint(initial));
```

### Bounding box operations

```java
BoundingBox europe = new BoundingBox(35.0, 71.0, -10.0, 40.0);
GeoPoint berlin    = new GeoPoint(52.52, 13.405);

System.out.println("Berlin in Europe box: " + europe.contains(berlin));

BoundingBox city  = BoundingBox.centredAt(berlin, 50_000.0); // 50 km radius
BoundingBox wider = city.expand(10_000.0);                    // add 10 km margin
System.out.println("Intersection: " + europe.intersects(city));
```

### Polygon area and containment

```java
List<GeoPoint> vertices = List.of(
        new GeoPoint(51.50, -0.13),
        new GeoPoint(51.51, -0.13),
        new GeoPoint(51.51, -0.11),
        new GeoPoint(51.50, -0.11));

Polygon block = new Polygon(vertices);
System.out.printf("Area: %.6f sq-deg%n", block.area());
System.out.println("Centroid: " + block.centroid());
System.out.println("Contains point: " + block.contains(new GeoPoint(51.505, -0.12)));
```

### Web Mercator projection

```java
// Geographic → projected
double[] xy = Projection.toWebMercator(51.5074, -0.1278);
System.out.printf("x=%.1f  y=%.1f%n", xy[0], xy[1]);

// Projected → geographic
double[] ll = Projection.fromWebMercator(xy[0], xy[1]);
System.out.printf("lat=%.6f  lon=%.6f%n", ll[0], ll[1]);

// Tile coordinates at zoom 12
int[] tile = Projection.latLonToTile(51.5074, -0.1278, 12);
System.out.printf("Tile: %d/%d/%d%n", 12, tile[0], tile[1]);
```

### ECEF ↔ geodetic transform

```java
// Geodetic → ECEF
double[] ecef = CoordinateTransform.llaToEcef(51.5074, -0.1278, 15.0);
System.out.printf("ECEF: %.1f, %.1f, %.1f%n", ecef[0], ecef[1], ecef[2]);

// ECEF → geodetic (Bowring's iterative method)
double[] lla = CoordinateTransform.ecefToLla(ecef[0], ecef[1], ecef[2]);
System.out.printf("Back to LLA: %.6f, %.6f, %.2f%n", lla[0], lla[1], lla[2]);
```

---

## Coordinate conventions

- **Latitude**: decimal degrees, positive north, range `[-90, 90]`
- **Longitude**: decimal degrees, positive east, range `[-180, 180]`
- **Altitude**: metres above the WGS-84 ellipsoid
- **Bearings**: decimal degrees, clockwise from true north, range `[0, 360)`
- **ECEF**: metres, right-handed; X toward (0°N, 0°E), Y toward (0°N, 90°E), Z toward 90°N
- **Web Mercator** (EPSG:3857): metres, valid latitude range ±85.0511°

---

## WGS-84 Constants Used

| Parameter | Value |
|---|---|
| Semi-major axis *a* | 6 378 137.0 m |
| Semi-minor axis *b* | 6 356 752.3142 m |
| Flattening *f* | 1 / 298.257 223 563 |
| First eccentricity² *e²* | 0.006 694 379 990 14 |

---

## License

Apache License 2.0. See `LICENSE` for details.
