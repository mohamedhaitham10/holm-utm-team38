package holm.domain.entity;

import java.io.*;
import java.util.*;

public class Pilot {

    public Pilot() {
    }

    private String licenseNumber;

    private String name;

    private LocalDate licenseExpiry;

    public boolean isLicenseValid(LocalDate onDate) {
        // TODO implement here
        return false;
    }

    public boolean canSupervise(int pilotLoad) {
        // TODO implement here
        return false;
    }

}