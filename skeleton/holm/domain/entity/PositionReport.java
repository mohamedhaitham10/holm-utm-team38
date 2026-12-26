package holm.domain.entity;

import java.io.*;
import java.util.*;

public class PositionReport {

    public PositionReport() {
    }

    private LocalDateTime reportTime;

    private double latitude;

    private double longitude;

    private double altitude;

    public boolean isSilent(LocalDateTime now) {
        // TODO implement here
        return false;
    }

}