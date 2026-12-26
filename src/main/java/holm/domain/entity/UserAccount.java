package holm.domain.entity;

import java.time.*;
import java.util.*;

public class UserAccount {
    private int userId;
    private String fullName;
    private String email;
    private String role;

    public int getUserId() { return userId; }
    public void setUserId(int value) { userId = value; }

    public String getFullName() { return fullName; }
    public void setFullName(String value) { fullName = value; }

    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }

    public String getRole() { return role; }
    public void setRole(String value) { role = value; }
}
