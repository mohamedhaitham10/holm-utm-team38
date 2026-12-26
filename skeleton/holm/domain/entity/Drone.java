package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Drone {

    public Drone() {
    }

    private String registrationNumber;

    private String model;

    private double maxPayload;

    private double batteryRange;

    private double maxWindSpeed;

    private LocalDate lastMaintenanceDate;

    private String remoteIdDevice;

    public boolean isMaintained(LocalDate onDate) {
        return false;
    }

    public boolean canCarry(double payload) {
        return false;
    }

    public boolean canFly(double distance) {
        return false;
    }

}