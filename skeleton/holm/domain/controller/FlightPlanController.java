package holm.domain.controller;

import domain.entity.FlightPlan;
import dataaccess.DroneDA;
import dataaccess.PilotDA;
import dataaccess.CorridorDA;
import dataaccess.NoFlyZoneDA;
import dataaccess.FlightPlanDA;
import dataaccess.ConflictDA;

import java.io.*;
import java.util.*;

public class FlightPlanController {

    public FlightPlanController() {
    }

    private FlightPlan currentPlan;

    private DroneDA droneDA;

    private PilotDA pilotDA;

    private CorridorDA corridorDA;

    private NoFlyZoneDA noFlyZoneDA;

    private FlightPlanDA flightPlanDA;

    private ConflictDA conflictDA;

    public FlightPlan submitFlightPlan(FlightPlanRequest request) {
        // TODO implement here
        return null;
    }

    public FlightPlan requestRevision(int planId) {
        // TODO implement here
        return null;
    }

    private void planRoute(FlightPlan plan) {
        // TODO implement here
    }

}