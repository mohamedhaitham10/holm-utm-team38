package holm.domain.entity;

import java.time.*;
import java.util.*;

public class Operator {
    private String licenseNumber;
    private String companyName;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private List<Drone> drones = new ArrayList<>();
    private List<Pilot> pilots = new ArrayList<>();

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String value) { licenseNumber = value; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String value) { companyName = value; }

    public String getContactName() { return contactName; }
    public void setContactName(String value) { contactName = value; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String value) { contactPhone = value; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String value) { contactEmail = value; }

    public List<Drone> getDrones() { return drones; }
    public void setDrones(List<Drone> value) { drones = value; }

    public List<Pilot> getPilots() { return pilots; }
    public void setPilots(List<Pilot> value) { pilots = value; }
}
