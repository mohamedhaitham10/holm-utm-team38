package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class AlertDA {
    public int saveAlert(Alert alert) {
        int id = insert("INSERT INTO ALERT(plan_id,alert_type,raised_at,alert_status) VALUES(?,?,?,?)",
                alert.getPlan().getPlanId(), alert.getAlertType(), alert.getRaisedAt(),
                alert.getAlertStatus());
        alert.setAlertId(id);

        var d = alert.getDeviation();
        d.setDeviationId(insert(
                "INSERT INTO DEVIATION(plan_id,alert_id,detected_at,distance_from_route,deviation_type) VALUES(?,?,?,?,?)",
                alert.getPlan().getPlanId(), id, d.getDetectedAt(), d.getDistanceFromRoute(),
                d.getDeviationType()));

        for (int other : alert.getWarnings())
            change("INSERT INTO NOTIFIES VALUES(?,?,?)", id, other, alert.getRaisedAt());
        return id;
    }

    public void updateAlert(Alert alert) {
        change("UPDATE ALERT SET alert_status=?,handled_by=?,acknowledged_at=?,resolved_at=? WHERE alert_id=?",
                alert.getAlertStatus(), alert.getHandledBy().getUserId(), alert.getAcknowledgedAt(),
                alert.getResolvedAt(), alert.getAlertId());
    }

    public Alert findAlert(int alertId) {
        return one(BASE + " WHERE a.alert_id=?", this::read, alertId);
    }

    public List<Alert> findOpenAlerts() {
        return list(BASE + " WHERE a.alert_status<>'RESOLVED' ORDER BY a.alert_id DESC", this::read);
    }

    public boolean hasOpenAlert(int planId) {
        return one("SELECT COUNT(*) FROM ALERT WHERE plan_id=? AND alert_status<>'RESOLVED'",
                r -> r.getInt(1) > 0, planId);
    }

    private static final String BASE =
            "SELECT a.*,d.deviation_id,d.detected_at,d.distance_from_route,d.deviation_type FROM ALERT a JOIN DEVIATION d ON d.alert_id=a.alert_id";

    public List<Alert> all() {
        return list(BASE + " ORDER BY a.alert_id DESC", this::read);
    }

    private Alert read(ResultSet r) throws SQLException {
        var p = new FlightPlanDA().findPlan(r.getInt("plan_id"));
        var d = new Deviation(p, DeviationType.valueOf(r.getString("deviation_type")),
                r.getDouble("distance_from_route"));
        d.setDeviationId(r.getInt("deviation_id"));
        d.setDetectedAt(time(r, "detected_at"));

        Alert a = new Alert(p, d);
        a.setAlertId(r.getInt("alert_id"));
        a.setRaisedAt(time(r, "raised_at"));
        a.setAlertType(AlertType.valueOf(r.getString("alert_type")));
        a.setAlertStatus(AlertStatus.valueOf(r.getString("alert_status")));
        a.setAcknowledgedAt(time(r, "acknowledged_at"));
        a.setResolvedAt(time(r, "resolved_at"));

        if (r.getObject("handled_by") != null)
            a.setHandledBy(new UserAccountDA().findUser(r.getInt("handled_by")));
        list("SELECT plan_id FROM NOTIFIES WHERE alert_id=?", v -> v.getInt(1), a.getAlertId())
                .forEach(a::addWarning);
        return a;
    }
}
