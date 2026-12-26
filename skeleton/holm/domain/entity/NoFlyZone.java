package holm.domain.entity;

import java.io.*;
import java.util.*;

public class NoFlyZone {

    public NoFlyZone() {
    }

    private int zoneId;

    private String name;

    private String boundary;

    private String zoneType;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    public boolean contains(double latitude, double longitude) {
        // TODO implement here
        return false;
    }

}