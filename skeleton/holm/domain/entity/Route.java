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
    }

    public boolean avoidZones(List<NoFlyZone> zones) {
        return false;
    }

    public double getLength() {
        return 0.0d;
    }

    public double distanceTo(double latitude, double longitude) {
        return 0.0d;
    }

}