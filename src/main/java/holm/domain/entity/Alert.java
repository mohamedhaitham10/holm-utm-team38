package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Alert {
    private int alertId;
    private AlertType alertType;
    private LocalDateTime raisedAt;
    private AlertStatus alertStatus;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private FlightPlan plan;
    private Deviation deviation;
    private UserAccount handledBy;

    public Alert(FlightPlan plan, Deviation deviation) {
        this.plan = plan;
        this.deviation = deviation;
        alertStatus = AlertStatus.OPEN;
        raisedAt = deviation.getDetectedAt();
        alertType = deviation.getDeviationType() == DeviationType.SIGNAL_LOST ? AlertType.SIGNAL_LOST
                : AlertType.DEVIATION;
    }

    public void warnNearby(List<FlightPlan> plans) {
        warnings.clear();
        for (var other : plans)
            if (other.getPlanId() != plan.getPlanId())
                warnings.add(other.getPlanId());
    }

    public void acknowledge(UserAccount user, LocalDateTime now) {
        if (user == null || !"CONTROL_ROOM".equals(user.getRole()))
            throw new IllegalArgumentException("Supervisor required.");
        if (alertStatus != AlertStatus.OPEN)
            throw new IllegalStateException("Alert has already been handled.");

        handledBy = user;
        acknowledgedAt = now;
        alertStatus = AlertStatus.ACKNOWLEDGED;
    }

    public void resolve(LocalDateTime now) {
        if (alertStatus != AlertStatus.ACKNOWLEDGED)
            throw new IllegalStateException("Acknowledge the alert first.");
        if (plan != null && plan.detectDeviation(now) != null)
            throw new IllegalStateException("Restore telemetry on route or order landing.");

        resolvedAt = now;
        alertStatus = AlertStatus.RESOLVED;
    }

    private final Set<Integer> warnings = new LinkedHashSet<>();

    public Set<Integer> getWarnings() { return Set.copyOf(warnings); }

    public void addWarning(int id) {
        warnings.add(id);
    }

    public int getAlertId() { return alertId; }
    public void setAlertId(int value) { alertId = value; }

    public AlertType getAlertType() { return alertType; }
    public void setAlertType(AlertType value) { alertType = value; }

    public LocalDateTime getRaisedAt() { return raisedAt; }
    public void setRaisedAt(LocalDateTime value) { raisedAt = value; }

    public AlertStatus getAlertStatus() { return alertStatus; }
    public void setAlertStatus(AlertStatus value) { alertStatus = value; }

    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime value) { acknowledgedAt = value; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime value) { resolvedAt = value; }

    public FlightPlan getPlan() { return plan; }
    public void setPlan(FlightPlan value) { plan = value; }

    public Deviation getDeviation() { return deviation; }
    public void setDeviation(Deviation value) { deviation = value; }

    public UserAccount getHandledBy() { return handledBy; }
    public void setHandledBy(UserAccount value) { handledBy = value; }

    public Alert() {}
}
