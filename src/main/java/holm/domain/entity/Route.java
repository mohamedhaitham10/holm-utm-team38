package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Route {
    private int versionNo;
    private LocalDateTime createdAt;
    private String changeReason;
    private List<Waypoint> waypoints = new ArrayList<>();

    public Route(Corridor corridor, double altitude, LocalDateTime departure) {
        versionNo = 1;
        createdAt = LocalDateTime.now();
        changeReason = "Initial clearance";

        var origin = new Waypoint(1, corridor.getStartLatitude(), corridor.getStartLongitude(), altitude, departure);
        var end = new Waypoint(4, corridor.getEndLatitude(), corridor.getEndLongitude(), altitude, departure);

        waypoints.add(origin);
        waypoints.add(origin.interpolate(end, 1.0 / 3));
        waypoints.add(origin.interpolate(end, 2.0 / 3));
        waypoints.add(end);
        retime();
    }

    public boolean avoidZones(List<NoFlyZone> zones) {
        if (clear(zones))
            return true;

        for (double offset : new double[]{400, -400, 1200, -1200, 2500, -2500}) {
            detour(offset);
            if (clear(zones)) {
                changeReason = "Diverted around restricted airspace";
                return true;
            }
        }
        return false;
    }

    public double getLength() {
        double total = 0;
        for (int i = 1; i < waypoints.size(); i++)
            total += waypoints.get(i - 1).distance(waypoints.get(i));
        return total;
    }

    public double distanceTo(double latitude, double longitude) {
        double best = Double.POSITIVE_INFINITY;
        for (int i = 1; i < waypoints.size(); i++) {
            var a = waypoints.get(i - 1);
            var b = waypoints.get(i);
            best = Math.min(best, java.awt.geom.Line2D.ptSegDist(
                    (a.getLatitude() - latitude) * 111320,
                    (a.getLongitude() - longitude) * 96406,
                    (b.getLatitude() - latitude) * 111320,
                    (b.getLongitude() - longitude) * 96406,
                    0, 0));
        }
        return best;
    }

    public Waypoint first() {
        return waypoints.get(0);
    }

    public Waypoint last() {
        return waypoints.get(waypoints.size() - 1);
    }

    private void retime() {
        for (int i = 1; i < waypoints.size(); i++) {
            var a = waypoints.get(i - 1);
            var b = waypoints.get(i);
            b.setSeqNo(i + 1);
            b.setExpectedTime(
                    a.getExpectedTime().plusSeconds(Math.max(1, (long) Math.ceil(a.distance(b) / 15))));
        }
    }

    public void detour(double metres) {
        var a = first();
        var b = last();
        double length = Math.max(1, a.distance(b));
        for (int i = 1; i < 3; i++) {
            Waypoint p = a.interpolate(b, i / 3.0);
            p.setLatitude(p.getLatitude()
                    + metres * (b.getLongitude() - a.getLongitude()) * 96406 / length / 111320);
            p.setLongitude(p.getLongitude()
                    - metres * (b.getLatitude() - a.getLatitude()) * 111320 / length / 96406);
            waypoints.set(i, p);
        }
        retime();
    }

    public boolean clear(List<NoFlyZone> zones) {
        for (var z : zones)
            for (int i = 1; i < waypoints.size(); i++)
                if (z.blocks(waypoints.get(i - 1), waypoints.get(i)))
                    return false;
        return true;
    }

    public int getVersionNo() { return versionNo; }
    public void setVersionNo(int value) { versionNo = value; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { createdAt = value; }

    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String value) { changeReason = value; }

    public List<Waypoint> getWaypoints() { return waypoints; }
    public void setWaypoints(List<Waypoint> value) { waypoints = value; }

    public Route() {}
}
