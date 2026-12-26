package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Deviation {
    private int deviationId;
    private LocalDateTime detectedAt;
    private double distanceFromRoute;
    private DeviationType deviationType;
    private FlightPlan plan;

    public Deviation(FlightPlan plan, DeviationType type, double distance) {
        this.plan = plan;
        deviationType = type;
        distanceFromRoute = distance;
        detectedAt = LocalDateTime.now();
    }

    public int getDeviationId() { return deviationId; }
    public void setDeviationId(int value) { deviationId = value; }

    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime value) { detectedAt = value; }

    public double getDistanceFromRoute() { return distanceFromRoute; }
    public void setDistanceFromRoute(double value) { distanceFromRoute = value; }

    public DeviationType getDeviationType() { return deviationType; }
    public void setDeviationType(DeviationType value) { deviationType = value; }

    public FlightPlan getPlan() { return plan; }
    public void setPlan(FlightPlan value) { plan = value; }

    public Deviation() {}
}
