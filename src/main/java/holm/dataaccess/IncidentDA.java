package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class IncidentDA {
    public int saveIncident(Incident incident) {
        int id = insert("INSERT INTO INCIDENT(incident_date,severity,description) VALUES(?,?,?)",
                incident.getIncidentDate(), incident.getSeverity(), incident.getDescription());
        for (var plan : incident.getInvolvedPlans())
            change("INSERT INTO INVOLVED_IN VALUES(?,?)", id, plan.getPlanId());
        incident.setIncidentId(id);
        return id;
    }
}
