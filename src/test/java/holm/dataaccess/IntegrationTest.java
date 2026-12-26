package holm.dataaccess;

import holm.domain.controller.*;
import holm.domain.entity.*;
import java.time.*;
import java.util.*;
import static holm.dataaccess.Database.*;

public class IntegrationTest {
    static int checks;

    static void check(boolean value, String label) {
        if (!value)
            throw new AssertionError(label);
        System.out.println("PASS " + (++checks) + "  " + label);
    }

    static void fails(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError(label);
        } catch (IllegalArgumentException | IllegalStateException expected) {
            check(true, label);
        }
    }

    static final LocalDateTime start = LocalDateTime.now().plusHours(2).withSecond(0).withNano(0);

    static FlightPlanRequest request(String registration) {
        var r = new FlightPlanRequest();
        r.setCallsign("DAL-125");
        r.setRegistrationNumber("EG-UAS-" + registration);
        r.setPilotLicense("ECAA-RPL-20481");
        r.setCorridorId("NC-COR-01");
        r.setMissionCategory("Medical Supply Delivery");
        r.setOperationMode("BVLOS");
        r.setPayloadWeight(1.8);
        r.setMaxAltitude(85);
        r.setPriorityClass(PriorityClass.COMMERCIAL);
        r.setWindowStart(start);
        r.setWindowEnd(start.plusMinutes(45));
        return r;
    }

    static int count(String table) {
        return transaction(() -> one("SELECT COUNT(*) FROM " + table, r -> r.getInt(1)));
    }

    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("Africa/Cairo"));
        String db = "jdbc:h2:mem:tests;MODE=MySQL;NON_KEYWORDS=OPERATOR,USER,KEY,VALUE";
        connect(db, "sa", "");
        try {
            initializeDemo();
            var c = new FlightPlanController();
            var a = new AlertController();
            var dao = new FlightPlanDA();

            var r = request("4821");
            r.setMaxAltitude(140);
            r.setPayloadWeight(10);
            var rejected = c.submitFlightPlan(r);
            check(rejected.getRejectionReasons().size() == 2 && rejected.getStatus() == PlanStatus.REJECTED,
                    "Multiple persisted rejection reasons");
            check(c.requestRevision(rejected.getPlanId()).getMaxAltitude() == 140,
                    "Revision reloads rejected values");

            r = request("4821");
            r.setCorridorId("NC-COR-02");
            check(c.submitFlightPlan(r).getStatus() == PlanStatus.REJECTED, "Endpoint inside closed polygon");
            r.setCorridorId("NC-COR-04");
            check(c.submitFlightPlan(r).route().getChangeReason().contains("Diverted"),
                    "Divert around polygon crossing");

            r = request("4821");
            r.setPilotLicense("ECAA-RPL-20482");
            check(c.submitFlightPlan(r).getStatus() == PlanStatus.REJECTED, "Expired license");
            check(c.submitFlightPlan(request("4904")).getStatus() == PlanStatus.REJECTED, "Battery reserve");
            check(c.submitFlightPlan(request("4905")).getStatus() == PlanStatus.REJECTED, "Maintenance age");

            var drone = c.drones().get(0);
            var today = LocalDate.now();
            drone.setLastMaintenanceDate(today.minusDays(30));
            check(!drone.isMaintained(today) && drone.isMaintained(today.minusDays(1)),
                    "Maintenance 29 vs 30 days");
            check(drone.canFly(17600) && !drone.canFly(17601), "20% reserve boundary");
            check(new Pilot().canSupervise(4) && !new Pilot().canSupervise(5), "Pilot capacity");

            var invalid = request("4821");
            invalid.setWindowEnd(start);
            fails(() -> c.submitFlightPlan(invalid), "Empty window refused");
            int before = count("FLIGHT_PLAN");
            fails(() -> c.submitFlightPlan(request("0000")), "Bad aircraft ID");
            check(count("FLIGHT_PLAN") == before, "No record for malformed request");

            var first = c.submitFlightPlan(request("4902"));
            check(first.getStatus() == PlanStatus.APPROVED && first.route().getWaypoints().size() == 4,
                    "Approval and route persisted");
            fails(() -> c.requestRevision(first.getPlanId()), "Cannot revise an approved plan");

            var urgent = request("4903");
            urgent.setPriorityClass(PriorityClass.EMERGENCY);
            var second = c.submitFlightPlan(urgent);
            check("PENDING".equals(second.getReviewResult()), "Emergency review queued");
            var revised = transaction(() -> dao.findPlan(first.getPlanId()));
            check(revised.getRoutes().size() > 1 && count("CONFLICT") > 0,
                    "Existing flight replanned, version and conflict saved");
            check(first.findConflict(List.of(second)) != null
                    && revised.findConflict(List.of(second)) == null, "Conflict rechecked after fix");

            int id = first.getPlanId();
            a.simulate(id, "NORMAL");
            a.simulate(second.getPlanId(), "NORMAL");
            var now = LocalDateTime.now().withNano(0);
            a.tick(now);
            check(a.checkFlights(now).isEmpty(), "No false alarm");

            a.simulate(id, "OFF");
            a.tick(now);
            var alarms = a.checkFlights(now);
            check(alarms.size() == 1 && alarms.get(0).getAlertType() == AlertType.DEVIATION,
                    "Deviation raised");
            int alert = alarms.get(0).getAlertId();
            check(count("DEVIATION") == 1 && count("NOTIFIES") == 1, "One deviation and nearby warning");

            fails(() -> a.orderLanding(alert), "Acknowledge before landing");
            a.acknowledgeAlert(alert, 1);
            check(a.checkFlights(now).size() == 1 && count("ALERT") == 1,
                    "Acknowledged alert is not duplicated");
            fails(() -> a.resolveAlert(alert), "Cannot resolve ongoing deviation");
            a.simulate(id, "NORMAL");
            a.resolveAlert(alert);
            check(a.getAlert(alert).getAlertStatus() == AlertStatus.RESOLVED, "Recovery and resolution");

            a.simulate(id, "SILENT");
            var t = transaction(() -> dao.findPlan(id)).getLastReport().getReportTime();
            a.tick(t.plusSeconds(9));
            check(a.checkFlights(t.plusSeconds(9)).isEmpty(), "Nine seconds is below threshold");
            a.tick(t.plusSeconds(10));
            var lost = a.checkFlights(t.plusSeconds(10)).get(0);
            check(lost.getAlertType() == AlertType.SIGNAL_LOST, "Silence at exactly ten seconds");

            a.simulate(id, "OFF");
            a.acknowledgeAlert(lost.getAlertId(), 1);
            var incident = a.orderLanding(lost.getAlertId());
            check(incident.getIncidentId() > 0 && count("INVOLVED_IN") == 1
                    && transaction(() -> dao.findPlan(id)).getStatus() == PlanStatus.COMPLETED,
                    "Landing closes plan and links incident");
            fails(() -> a.orderLanding(lost.getAlertId()), "No duplicate landing");
            check(count("INCIDENT") == 1 && count("DEMO_FEED") == 1, "Feed removed, incident retained");

            fails(() -> transaction(() -> {
                change("DELETE FROM DEMO_FEED");
                throw new IllegalStateException("abort");
            }), "Forced rollback");
            check(count("DEMO_FEED") == 1, "Rollback restored deleted feed");

            var flat = new Corridor();
            flat.setStartLatitude(30);
            flat.setStartLongitude(30);
            flat.setEndLatitude(30);
            flat.setEndLongitude(32);
            var leg = new Route(flat, 80, start);
            check(Math.abs(leg.distanceTo(30 + 30.0 / 111320, 31) - 30) < 0.00001,
                    "Perpendicular distance to route segment");

            FlightPlan other = new FlightPlan();
            other.setPlanId(818);
            other.setStatus(PlanStatus.APPROVED);
            other.getRoutes().add(new Route(first.getCorridor(), 100, start));
            check(first.findConflict(List.of(other)) == null,
                    "Exactly 15 metres vertical separation is permitted");
            other.getRoutes().clear();
            other.getRoutes().add(new Route(first.getCorridor(), 99, start));
            check(first.findConflict(List.of(other)) != null, "14 metres vertical separation conflicts");
        } finally {
            close();
        }

        var tmp = java.nio.file.Files.createTempDirectory("holm-db-check-");
        String file = "jdbc:h2:" + tmp.resolve("persistent").toAbsolutePath()
                + ";MODE=MySQL;NON_KEYWORDS=OPERATOR,USER,KEY,VALUE";
        try {
            connect(file, "sa", "");
            initializeDemo();
            new FlightPlanController().submitFlightPlan(request("4821"));
            close();
            connect(file, "sa", "");
            initializeDemo();
            check(new FlightPlanController().plans().get(0).route().getWaypoints().size() == 4,
                    "File database survives connection close and restart");
        } finally {
            close();
            java.nio.file.Files.deleteIfExists(tmp.resolve("persistent.mv.db"));
            java.nio.file.Files.deleteIfExists(tmp);
        }
    }
}
