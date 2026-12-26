package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Incident {
    private int incidentId;
    private LocalDateTime incidentDate;
    private String severity;
    private String description;
    private List<FlightPlan> involvedPlans = new ArrayList<>();

    public Incident(FlightPlan plan, String severity, String description) {
        involvedPlans.add(plan);
        incidentDate = LocalDateTime.now();
        this.severity = severity;
        this.description = description;
    }

    public int getIncidentId() { return incidentId; }
    public void setIncidentId(int value) { incidentId = value; }

    public LocalDateTime getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDateTime value) { incidentDate = value; }

    public String getSeverity() { return severity; }
    public void setSeverity(String value) { severity = value; }

    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }

    public List<FlightPlan> getInvolvedPlans() { return involvedPlans; }
    public void setInvolvedPlans(List<FlightPlan> value) { involvedPlans = value; }

    public Incident() {}
}
