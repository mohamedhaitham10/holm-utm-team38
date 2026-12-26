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
        return false;
    }

    public boolean canSupervise(int pilotLoad) {
        return false;
    }

}