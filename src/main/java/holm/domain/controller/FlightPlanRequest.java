package holm.domain.controller;

import java.time.*;
import java.util.*;
import holm.domain.entity.*;

public class FlightPlanRequest {

    private String callsign;
    private String registrationNumber;
    private String pilotLicense;
    private String corridorId;
    private String missionCategory;
    private String operationMode;
    private double payloadWeight;
    private double maxAltitude;
    private LocalDateTime windowStart;
    private LocalDateTime windowEnd;
    private PriorityClass priorityClass;
    public void checkFields() {
        if (callsign==null || !callsign.matches("[A-Z]{3}-[0-9]{3}"))
            throw new IllegalArgumentException("Use a callsign such as DAL-125.");
        if (missionCategory==null || missionCategory.isBlank() || missionCategory.length()>60 ||
            operationMode==null || operationMode.isBlank() || operationMode.length()>60 || priorityClass==null)
            throw new IllegalArgumentException("Choose a mission, mode and priority.");
        if (!Double.isFinite(payloadWeight) || !Double.isFinite(maxAltitude))
            throw new IllegalArgumentException("Enter numeric payload and altitude.");
        if (windowStart==null || windowEnd==null || !windowEnd.isAfter(windowStart)
            || windowStart.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Choose a future departure and a later end time.");
    }

    public String getCallsign() { return callsign; }
    public void setCallsign(String value) { callsign = value; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String value) { registrationNumber = value; }
    public String getPilotLicense() { return pilotLicense; }
    public void setPilotLicense(String value) { pilotLicense = value; }
    public String getCorridorId() { return corridorId; }
    public void setCorridorId(String value) { corridorId = value; }
    public String getMissionCategory() { return missionCategory; }
    public void setMissionCategory(String value) { missionCategory = value; }
    public String getOperationMode() { return operationMode; }
    public void setOperationMode(String value) { operationMode = value; }
    public double getPayloadWeight() { return payloadWeight; }
    public void setPayloadWeight(double value) { payloadWeight = value; }
    public double getMaxAltitude() { return maxAltitude; }
    public void setMaxAltitude(double value) { maxAltitude = value; }
    public LocalDateTime getWindowStart() { return windowStart; }
    public void setWindowStart(LocalDateTime value) { windowStart = value; }
    public LocalDateTime getWindowEnd() { return windowEnd; }
    public void setWindowEnd(LocalDateTime value) { windowEnd = value; }
    public PriorityClass getPriorityClass() { return priorityClass; }
    public void setPriorityClass(PriorityClass value) { priorityClass = value; }
}

