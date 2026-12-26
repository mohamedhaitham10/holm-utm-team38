package holm.dataaccess;

import domain.entity.FlightPlan;

import java.io.*;
import java.util.*;

public class FlightPlanDA {

    public FlightPlanDA() {
    }

    public List<FlightPlan> findFlyingPlans() {
        // TODO implement here
        return null;
    }

    public List<FlightPlan> findNearbyPlans(FlightPlan plan) {
        // TODO implement here
        return null;
    }

    public int savePlan(FlightPlan plan) {
        // TODO implement here
        return 0;
    }

    public void updatePlan(FlightPlan plan) {
        // TODO implement here
    }

    public FlightPlan findPlan(int planId) {
        // TODO implement here
        return null;
    }

    public int countPlansInWindow(String pilotLicense, LocalDateTime start, LocalDateTime end) {
        // TODO implement here
        return 0;
    }

    public List<FlightPlan> findApprovedPlans(LocalDateTime start, LocalDateTime end) {
        // TODO implement here
        return null;
    }

}