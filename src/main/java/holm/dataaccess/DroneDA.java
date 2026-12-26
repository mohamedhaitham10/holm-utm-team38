package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class DroneDA {
    public Drone findDrone(String registrationNumber) {
        return one("SELECT * FROM DRONE WHERE registration_number=?", this::read, registrationNumber);
    }

    private Drone read(ResultSet r) throws SQLException {
        var value = new Drone();
        value.setRegistrationNumber(r.getString("registration_number"));
        value.setModel(r.getString("model"));
        value.setMaxPayload(r.getDouble("max_payload"));
        value.setBatteryRange(r.getDouble("battery_range"));
        value.setMaxWindSpeed(r.getDouble("max_wind_speed"));
        value.setLastMaintenanceDate(r.getDate("last_maintenance_date").toLocalDate());
        value.setRemoteIdDevice(r.getString("remote_id_device"));
        return value;
    }

    public List<Drone> all() {
        return list("SELECT * FROM DRONE ORDER BY registration_number", this::read);
    }
}
