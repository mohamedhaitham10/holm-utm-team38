package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Corridor {
    private String corridorId;
    private String name;
    private double startLatitude;
    private double startLongitude;
    private double endLatitude;
    private double endLongitude;

    public String getCorridorId() { return corridorId; }
    public void setCorridorId(String value) { corridorId = value; }

    public String getName() { return name; }
    public void setName(String value) { name = value; }

    public double getStartLatitude() { return startLatitude; }
    public void setStartLatitude(double value) { startLatitude = value; }

    public double getStartLongitude() { return startLongitude; }
    public void setStartLongitude(double value) { startLongitude = value; }

    public double getEndLatitude() { return endLatitude; }
    public void setEndLatitude(double value) { endLatitude = value; }

    public double getEndLongitude() { return endLongitude; }
    public void setEndLongitude(double value) { endLongitude = value; }
}
