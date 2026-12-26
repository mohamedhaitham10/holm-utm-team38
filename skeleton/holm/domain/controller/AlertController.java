package holm.domain.controller;

import domain.entity.Alert;
import dataaccess.FlightPlanDA;
import dataaccess.AlertDA;
import dataaccess.IncidentDA;
import dataaccess.UserAccountDA;
import domain.entity.Incident;

import java.io.*;
import java.util.*;

public class AlertController {

    public AlertController() {
    }

    private Alert currentAlert;

    private FlightPlanDA flightPlanDA;

    private AlertDA alertDA;

    private IncidentDA incidentDA;

    private UserAccountDA userAccountDA;

    public List<Alert> checkFlights(LocalDateTime now) {
        // TODO implement here
        return null;
    }

    public Alert getAlert(int alertId) {
        // TODO implement here
        return null;
    }

    public Alert acknowledgeAlert(int alertId, int userId) {
        // TODO implement here
        return null;
    }

    public Alert resolveAlert(int alertId) {
        // TODO implement here
        return null;
    }

    public Incident orderLanding(int alertId) {
        // TODO implement here
        return null;
    }

}