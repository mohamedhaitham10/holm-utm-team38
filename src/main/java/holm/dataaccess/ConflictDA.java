package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class ConflictDA {
    public void saveConflict(Conflict conflict) {
        var p = conflict.getPlans();
        int x = p[0].getPlanId(), y = p[1].getPlanId();
        conflict.setConflictId(insert(
                "INSERT INTO CONFLICT(plan_a,plan_b,detected_at,latitude,longitude,altitude,horizontal_distance,vertical_distance,resolution_action) VALUES(?,?,?,?,?,?,?,?,?)",
                Math.min(x, y), Math.max(x, y), conflict.getDetectedAt(), conflict.getLatitude(),
                conflict.getLongitude(), conflict.getAltitude(), conflict.getHorizontalDistance(),
                conflict.getVerticalDistance(), conflict.getResolutionAction()));
    }
}
