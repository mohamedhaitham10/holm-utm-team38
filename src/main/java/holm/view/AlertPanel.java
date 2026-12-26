package holm.view;

import java.time.*;
import java.util.*;
import holm.domain.controller.*;
import static holm.view.Presentation.*;
import holm.domain.entity.*;

public class AlertPanel {
    private AlertController controller;

    public void refresh() {
        displayAlerts(controller.checkFlights(LocalDateTime.now()));
    }

    public void displayAlerts(List<Alert> alerts) {
        output = alerts.stream().map(Presentation::alertData).toList();
    }

    public void selectAlert(int alertId) {
        selected = alertId;
        output = alertData(controller.getAlert(alertId));
    }

    public void acknowledge() {
        output = alertData(controller.acknowledgeAlert(selected, 1));
    }

    public void markResolved() {
        output = alertData(controller.resolveAlert(selected));
    }

    public void orderLanding() {
        var incident = controller.orderLanding(selected);
        output = obj("incidentId", incident.getIncidentId());
    }

    private int selected;
    private Object output;

    public AlertPanel() {
        controller = new AlertController();
    }

    public Object handle(String action, int id, String mode) {
        selected = id;
        switch (action) {
            case "select" -> selectAlert(id);
            case "ack" -> acknowledge();
            case "resolve" -> markResolved();
            case "land" -> orderLanding();
            case "feed" -> {
                controller.simulate(id, mode);
                refresh();
            }
            case "state" -> {
                refresh();
                return obj(
                        "open", output,
                        "alerts", controller.history().stream().map(Presentation::alertData).toList(),
                        "plans", new FlightPlanController().plans().stream().map(Presentation::planData).toList(),
                        "now", LocalDateTime.now().withNano(0));
            }
            default -> throw new IllegalArgumentException("Unknown action.");
        }
        return output;
    }
}
