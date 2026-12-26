package holm.view;

import java.time.*;
import java.util.*;
import holm.domain.controller.*;
import static holm.view.Presentation.*;
import holm.domain.entity.*;

public class FlightPlanDetailsView {
    public void displayApproval(FlightPlan plan) {
        output = planData(plan);
    }

    public void displayRejection(FlightPlan plan) {
        planId = plan.getPlanId();
        output = planData(plan);
    }

    public void requestRevision() {
        form.openForRevision(planId);
    }

    Object output;
    int planId;
    private final FlightPlanForm form;

    FlightPlanDetailsView(FlightPlanForm form) {
        this.form = form;
    }
}
