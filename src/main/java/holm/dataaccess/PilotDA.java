package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class PilotDA {
    public Pilot findPilot(String licenseNumber) {
        return one("SELECT * FROM PILOT WHERE license_number=?", this::read, licenseNumber);
    }

    private Pilot read(ResultSet r) throws SQLException {
        var value = new Pilot();
        value.setLicenseNumber(r.getString("license_number"));
        value.setName(r.getString("name"));
        value.setLicenseExpiry(r.getDate("license_expiry").toLocalDate());
        return value;
    }

    public List<Pilot> all() {
        return list("SELECT * FROM PILOT ORDER BY license_number", this::read);
    }
}
