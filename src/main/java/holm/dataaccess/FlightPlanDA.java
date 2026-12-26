package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class FlightPlanDA {
    public List<FlightPlan> findFlyingPlans() {
        return list("SELECT * FROM FLIGHT_PLAN WHERE status='FLYING' ORDER BY plan_id", this::read);
    }

    public List<FlightPlan> findNearbyPlans(FlightPlan plan) {
        return findFlyingPlans().stream().filter(plan::nearby).toList();
    }

    public int savePlan(FlightPlan plan) {
        var c = plan.getCorridor();
        int id = insert("""
            INSERT INTO FLIGHT_PLAN(callsign,drone_reg,pilot_license,corridor_id,mission_category,operation_mode,
            payload_weight,max_altitude,takeoff_lat,takeoff_lon,landing_lat,landing_lon,window_start,window_end,
            priority_class,status,rejection_reason,submitted_at,rejected_at,review_result)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """,
                plan.getCallsign(), plan.getDrone().getRegistrationNumber(),
                plan.getPilot().getLicenseNumber(), c.getCorridorId(),
                plan.getMissionCategory(), plan.getOperationMode(),
                plan.getPayloadWeight(), plan.getMaxAltitude(),
                c.getStartLatitude(), c.getStartLongitude(),
                c.getEndLatitude(), c.getEndLongitude(),
                plan.getWindowStart(), plan.getWindowEnd(),
                plan.getPriorityClass(), plan.getStatus(),
                String.join("\n", plan.getRejectionReasons()), plan.getSubmittedAt(),
                plan.getStatus() == PlanStatus.REJECTED ? LocalDateTime.now() : null,
                plan.getReviewResult());

        plan.setPlanId(id);
        saveRoutes(plan);
        return id;
    }

    public void updatePlan(FlightPlan plan) {
        change("""
            UPDATE FLIGHT_PLAN SET status=?,rejection_reason=?,review_result=?,completed_at=?,rejected_at=? WHERE plan_id=?
            """,
                plan.getStatus(), String.join("\n", plan.getRejectionReasons()), plan.getReviewResult(),
                plan.getCompletedAt(), plan.getStatus() == PlanStatus.REJECTED ? LocalDateTime.now() : null,
                plan.getPlanId());
        saveRoutes(plan);
    }

    public FlightPlan findPlan(int planId) {
        return one("SELECT * FROM FLIGHT_PLAN WHERE plan_id=?", this::read, planId);
    }

    public int countPlansInWindow(String pilotLicense, LocalDateTime start, LocalDateTime end) {
        return one(
                "SELECT COUNT(*) FROM FLIGHT_PLAN WHERE pilot_license=? AND status IN ('APPROVED','FLYING','ON_HOLD') AND window_start<? AND window_end>?",
                r -> r.getInt(1), pilotLicense, end, start);
    }

    public List<FlightPlan> findApprovedPlans(LocalDateTime start, LocalDateTime end) {
        return list(
                "SELECT * FROM FLIGHT_PLAN WHERE status IN ('APPROVED','FLYING') AND window_start<? AND window_end>? ORDER BY plan_id",
                this::read, end, start);
    }

    public List<FlightPlan> all() {
        return list("SELECT * FROM FLIGHT_PLAN ORDER BY plan_id DESC", this::read);
    }

    private void saveRoutes(FlightPlan p) {
        int id = p.getPlanId();
        int last = one("SELECT COALESCE(MAX(version_no),0) FROM ROUTE WHERE plan_id=?", r -> r.getInt(1), id);

        for (Route v : p.getRoutes()) {
            if (v.getVersionNo() <= last)
                continue;

            change("INSERT INTO ROUTE VALUES(?,?,?,?)", id, v.getVersionNo(), v.getCreatedAt(),
                    v.getChangeReason());
            for (var w : v.getWaypoints())
                change("INSERT INTO WAYPOINT VALUES(?,?,?,?,?,?,?)", id, v.getVersionNo(), w.getSeqNo(),
                        w.getLatitude(), w.getLongitude(), w.getAltitude(), w.getExpectedTime());
        }
    }

    private FlightPlan read(ResultSet r) throws SQLException {
        var p = new FlightPlan();
        int id = r.getInt("plan_id");
        p.setPlanId(id);
        p.setCallsign(r.getString("callsign"));
        p.setDrone(new DroneDA().findDrone(r.getString("drone_reg")));
        p.setPilot(new PilotDA().findPilot(r.getString("pilot_license")));
        p.setCorridor(new CorridorDA().findCorridor(r.getString("corridor_id")));

        p.setMissionCategory(r.getString("mission_category"));
        p.setOperationMode(r.getString("operation_mode"));
        p.setPayloadWeight(r.getDouble("payload_weight"));
        p.setMaxAltitude(r.getDouble("max_altitude"));
        p.setWindowStart(time(r, "window_start"));
        p.setWindowEnd(time(r, "window_end"));
        p.setPriorityClass(PriorityClass.valueOf(r.getString("priority_class")));
        p.setStatus(PlanStatus.valueOf(r.getString("status")));
        p.setReviewResult(r.getString("review_result"));
        p.setSubmittedAt(time(r, "submitted_at"));
        p.setCompletedAt(time(r, "completed_at"));

        String reasons = r.getString("rejection_reason");
        if (reasons != null)
            reasons.lines().filter(s -> !s.isBlank()).forEach(p::addReason);

        p.setRoutes(list("SELECT * FROM ROUTE WHERE plan_id=? ORDER BY version_no", v -> {
            Route route = new Route();
            route.setVersionNo(v.getInt("version_no"));
            route.setCreatedAt(time(v, "created_at"));
            route.setChangeReason(v.getString("change_reason"));
            route.setWaypoints(list("SELECT * FROM WAYPOINT WHERE plan_id=? AND version_no=? ORDER BY seq_no",
                    w -> new Waypoint(w.getInt("seq_no"), w.getDouble("latitude"), w.getDouble("longitude"),
                            w.getDouble("altitude"), time(w, "expected_time")),
                    id, route.getVersionNo()));
            return route;
        }, id));

        var reports = list("SELECT * FROM POSITION_REPORT WHERE plan_id=? ORDER BY report_time DESC LIMIT 1",
                v -> {
                    var report = new PositionReport();
                    report.setReportTime(time(v, "report_time"));
                    report.setLatitude(v.getDouble("latitude"));
                    report.setLongitude(v.getDouble("longitude"));
                    report.setAltitude(v.getDouble("altitude"));
                    return report;
                }, id);
        if (!reports.isEmpty())
            p.setLastReport(reports.get(0));
        return p;
    }

    public void record(int id, PositionReport report) {
        change("INSERT INTO POSITION_REPORT VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE latitude=?,longitude=?,altitude=?",
                id, report.getReportTime(), report.getLatitude(), report.getLongitude(), report.getAltitude(),
                report.getLatitude(), report.getLongitude(), report.getAltitude());
    }

    public void setFeed(int id, String mode) {
        change("DELETE FROM DEMO_FEED WHERE plan_id=?", id);
        change("INSERT INTO DEMO_FEED VALUES(?,?)", id, mode);
    }

    public Map<Integer, String> feeds() {
        Map<Integer, String> result = new LinkedHashMap<>();
        list("SELECT * FROM DEMO_FEED", r -> result.put(r.getInt(1), r.getString(2)));
        return result;
    }

    public void stopFeed(int id) {
        change("DELETE FROM DEMO_FEED WHERE plan_id=?", id);
    }
}
