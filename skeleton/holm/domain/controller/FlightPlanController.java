package holm.domain.controller;

import domain.entity.FlightPlan;
import dataaccess.DroneDA;
import dataaccess.PilotDA;
import dataaccess.CorridorDA;
import dataaccess.NoFlyZoneDA;
import dataaccess.FlightPlanDA;
import dataaccess.ConflictDA;
import domain.entity.FlightPlanRequest;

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
        return null;
    }

    public FlightPlan requestRevision(int planId) {
        return null;
    }

    private void planRoute(FlightPlan plan) {
    }

}