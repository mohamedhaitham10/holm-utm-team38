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
    }

    public void warnNearby(List<FlightPlan> plans) {
    }

    public void acknowledge(UserAccount user, LocalDateTime now) {
    }

    public void resolve(LocalDateTime now) {
    }

}