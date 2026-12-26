package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Pilot {
    private String licenseNumber;
    private String name;
    private LocalDate licenseExpiry;

    public boolean isLicenseValid(LocalDate onDate) {
        return !licenseExpiry.isBefore(onDate);
    }

    public boolean canSupervise(int pilotLoad) {
        return pilotLoad < 5;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String value) { licenseNumber = value; }

    public String getName() { return name; }
    public void setName(String value) { name = value; }

    public LocalDate getLicenseExpiry() { return licenseExpiry; }
    public void setLicenseExpiry(LocalDate value) { licenseExpiry = value; }
}
