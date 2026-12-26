package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Conflict {

    public Conflict() {
    }

    private int conflictId;

    private LocalDateTime detectedAt;

    private double latitude;

    private double longitude;

    private double altitude;

    private double horizontalDistance;

    private double verticalDistance;

    private String resolutionAction;

    private FlightPlan[] plans;

}