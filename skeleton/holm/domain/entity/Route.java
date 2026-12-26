package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Route {

    public Route() {
    }

    private int versionNo;

    private LocalDateTime createdAt;

    private String changeReason;

    private List<Waypoint> waypoints;

    public Route(Corridor corridor, double altitude, LocalDateTime departure) {
        // TODO implement here
    }

    public boolean avoidZones(List<NoFlyZone> zones) {
        // TODO implement here
        return false;
    }

    public double getLength() {
        // TODO implement here
        return 0.0d;
    }

    public double distanceTo(double latitude, double longitude) {
        // TODO implement here
        return 0.0d;
    }

}