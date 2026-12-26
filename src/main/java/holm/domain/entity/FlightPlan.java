package holm.domain.entity;

import java.time.*;
import java.util.*;


public class FlightPlan {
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
    private List<String> rejectionReasons = new ArrayList<>();
    private LocalDateTime submittedAt;
    private String reviewResult;
    private Drone drone;
    private Pilot pilot;
    private Corridor corridor;
    private List<Route> routes = new ArrayList<>();
    private PositionReport lastReport;

    public FlightPlan(FlightPlanRequest request, Drone drone, Pilot pilot, Corridor corridor) {
        this.drone = drone;
        this.pilot = pilot;
        this.corridor = corridor;

        callsign = request.getCallsign();
        missionCategory = request.getMissionCategory();
        operationMode = request.getOperationMode();
        payloadWeight = request.getPayloadWeight();
        maxAltitude = request.getMaxAltitude();
        windowStart = request.getWindowStart();
        windowEnd = request.getWindowEnd();
        priorityClass = request.getPriorityClass();
        status = PlanStatus.REQUESTED;
        submittedAt = LocalDateTime.now();
    }

    public boolean validate(LocalDate today, int pilotLoad) {
        LocalDate date = windowStart.toLocalDate();
        if (date.isBefore(today))
            addReason("Choose a future departure.");
        if (!drone.isMaintained(date))
            addReason("Choose an aircraft maintained within the last 30 days.");
        if (!drone.canCarry(payloadWeight))
            addReason("Use a payload from 0 to " + drone.getMaxPayload() + " kg.");

        if (!pilot.isLicenseValid(date))
            addReason("Choose a pilot licensed on the flight date.");
        if (!pilot.canSupervise(pilotLoad))
            addReason("This pilot has five overlapping flights. Change the window or pilot.");

        if (maxAltitude < 15 || maxAltitude > 120)
            addReason("Choose a ceiling between 15 and 120 m AGL.");
        if (drone.getRemoteIdDevice() == null || drone.getRemoteIdDevice().isBlank())
            addReason("Select a drone with Remote ID.");

        return rejectionReasons.isEmpty();
    }

    public boolean computeRoute(List<NoFlyZone> zones) {
        activeZones = zones;
        Route route = new Route(corridor, maxAltitude, windowStart);
        if (!route.avoidZones(zones))
            addReason("No permitted path found. Change the corridor or window.");
        if (!drone.canFly(route.getLength()))
            addReason("Select a shorter route or a longer-range drone to keep 20% reserve.");
        if (!rejectionReasons.isEmpty())
            return false;

        routes.add(route);
        return true;
    }

    public Conflict findConflict(List<FlightPlan> others) {
        for (var other : others) {
            if (other == this || (planId != 0 && other.planId == planId)
                    || other.status == PlanStatus.REJECTED || other.routes.isEmpty())
                continue;

            Conflict hit = Conflict.between(this, other);
            if (hit != null)
                return hit;
        }
        return null;
    }

    public boolean applyNextFix() {
        while (nextFix < 5) {
            int fix = nextFix++;
            var start = windowStart.plusSeconds(switch (fix) {
                case 0 -> 60;
                case 1 -> 300;
                default -> 0;
            });
            double alt = fix == 2 ? maxAltitude - 15 : maxAltitude;
            if (!start.isBefore(windowEnd) || alt < 15)
                continue;

            Route candidate = new Route(corridor, alt, start);
            if (fix >= 3)
                candidate.detour(fix == 3 ? 600 : -600);
            if (!candidate.clear(activeZones) || !drone.canFly(candidate.getLength()))
                continue;

            candidate.setVersionNo(route().getVersionNo() + 1);
            candidate.setChangeReason(
                    fix < 2 ? "Delayed departure" : fix == 2 ? "Lower altitude" : "Lateral diversion");
            routes.add(candidate);
            return true;
        }
        return false;
    }

    public void replan(String reason) {
        if (!applyNextFix()) {
            addReason(reason + " — no safe alternative. Choose another departure.");
            reject();
        } else
            route().setChangeReason(reason + " / " + route().getChangeReason());
    }

    public void flagForReview() {
        if (priorityClass == PriorityClass.EMERGENCY)
            reviewResult = "PENDING";
    }

    public boolean outranks(FlightPlan other) {
        return priorityClass.ordinal() < other.priorityClass.ordinal();
    }

    public void addReason(String reason) {
        if (!rejectionReasons.contains(reason))
            rejectionReasons.add(reason);
    }

    public void approve() {
        if (!rejectionReasons.isEmpty() || routes.isEmpty())
            throw new IllegalStateException("Missing safe route.");
        status = PlanStatus.APPROVED;
        flagForReview();
    }

    public void reject() {
        status = PlanStatus.REJECTED;
    }

    public Deviation detectDeviation(LocalDateTime now) {
        if (status != PlanStatus.FLYING)
            return null;

        Deviation result;
        if (lastReport == null && now.isBefore(windowStart.plusSeconds(10)))
            return null;
        if (lastReport == null || lastReport.isSilent(now))
            result = new Deviation(this, DeviationType.SIGNAL_LOST, 0);
        else {
            double distance = route().distanceTo(lastReport.getLatitude(), lastReport.getLongitude());
            if (distance <= 30)
                return null;
            result = new Deviation(this, DeviationType.OFF_ROUTE, distance);
        }

        result.setDetectedAt(now);
        return result;
    }

    public void closeAfterLanding(LocalDateTime now) {
        if (status != PlanStatus.FLYING)
            throw new IllegalStateException("Flight is no longer airborne.");
        status = PlanStatus.COMPLETED;
        completedAt = now;
    }

    private LocalDateTime completedAt;
    private int nextFix;
    private List<NoFlyZone> activeZones = List.of();

    public void setActiveZones(List<NoFlyZone> zones) { activeZones = zones; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime t) { completedAt = t; }

    public Route route() {
        return routes.get(routes.size() - 1);
    }

    public boolean nearby(FlightPlan other) {
        if (other.planId == planId || lastReport == null || other.lastReport == null)
            return false;
        return Waypoint.metres(lastReport.getLatitude() - other.lastReport.getLatitude(),
                lastReport.getLongitude() - other.lastReport.getLongitude()) <= 1000;
    }

    public void launch() {
        if (status != PlanStatus.APPROVED)
            throw new IllegalStateException("Only approved flights can enter the simulator.");
        status = PlanStatus.FLYING;
    }

    public int getPlanId() { return planId; }
    public void setPlanId(int value) { planId = value; }

    public String getCallsign() { return callsign; }
    public void setCallsign(String value) { callsign = value; }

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

    public PlanStatus getStatus() { return status; }
    public void setStatus(PlanStatus value) { status = value; }

    public List<String> getRejectionReasons() { return rejectionReasons; }
    public void setRejectionReasons(List<String> value) { rejectionReasons = value; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime value) { submittedAt = value; }

    public String getReviewResult() { return reviewResult; }
    public void setReviewResult(String value) { reviewResult = value; }

    public Drone getDrone() { return drone; }
    public void setDrone(Drone value) { drone = value; }

    public Pilot getPilot() { return pilot; }
    public void setPilot(Pilot value) { pilot = value; }

    public Corridor getCorridor() { return corridor; }
    public void setCorridor(Corridor value) { corridor = value; }

    public List<Route> getRoutes() { return routes; }
    public void setRoutes(List<Route> value) { routes = value; }

    public PositionReport getLastReport() { return lastReport; }
    public void setLastReport(PositionReport value) { lastReport = value; }

    public FlightPlan() {}
}
