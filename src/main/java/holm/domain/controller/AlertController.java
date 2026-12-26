package holm.domain.controller;

import java.time.*;
import java.util.*;
import holm.dataaccess.*;
import holm.domain.entity.*;

public class AlertController {
    private Alert currentAlert;
    private FlightPlanDA flightPlanDA = new FlightPlanDA();
    private AlertDA alertDA = new AlertDA();
    private IncidentDA incidentDA = new IncidentDA();
    private UserAccountDA userAccountDA = new UserAccountDA();

    public List<Alert> checkFlights(LocalDateTime now) {
        return Database.transaction(() -> {
            for (var plan : flightPlanDA.findFlyingPlans()) {
                var deviation = plan.detectDeviation(now);
                if (deviation != null && !alertDA.hasOpenAlert(plan.getPlanId())) {
                    var alert = new Alert(plan, deviation);
                    alert.warnNearby(flightPlanDA.findNearbyPlans(plan));
                    alertDA.saveAlert(alert);
                }
            }
            return alertDA.findOpenAlerts();
        });
    }

    public Alert getAlert(int alertId) {
        return Database.transaction(() -> currentAlert = alertDA.findAlert(alertId));
    }

    public Alert acknowledgeAlert(int alertId, int userId) {
        return Database.transaction(() -> {
            currentAlert = alertDA.findAlert(alertId);
            currentAlert.acknowledge(userAccountDA.findUser(userId), LocalDateTime.now());
            alertDA.updateAlert(currentAlert);
            return currentAlert;
        });
    }

    public Alert resolveAlert(int alertId) {
        return Database.transaction(() -> {
            currentAlert = alertDA.findAlert(alertId);
            currentAlert.resolve(LocalDateTime.now());
            alertDA.updateAlert(currentAlert);
            return currentAlert;
        });
    }

    public Incident orderLanding(int alertId) {
        return Database.transaction(() -> {
            currentAlert = alertDA.findAlert(alertId);
            if (currentAlert.getAlertStatus() != AlertStatus.ACKNOWLEDGED)
                throw new IllegalStateException("Acknowledge an active alert first.");

            var plan = currentAlert.getPlan();
            var now = LocalDateTime.now();
            if (plan.detectDeviation(now) == null)
                throw new IllegalStateException("Aircraft recovered. Mark resolved instead.");

            plan.closeAfterLanding(now);
            var incident = new Incident(plan, "SERIOUS",
                    "Landing ordered for " + plan.getCallsign() + " / alert " + alertId);
            incidentDA.saveIncident(incident);
            flightPlanDA.updatePlan(plan);
            flightPlanDA.stopFeed(plan.getPlanId());

            currentAlert.resolve(now);
            alertDA.updateAlert(currentAlert);
            return incident;
        });
    }

    public List<Alert> history() {
        return Database.transaction(alertDA::all);
    }

    public void simulate(int id, String mode) {
        Database.transaction(() -> {
            var plan = flightPlanDA.findPlan(id);
            if (plan.getStatus() == PlanStatus.APPROVED) {
                plan.launch();
                flightPlanDA.updatePlan(plan);
            }
            if (plan.getStatus() != PlanStatus.FLYING)
                throw new IllegalStateException("Choose an active flight.");
            if (!Set.of("NORMAL", "OFF", "SILENT").contains(mode))
                throw new IllegalArgumentException("Unknown feed.");

            flightPlanDA.setFeed(id, mode);
            var now = LocalDateTime.now().withNano(0);
            if (!mode.equals("SILENT") || plan.getLastReport() == null)
                sample(plan, mode, now);
            return null;
        });
    }

    public void tick(LocalDateTime now) {
        Database.transaction(() -> {
            var feeds = flightPlanDA.feeds();
            for (var p : flightPlanDA.findFlyingPlans()) {
                String mode = feeds.get(p.getPlanId());
                if (mode != null && !mode.equals("SILENT"))
                    sample(p, mode, now.withNano(0));
            }
            return null;
        });
        checkFlights(now);
    }

    private void sample(FlightPlan p, String mode, LocalDateTime now) {
        var a = p.route().getWaypoints().get(1);
        var b = p.route().getWaypoints().get(2);
        var point = a.interpolate(b, 0.5 + 0.3 * Math.sin(now.toLocalTime().toSecondOfDay() / 45.0));

        var r = new PositionReport();
        r.setLatitude(point.getLatitude() + ("OFF".equals(mode) ? 0.0013 : 0));
        r.setLongitude(point.getLongitude());
        r.setAltitude(a.getAltitude());
        r.setReportTime(now);
        flightPlanDA.record(p.getPlanId(), r);
    }
}
