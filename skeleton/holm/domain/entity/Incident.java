package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Incident {

    public Incident() {
    }

    private int incidentId;

    private LocalDateTime incidentDate;

    private String severity;

    private String description;

    private List<FlightPlan> involvedPlans;

    public Incident(FlightPlan plan, String severity, String description) {
        // TODO implement here
    }

}