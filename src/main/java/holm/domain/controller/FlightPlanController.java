package holm.domain.controller;

import java.time.*;
import java.util.*;
import holm.dataaccess.*;
import holm.domain.entity.*;

public class FlightPlanController {
    private FlightPlan currentPlan;
    private DroneDA droneDA = new DroneDA();
    private PilotDA pilotDA = new PilotDA();
    private CorridorDA corridorDA = new CorridorDA();
    private NoFlyZoneDA noFlyZoneDA = new NoFlyZoneDA();
    private FlightPlanDA flightPlanDA = new FlightPlanDA();
    private ConflictDA conflictDA = new ConflictDA();

    public FlightPlan submitFlightPlan(FlightPlanRequest request) {
        return Database.transaction(() -> {
            request.checkFields();
            var drone = droneDA.findDrone(request.getRegistrationNumber());
            var pilot = pilotDA.findPilot(request.getPilotLicense());
            var corridor = corridorDA.findCorridor(request.getCorridorId());
            int load = flightPlanDA.countPlansInWindow(pilot.getLicenseNumber(), request.getWindowStart(),
                    request.getWindowEnd());

            currentPlan = new FlightPlan(request, drone, pilot, corridor);
            conflicts.clear();
            changed.clear();

            if (currentPlan.validate(LocalDate.now(), load))
                planRoute(currentPlan);

            if (currentPlan.getRejectionReasons().isEmpty()) {
                currentPlan.approve();
                changed.forEach(flightPlanDA::updatePlan);
            } else {
                currentPlan.reject();
                for (var hit : conflicts)
                    hit.setResolutionAction("New request rejected");
            }

            flightPlanDA.savePlan(currentPlan);
            conflicts.forEach(conflictDA::saveConflict);
            return flightPlanDA.findPlan(currentPlan.getPlanId());
        });
    }

    public FlightPlan requestRevision(int planId) {
        return Database.transaction(() -> {
            var plan = flightPlanDA.findPlan(planId);
            if (plan.getStatus() != PlanStatus.REJECTED)
                throw new IllegalStateException("Only rejected plans can be revised.");
            return plan;
        });
    }

    private void planRoute(FlightPlan plan) {
        var zones = noFlyZoneDA.findActiveZones(plan.getWindowStart(), plan.getWindowEnd().plusHours(2));
        if (!plan.computeRoute(zones))
            return;

        var others = flightPlanDA.findApprovedPlans(plan.getWindowStart().minusHours(2),
                plan.getWindowEnd().plusHours(2));
        for (var other : others) {
            if (other.getDrone().getRegistrationNumber().equals(plan.getDrone().getRegistrationNumber())
                    && other.getWindowStart().isBefore(plan.getWindowEnd())
                    && other.getWindowEnd().isAfter(plan.getWindowStart())) {
                plan.addReason("Aircraft already scheduled. Change aircraft or departure window.");
                return;
            }
        }

        Conflict hit;
        while ((hit = plan.findConflict(others)) != null) {
            var other = hit.getPlans()[1];
            conflicts.add(hit);

            if (plan.getPriorityClass() == PriorityClass.EMERGENCY && plan.outranks(other)
                    && other.getStatus() == PlanStatus.APPROVED) {
                other.setActiveZones(noFlyZoneDA.findActiveZones(other.getWindowStart(),
                        other.getWindowEnd().plusHours(2)));
                var traffic = new ArrayList<>(flightPlanDA.findApprovedPlans(
                        other.getWindowStart().minusHours(2), other.getWindowEnd().plusHours(2)));
                traffic.removeIf(p -> changed.stream().anyMatch(c -> c.getPlanId() == p.getPlanId()));
                traffic.addAll(changed);
                traffic.add(plan);

                do {
                    other.replan("Emergency priority");
                } while (other.getStatus() != PlanStatus.REJECTED && other.findConflict(traffic) != null);
                changed.add(other);
                hit.setResolutionAction("Emergency priority / " + other.getStatus());
            } else if (plan.applyNextFix()) {
                hit.setResolutionAction(plan.route().getChangeReason());
            } else if (plan.outranks(other) && other.getStatus() == PlanStatus.APPROVED) {
                other.addReason("Displaced by priority traffic. Choose another window.");
                other.reject();
                changed.add(other);
                hit.setResolutionAction("Lower priority approval withdrawn");
            } else {
                plan.addReason("No safe separation from scheduled traffic. Change the window or route.");
                return;
            }
        }
    }

    private final List<Conflict> conflicts = new ArrayList<>();
    private final Set<FlightPlan> changed = new LinkedHashSet<>();

    public List<FlightPlan> plans() {
        return Database.transaction(flightPlanDA::all);
    }

    public List<Drone> drones() {
        return Database.transaction(droneDA::all);
    }

    public List<Pilot> pilots() {
        return Database.transaction(pilotDA::all);
    }

    public List<Corridor> corridors() {
        return Database.transaction(corridorDA::all);
    }

    public List<NoFlyZone> zones() {
        return Database.transaction(
                () -> noFlyZoneDA.findActiveZones(LocalDateTime.now(), LocalDateTime.now().plusSeconds(1)));
    }
}
