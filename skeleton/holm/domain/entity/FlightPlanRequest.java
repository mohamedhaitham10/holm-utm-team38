package holm.domain.entity;

import java.io.*;
import java.util.*;

public class FlightPlanRequest {

    public FlightPlanRequest() {
    }

    private String callsign;

    private String registrationNumber;

    private String pilotLicense;

    private String corridorId;

    private String missionCategory;

    private String operationMode;

    private double payloadWeight;

    private double maxAltitude;

    private LocalDateTime windowStart;

    private LocalDateTime windowEnd;

    private PriorityClass priorityClass;

}