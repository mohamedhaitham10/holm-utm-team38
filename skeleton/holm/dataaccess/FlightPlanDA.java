package holm.dataaccess;

import domain.entity.FlightPlan;

import java.io.*;
import java.util.*;

public class FlightPlanDA {

    public FlightPlanDA() {
    }

    public List<FlightPlan> findFlyingPlans() {
        return null;
    }

    public List<FlightPlan> findNearbyPlans(FlightPlan plan) {
        return null;
    }

    public int savePlan(FlightPlan plan) {
        return 0;
    }

    public void updatePlan(FlightPlan plan) {
    }

    public FlightPlan findPlan(int planId) {
        return null;
    }

    public int countPlansInWindow(String pilotLicense, LocalDateTime start, LocalDateTime end) {
        return 0;
    }

    public List<FlightPlan> findApprovedPlans(LocalDateTime start, LocalDateTime end) {
        return null;
    }

}