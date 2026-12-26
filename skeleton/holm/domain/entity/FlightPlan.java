package holm.domain.entity;

import domain.controller.FlightPlanRequest;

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
        // TODO implement here
    }

    public boolean validate(LocalDate today, int pilotLoad) {
        // TODO implement here
        return false;
    }

    public boolean computeRoute(List<NoFlyZone> zones) {
        // TODO implement here
        return false;
    }

    public Conflict findConflict(List<FlightPlan> others) {
        // TODO implement here
        return null;
    }

    public boolean applyNextFix() {
        // TODO implement here
        return false;
    }

    public void replan(String reason) {
        // TODO implement here
    }

    public void flagForReview() {
        // TODO implement here
    }

    public boolean outranks(FlightPlan other) {
        // TODO implement here
        return false;
    }

    public void addReason(String reason) {
        // TODO implement here
    }

    public void approve() {
        // TODO implement here
    }

    public void reject() {
        // TODO implement here
    }

    public Deviation detectDeviation(LocalDateTime now) {
        // TODO implement here
        return null;
    }

    public void closeAfterLanding(LocalDateTime now) {
        // TODO implement here
    }

}