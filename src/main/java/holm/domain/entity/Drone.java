package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Drone {
    private String registrationNumber;
    private String model;
    private double maxPayload;
    private double batteryRange;
    private double maxWindSpeed;
    private LocalDate lastMaintenanceDate;
    private String remoteIdDevice;

    public boolean isMaintained(LocalDate onDate) {
        return !lastMaintenanceDate.isAfter(onDate) && lastMaintenanceDate.plusDays(30).isAfter(onDate);
    }

    public boolean canCarry(double payload) {
        return payload >= 0 && payload <= maxPayload;
    }

    public boolean canFly(double distance) {
        return distance >= 0 && distance <= batteryRange * 0.8;
    }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String value) { registrationNumber = value; }

    public String getModel() { return model; }
    public void setModel(String value) { model = value; }

    public double getMaxPayload() { return maxPayload; }
    public void setMaxPayload(double value) { maxPayload = value; }

    public double getBatteryRange() { return batteryRange; }
    public void setBatteryRange(double value) { batteryRange = value; }

    public double getMaxWindSpeed() { return maxWindSpeed; }
    public void setMaxWindSpeed(double value) { maxWindSpeed = value; }

    public LocalDate getLastMaintenanceDate() { return lastMaintenanceDate; }
    public void setLastMaintenanceDate(LocalDate value) { lastMaintenanceDate = value; }

    public String getRemoteIdDevice() { return remoteIdDevice; }
    public void setRemoteIdDevice(String value) { remoteIdDevice = value; }
}
