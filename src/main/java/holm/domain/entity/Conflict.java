package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Conflict {
    private int conflictId;
    private LocalDateTime detectedAt;
    private double latitude;
    private double longitude;
    private double altitude;
    private double horizontalDistance;
    private double verticalDistance;
    private String resolutionAction;
    private FlightPlan[] plans;

    private static Waypoint at(Waypoint a, Waypoint b, LocalDateTime t) {
        return a.interpolate(b, (double) Duration.between(a.getExpectedTime(), t).getSeconds()
                / Duration.between(a.getExpectedTime(), b.getExpectedTime()).getSeconds());
    }

    public static Conflict between(FlightPlan left, FlightPlan right) {
        var x = left.route().getWaypoints();
        var y = right.route().getWaypoints();

        for (int i = 1; i < x.size(); i++)
            for (int j = 1; j < y.size(); j++) {
                var a = x.get(i - 1);
                var b = x.get(i);
                var c = y.get(j - 1);
                var d = y.get(j);

                double vertical = Math.abs(a.getAltitude() - c.getAltitude());
                if (vertical >= 15)
                    continue;

                var start = Collections.max(List.of(a.getExpectedTime(), c.getExpectedTime()));
                var end = Collections.min(List.of(b.getExpectedTime(), d.getExpectedTime()));
                if (start.isAfter(end))
                    continue;

                var p = at(a, b, start);
                var q = at(c, d, start);
                var r = at(a, b, end);
                var s = at(c, d, end);

                double dx = (p.getLatitude() - q.getLatitude()) * 111320,
                        dy = (p.getLongitude() - q.getLongitude()) * 96406;
                double vx = (r.getLatitude() - s.getLatitude()) * 111320 - dx,
                        vy = (r.getLongitude() - s.getLongitude()) * 96406 - dy;
                double speed2 = vx * vx + vy * vy;
                double u = speed2 == 0 ? 0 : Math.max(0, Math.min(1, -(dx * vx + dy * vy) / speed2));
                double horizontal = Math.hypot(dx + u * vx, dy + u * vy);
                if (horizontal >= 50)
                    continue;

                var hit = new Conflict();
                var point = p.interpolate(r, u);
                hit.plans = new FlightPlan[]{left, right};
                hit.detectedAt = LocalDateTime.now();
                hit.latitude = point.getLatitude();
                hit.longitude = point.getLongitude();
                hit.altitude = a.getAltitude();
                hit.horizontalDistance = horizontal;
                hit.verticalDistance = vertical;
                return hit;
            }
        return null;
    }

    public int getConflictId() { return conflictId; }
    public void setConflictId(int value) { conflictId = value; }

    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime value) { detectedAt = value; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double value) { latitude = value; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double value) { longitude = value; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double value) { altitude = value; }

    public double getHorizontalDistance() { return horizontalDistance; }
    public void setHorizontalDistance(double value) { horizontalDistance = value; }

    public double getVerticalDistance() { return verticalDistance; }
    public void setVerticalDistance(double value) { verticalDistance = value; }

    public String getResolutionAction() { return resolutionAction; }
    public void setResolutionAction(String value) { resolutionAction = value; }

    public FlightPlan[] getPlans() { return plans; }
    public void setPlans(FlightPlan[] value) { plans = value; }
}
