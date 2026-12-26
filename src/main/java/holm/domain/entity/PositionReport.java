package holm.domain.entity;

import java.time.*;
import java.util.*;

public class PositionReport {
    private LocalDateTime reportTime;
    private double latitude;
    private double longitude;
    private double altitude;

    public boolean isSilent(LocalDateTime now) {
        return !reportTime.plusSeconds(10).isAfter(now);
    }

    public LocalDateTime getReportTime() { return reportTime; }
    public void setReportTime(LocalDateTime value) { reportTime = value; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double value) { latitude = value; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double value) { longitude = value; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double value) { altitude = value; }
}
