package holm.domain.entity;

import java.time.*;
import java.util.*;

public class NoFlyZone {
    private int zoneId;
    private String name;
    private String boundary;
    private String zoneType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public boolean contains(double latitude, double longitude) {
        var points = vertices();
        boolean inside = false;
        for (int i = 0, j = points.size() - 1; i < points.size(); j = i++) {
            var a = points.get(j);
            var b = points.get(i);

            if (java.awt.geom.Line2D.ptSegDist(a.getLongitude(), a.getLatitude(), b.getLongitude(),
                    b.getLatitude(), longitude, latitude) < 1e-10)
                return true;

            if ((a.getLatitude() > latitude) != (b.getLatitude() > latitude)
                    && longitude < a.getLongitude() + (latitude - a.getLatitude())
                            * (b.getLongitude() - a.getLongitude()) / (b.getLatitude() - a.getLatitude()))
                inside = !inside;
        }
        return inside;
    }

    public List<Waypoint> vertices() {
        List<Waypoint> v = new ArrayList<>();
        for (String pair : boundary.split(";")) {
            String[] p = pair.split(",");
            v.add(new Waypoint(0, Double.parseDouble(p[0]), Double.parseDouble(p[1]), 0, null));
        }
        if (v.size() < 3)
            throw new IllegalStateException("Invalid zone polygon.");
        return v;
    }

    public boolean blocks(Waypoint a, Waypoint b) {
        if ("TEMPORARY".equals(zoneType)
                && (!startTime.isBefore(b.getExpectedTime()) || !endTime.isAfter(a.getExpectedTime())))
            return false;
        if (contains(a.getLatitude(), a.getLongitude()) || contains(b.getLatitude(), b.getLongitude()))
            return true;

        var v = vertices();
        for (int i = 0; i < v.size(); i++) {
            var x = v.get(i);
            var y = v.get((i + 1) % v.size());
            if (java.awt.geom.Line2D.linesIntersect(
                    a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude(),
                    x.getLatitude(), x.getLongitude(), y.getLatitude(), y.getLongitude()))
                return true;
        }
        return false;
    }

    public int getZoneId() { return zoneId; }
    public void setZoneId(int value) { zoneId = value; }

    public String getName() { return name; }
    public void setName(String value) { name = value; }

    public String getBoundary() { return boundary; }
    public void setBoundary(String value) { boundary = value; }

    public String getZoneType() { return zoneType; }
    public void setZoneType(String value) { zoneType = value; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime value) { startTime = value; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime value) { endTime = value; }
}
