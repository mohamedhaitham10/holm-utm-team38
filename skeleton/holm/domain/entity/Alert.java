package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Alert {

    public Alert() {
    }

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
        // TODO implement here
    }

    public void warnNearby(List<FlightPlan> plans) {
        // TODO implement here
    }

    public void acknowledge(UserAccount user, LocalDateTime now) {
        // TODO implement here
    }

    public void resolve(LocalDateTime now) {
        // TODO implement here
    }

}