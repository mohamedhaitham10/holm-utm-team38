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
        return null;
    }

    public Alert getAlert(int alertId) {
        return null;
    }

    public Alert acknowledgeAlert(int alertId, int userId) {
        return null;
    }

    public Alert resolveAlert(int alertId) {
        return null;
    }

    public Incident orderLanding(int alertId) {
        return null;
    }

}