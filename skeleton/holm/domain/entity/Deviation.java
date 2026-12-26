package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Deviation {

    public Deviation() {
    }

    private int deviationId;

    private LocalDateTime detectedAt;

    private double distanceFromRoute;

    private DeviationType deviationType;

    private FlightPlan plan;

    public Deviation(FlightPlan plan, DeviationType type, double distance) {
        // TODO implement here
    }

}