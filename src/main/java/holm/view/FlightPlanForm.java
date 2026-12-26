package holm.view;

import java.time.*;
import java.util.*;
import holm.domain.controller.*;
import static holm.view.Presentation.*;
import holm.domain.entity.*;

public class FlightPlanForm {
    private FlightPlanController controller;
    private FlightPlanDetailsView detailsView;

    public void submitFlightPlan() {
        FlightPlanRequest request = new FlightPlanRequest();
        request.setCallsign(field("callsign").toUpperCase(Locale.ROOT));
        request.setRegistrationNumber(field("registrationNumber"));
        request.setPilotLicense(field("pilotLicense"));
        request.setCorridorId(field("corridorId"));
        request.setMissionCategory(field("missionCategory"));
        request.setOperationMode(field("operationMode"));
        request.setPayloadWeight(Double.parseDouble(field("payloadWeight")));
        request.setMaxAltitude(Double.parseDouble(field("maxAltitude")));
        request.setWindowStart(LocalDateTime.parse(field("windowStart")));
        request.setWindowEnd(LocalDateTime.parse(field("windowEnd")));
        request.setPriorityClass(PriorityClass.valueOf(field("priorityClass")));

        FlightPlan plan = controller.submitFlightPlan(request);
        if (plan.getStatus() == PlanStatus.APPROVED)
            detailsView.displayApproval(plan);
        else
            detailsView.displayRejection(plan);
        output = detailsView.output;
    }

    public void openForRevision(int planId) {
        displayPlanForRevision(controller.requestRevision(planId));
    }

    public void displayPlanForRevision(FlightPlan plan) {
        output = planData(plan);
    }

    private Map<String, String> fields;
    Object output;

    public FlightPlanForm(Map<String, String> fields) {
        controller = new FlightPlanController();
        detailsView = new FlightPlanDetailsView(this);
        this.fields = fields;
    }

    private String field(String name) {
        if (!fields.containsKey(name))
            throw new IllegalArgumentException("Missing " + name);
        return fields.get(name).strip();
    }

    Object revise(int id) {
        detailsView.planId = id;
        detailsView.requestRevision();
        return output;
    }

    Object catalog() {
        return obj(
                "drones", controller.drones().stream()
                        .map(d -> obj("id", d.getRegistrationNumber(), "label", d.getModel()))
                        .toList(),
                "pilots", controller.pilots().stream()
                        .map(p -> obj("id", p.getLicenseNumber(), "label", p.getName()))
                        .toList(),
                "corridors", controller.corridors().stream().map(Presentation::corridor).toList(),
                "zones", controller.zones().stream()
                        .map(z -> z.vertices().stream().map(Presentation::point).toList())
                        .toList(),
                "now", LocalDateTime.now().withNano(0));
    }
}
