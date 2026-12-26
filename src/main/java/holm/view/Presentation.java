package holm.view;

import java.util.*;
import java.util.stream.Collectors;
import holm.domain.entity.*;

final class Presentation {
    static Map<String, Object> obj(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2)
            result.put((String) pairs[i], pairs[i + 1]);
        return result;
    }

    static Object point(Waypoint w) {
        return obj(
                "lat", w.getLatitude(),
                "lon", w.getLongitude(),
                "alt", w.getAltitude(),
                "at", w.getExpectedTime());
    }

    static Object corridor(Corridor c) {
        return obj(
                "id", c.getCorridorId(),
                "label", c.getName(),
                "path", List.of(
                        obj("lat", c.getStartLatitude(), "lon", c.getStartLongitude()),
                        obj("lat", c.getEndLatitude(), "lon", c.getEndLongitude())));
    }

    static Object planData(FlightPlan p) {
        PositionReport r = p.getLastReport();
        return obj(
                "id", p.getPlanId(),
                "callsign", p.getCallsign(),
                "status", p.getStatus(),
                "reasons", p.getRejectionReasons(),
                "missionCategory", p.getMissionCategory(),
                "operationMode", p.getOperationMode(),
                "windowStart", p.getWindowStart(),
                "windowEnd", p.getWindowEnd(),
                "priorityClass", p.getPriorityClass(),
                "maxAltitude", p.getMaxAltitude(),
                "payloadWeight", p.getPayloadWeight(),
                "registrationNumber", p.getDrone().getRegistrationNumber(),
                "pilotLicense", p.getPilot().getLicenseNumber(),
                "corridorId", p.getCorridor().getCorridorId(),
                "review", p.getReviewResult(),
                "routes", p.getRoutes().stream()
                        .map(v -> obj(
                                "version", v.getVersionNo(),
                                "reason", v.getChangeReason(),
                                "points", v.getWaypoints().stream().map(Presentation::point).toList()))
                        .toList(),
                "report", r == null ? null : obj(
                        "lat", r.getLatitude(),
                        "lon", r.getLongitude(),
                        "alt", r.getAltitude(),
                        "at", r.getReportTime()));
    }

    static Object alertData(Alert a) {
        return obj(
                "id", a.getAlertId(),
                "plan", a.getPlan().getPlanId(),
                "callsign", a.getPlan().getCallsign(),
                "type", a.getAlertType(),
                "status", a.getAlertStatus(),
                "distance", Math.round(a.getDeviation().getDistanceFromRoute()),
                "raised", a.getRaisedAt(),
                "ack", a.getAcknowledgedAt(),
                "resolved", a.getResolvedAt(),
                "warnings", a.getWarnings(),
                "handler", a.getHandledBy() == null ? null : a.getHandledBy().getFullName());
    }

    static String json(Object value) {
        if (value == null || value instanceof Number || value instanceof Boolean)
            return String.valueOf(value);
        if (value instanceof Map<?, ?> m)
            return m.entrySet().stream().map(e -> json(e.getKey()) + ":" + json(e.getValue()))
                    .collect(Collectors.joining(",", "{", "}"));
        if (value instanceof Collection<?> list)
            return list.stream().map(Presentation::json).collect(Collectors.joining(",", "[", "]"));

        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toString().toCharArray()) {
            if (c == '"' || c == '\\')
                out.append('\\').append(c);
            else if (c < 32)
                out.append(String.format("\\u%04x", (int) c));
            else
                out.append(c);
        }
        return out.append('"').toString();
    }
}
