package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class NoFlyZoneDA {
    public List<NoFlyZone> findActiveZones(LocalDateTime start, LocalDateTime end) {
        return list("SELECT * FROM NO_FLY_ZONE WHERE zone_type='PERMANENT' OR (start_time<? AND end_time>?)",
                this::read, end, start);
    }

    private NoFlyZone read(ResultSet r) throws SQLException {
        var value = new NoFlyZone();
        value.setZoneId(r.getInt("zone_id"));
        value.setName(r.getString("name"));
        value.setBoundary(r.getString("boundary"));
        value.setZoneType(r.getString("zone_type"));
        value.setStartTime(time(r, "start_time"));
        value.setEndTime(time(r, "end_time"));
        return value;
    }

    public List<NoFlyZone> all() {
        return list("SELECT * FROM NO_FLY_ZONE ORDER BY zone_id", this::read);
    }
}
