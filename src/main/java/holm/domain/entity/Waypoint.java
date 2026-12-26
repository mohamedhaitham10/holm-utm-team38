package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Waypoint {
    private int seqNo;
    private double latitude;
    private double longitude;
    private double altitude;
    private LocalDateTime expectedTime;

    public Waypoint() {}

    public Waypoint(int seq, double lat, double lon, double alt, LocalDateTime at) {
        seqNo = seq;
        latitude = lat;
        longitude = lon;
        altitude = alt;
        expectedTime = at;
    }

    public static double metres(double lat, double lon) {
        return Math.hypot(lat * 111320, lon * 96406);
    }

    public double distance(Waypoint b) {
        return metres(latitude - b.latitude, longitude - b.longitude);
    }

    public Waypoint interpolate(Waypoint b, double t) {
        return new Waypoint(0, latitude + (b.latitude - latitude) * t,
                longitude + (b.longitude - longitude) * t, altitude, expectedTime);
    }

    public int getSeqNo() { return seqNo; }
    public void setSeqNo(int value) { seqNo = value; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double value) { latitude = value; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double value) { longitude = value; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double value) { altitude = value; }

    public LocalDateTime getExpectedTime() { return expectedTime; }
    public void setExpectedTime(LocalDateTime value) { expectedTime = value; }
}
