package holm.dataaccess;

import java.time.*;
import java.util.*;
import java.sql.*;
import static holm.dataaccess.Database.*;
import holm.domain.entity.*;

public class UserAccountDA {
    public UserAccount findUser(int userId) {
        return one("SELECT * FROM USER_ACCOUNT WHERE user_id=?", this::read, userId);
    }

    private UserAccount read(ResultSet r) throws SQLException {
        var value = new UserAccount();
        value.setUserId(r.getInt("user_id"));
        value.setFullName(r.getString("full_name"));
        value.setEmail(r.getString("email"));
        value.setRole(r.getString("role"));
        return value;
    }

    public List<UserAccount> all() {
        return list("SELECT * FROM USER_ACCOUNT ORDER BY user_id", this::read);
    }
}
