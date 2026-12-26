package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class CorridorDA {
    public Corridor findCorridor(String corridorId) {
        return one("SELECT * FROM CORRIDOR WHERE corridor_id=?", this::read, corridorId);
    }

    private Corridor read(ResultSet r) throws SQLException {
        var value = new Corridor();
        value.setCorridorId(r.getString("corridor_id"));
        value.setName(r.getString("name"));
        value.setStartLatitude(r.getDouble("start_lat"));
        value.setStartLongitude(r.getDouble("start_lon"));
        value.setEndLatitude(r.getDouble("end_lat"));
        value.setEndLongitude(r.getDouble("end_lon"));
        return value;
    }

    public List<Corridor> all() {
        return list("SELECT * FROM CORRIDOR ORDER BY corridor_id", this::read);
    }
}
