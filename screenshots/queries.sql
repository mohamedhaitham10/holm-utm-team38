SELECT plan_id, callsign, payload_weight, max_altitude, status, rejection_reason
FROM flight_plan ORDER BY plan_id;

SELECT alert_id, plan_id, alert_type, alert_status, acknowledged_at, resolved_at
FROM alert ORDER BY alert_id;

SELECT i.incident_id, p.plan_id, i.severity, i.description
FROM incident i JOIN involved_in p ON p.incident_id = i.incident_id;
