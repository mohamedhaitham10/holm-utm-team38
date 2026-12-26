package holm.domain.entity;

import java.io.*;
import java.util.*;

public class FlightPlan {

    public FlightPlan() {
    }

    private int planId;

    private String callsign;

    private String missionCategory;

    private String operationMode;

    private double payloadWeight;

    private double maxAltitude;

    private LocalDateTime windowStart;

    private LocalDateTime windowEnd;

    private PriorityClass priorityClass;

    private PlanStatus status;

    private List<String> rejectionReasons;

    private LocalDateTime submittedAt;

    private String reviewResult;

    private Drone drone;

    private Pilot pilot;

    private Corridor corridor;

    private List<Route> routes;

    private PositionReport lastReport;

    public FlightPlan(FlightPlanRequest request, Drone drone, Pilot pilot, Corridor corridor) {
    }

    public boolean validate(LocalDate today, int pilotLoad) {
        return false;
    }

    public boolean computeRoute(List<NoFlyZone> zones) {
        return false;
    }

    public Conflict findConflict(List<FlightPlan> others) {
        return null;
    }

    public boolean applyNextFix() {
        return false;
    }

    public void replan(String reason) {
    }

    public void flagForReview() {
    }

    public boolean outranks(FlightPlan other) {
        return false;
    }

    public void addReason(String reason) {
    }

    public void approve() {
    }

    public void reject() {
    }

    public Deviation detectDeviation(LocalDateTime now) {
        return null;
    }

    public void closeAfterLanding(LocalDateTime now) {
    }

}