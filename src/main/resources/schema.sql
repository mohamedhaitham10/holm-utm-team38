-- HOLM UTM database, Team 38. MySQL 8.
-- Built from our ERD (Database Deliverable 1) and relational schema.
-- Lines marked [D5] are additions the D4 screens need.

-- 1. Operators, pilots, drones and staff
CREATE TABLE OPERATOR (
  license_number VARCHAR(30) PRIMARY KEY,
  company_name   VARCHAR(100) NOT NULL,
  contact_name   VARCHAR(100) NOT NULL,
  contact_phone  VARCHAR(30),
  contact_email  VARCHAR(100)
);
CREATE TABLE PILOT (
  license_number   VARCHAR(30) PRIMARY KEY,
  name             VARCHAR(100) NOT NULL,
  license_expiry   DATE NOT NULL,
  operator_license VARCHAR(30) NOT NULL,
  FOREIGN KEY (operator_license) REFERENCES OPERATOR(license_number)
);
CREATE TABLE DRONE (
  registration_number   VARCHAR(30) PRIMARY KEY,
  model                 VARCHAR(60) NOT NULL,
  max_payload           DOUBLE NOT NULL,          -- kg
  battery_range         DOUBLE NOT NULL,          -- metres on a full battery
  max_wind_speed        DOUBLE NOT NULL,          -- m/s
  last_maintenance_date DATE NOT NULL,
  remote_id_device      VARCHAR(40),
  operator_license      VARCHAR(30) NOT NULL,
  FOREIGN KEY (operator_license) REFERENCES OPERATOR(license_number)
);
CREATE TABLE USER_ACCOUNT (
  user_id          INT AUTO_INCREMENT PRIMARY KEY,
  full_name        VARCHAR(100) NOT NULL,
  email            VARCHAR(100) NOT NULL UNIQUE,
  role             ENUM('OPERATOR_STAFF','CONTROL_ROOM','SECURITY','LICENSING','ADMIN') NOT NULL,
  operator_license VARCHAR(30),                   -- empty for Authority staff
  FOREIGN KEY (operator_license) REFERENCES OPERATOR(license_number)
);
CREATE TABLE API_KEY (
  key_id           INT AUTO_INCREMENT PRIMARY KEY,
  operator_license VARCHAR(30) NOT NULL,
  issued_at        DATETIME NOT NULL,
  revoked_at       DATETIME,
  key_status       ENUM('ACTIVE','REVOKED') NOT NULL DEFAULT 'ACTIVE',
  FOREIGN KEY (operator_license) REFERENCES OPERATOR(license_number)
);
CREATE TABLE MAP_ACCESS_LOG (
  log_id    INT AUTO_INCREMENT PRIMARY KEY,
  user_id   INT NOT NULL,
  opened_at DATETIME NOT NULL,
  FOREIGN KEY (user_id) REFERENCES USER_ACCOUNT(user_id)
);
CREATE TABLE NO_FLY_ZONE (
  zone_id          INT AUTO_INCREMENT PRIMARY KEY,
  name             VARCHAR(100) NOT NULL,
  boundary         TEXT NOT NULL,                 -- polygon as "lat,lon;lat,lon;..."
  zone_type        ENUM('PERMANENT','TEMPORARY') NOT NULL,
  start_time       DATETIME,
  end_time         DATETIME,
  is_security_zone BOOLEAN NOT NULL DEFAULT FALSE,
  reason           VARCHAR(255),                  -- [D5] UI-06, never shown to operators (FR-3.2)
  declared_by      INT NOT NULL,
  FOREIGN KEY (declared_by) REFERENCES USER_ACCOUNT(user_id),
  CHECK (zone_type = 'PERMANENT' OR (start_time IS NOT NULL AND end_time > start_time))
);

-- 2. Flight plans and routes
CREATE TABLE CORRIDOR (                           -- [D5] UI-01 corridor list
  corridor_id VARCHAR(20) PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  start_lat   DOUBLE NOT NULL,
  start_lon   DOUBLE NOT NULL,
  end_lat     DOUBLE NOT NULL,
  end_lon     DOUBLE NOT NULL
);
CREATE TABLE FLIGHT_PLAN (
  plan_id          INT AUTO_INCREMENT PRIMARY KEY,
  callsign         VARCHAR(20) NOT NULL,          -- [D5] UI-01
  drone_reg        VARCHAR(30) NOT NULL,
  pilot_license    VARCHAR(30) NOT NULL,
  corridor_id      VARCHAR(20) NOT NULL,          -- [D5] UI-01
  mission_category VARCHAR(60) NOT NULL,          -- [D5] UI-01
  operation_mode   VARCHAR(60) NOT NULL,          -- [D5] UI-01
  payload_weight   DOUBLE NOT NULL,
  max_altitude     DOUBLE NOT NULL,               -- [D5] UI-01
  takeoff_lat      DOUBLE NOT NULL,               -- copied from the corridor
  takeoff_lon      DOUBLE NOT NULL,
  landing_lat      DOUBLE NOT NULL,
  landing_lon      DOUBLE NOT NULL,
  window_start     DATETIME NOT NULL,
  window_end       DATETIME NOT NULL,
  priority_class   ENUM('EMERGENCY','COMMERCIAL','LEISURE') NOT NULL,
  status           ENUM('REQUESTED','APPROVED','REJECTED','ON_HOLD','FLYING','COMPLETED') NOT NULL,
  rejection_reason TEXT,                          -- one reason per line
  submitted_at     DATETIME NOT NULL,
  completed_at     DATETIME,
  rejected_at      DATETIME,
  reviewed_by      INT,
  review_date      DATETIME,
  review_result    ENUM('PENDING','GENUINE','MISUSE'),
  review_note      TEXT,                          -- [D5] UI-09
  FOREIGN KEY (drone_reg) REFERENCES DRONE(registration_number),
  FOREIGN KEY (pilot_license) REFERENCES PILOT(license_number),
  FOREIGN KEY (corridor_id) REFERENCES CORRIDOR(corridor_id),
  FOREIGN KEY (reviewed_by) REFERENCES USER_ACCOUNT(user_id),
  CHECK (window_end > window_start)
);
CREATE TABLE ROUTE (
  plan_id       INT NOT NULL,
  version_no    INT NOT NULL,
  created_at    DATETIME NOT NULL,
  change_reason VARCHAR(100) NOT NULL,
  PRIMARY KEY (plan_id, version_no),
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id)
);
CREATE TABLE WAYPOINT (
  plan_id       INT NOT NULL,
  version_no    INT NOT NULL,
  seq_no        INT NOT NULL,
  latitude      DOUBLE NOT NULL,
  longitude     DOUBLE NOT NULL,
  altitude      DOUBLE NOT NULL,
  expected_time DATETIME NOT NULL,
  PRIMARY KEY (plan_id, version_no, seq_no),
  FOREIGN KEY (plan_id, version_no) REFERENCES ROUTE(plan_id, version_no)
);
CREATE TABLE POSITION_REPORT (
  plan_id     INT NOT NULL,
  report_time DATETIME NOT NULL,
  latitude    DOUBLE NOT NULL,
  longitude   DOUBLE NOT NULL,
  altitude    DOUBLE NOT NULL,
  PRIMARY KEY (plan_id, report_time),
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id)
);
CREATE TABLE FLIGHT_FEE (
  fee_id        INT AUTO_INCREMENT PRIMARY KEY,
  plan_id       INT NOT NULL UNIQUE,              -- one fee per flight
  amount        DECIMAL(10,2) NOT NULL,
  rate_type     ENUM('PEAK','OFF_PEAK') NOT NULL,
  calculated_at DATETIME NOT NULL,
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id)
);

-- 3. Conflicts, alerts and incidents
CREATE TABLE CONFLICT (                           -- our design note keeps plan_a < plan_b; the DA class does this
  conflict_id         INT AUTO_INCREMENT PRIMARY KEY,
  plan_a              INT NOT NULL,
  plan_b              INT NOT NULL,
  detected_at         DATETIME NOT NULL,
  latitude            DOUBLE NOT NULL,
  longitude           DOUBLE NOT NULL,
  altitude            DOUBLE NOT NULL,
  horizontal_distance DOUBLE NOT NULL,
  vertical_distance   DOUBLE NOT NULL,
  resolution_action   VARCHAR(100) NOT NULL,
  FOREIGN KEY (plan_a) REFERENCES FLIGHT_PLAN(plan_id),
  FOREIGN KEY (plan_b) REFERENCES FLIGHT_PLAN(plan_id),
  CHECK (plan_a < plan_b)
);
CREATE TABLE ALERT (
  alert_id        INT AUTO_INCREMENT PRIMARY KEY,
  plan_id         INT,                            -- empty for an unknown drone
  alert_type      ENUM('DEVIATION','SIGNAL_LOST','LOW_BATTERY','NEAR_CLOSED_AREA','UNKNOWN_DRONE') NOT NULL,
  raised_at       DATETIME NOT NULL,
  alert_status    ENUM('OPEN','ACKNOWLEDGED','RESOLVED') NOT NULL DEFAULT 'OPEN',
  handled_by      INT,
  acknowledged_at DATETIME,
  resolved_at     DATETIME,
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id),
  FOREIGN KEY (handled_by) REFERENCES USER_ACCOUNT(user_id)
);
CREATE TABLE DEVIATION (
  deviation_id        INT AUTO_INCREMENT PRIMARY KEY,
  plan_id             INT NOT NULL,
  alert_id            INT NOT NULL UNIQUE,        -- one alert per deviation
  detected_at         DATETIME NOT NULL,
  distance_from_route DOUBLE NOT NULL,
  deviation_type      ENUM('OFF_ROUTE','SIGNAL_LOST') NOT NULL,
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id),
  FOREIGN KEY (alert_id) REFERENCES ALERT(alert_id)
);
CREATE TABLE NOTIFIES (
  alert_id INT NOT NULL,
  plan_id  INT NOT NULL,
  sent_at  DATETIME NOT NULL,
  PRIMARY KEY (alert_id, plan_id),
  FOREIGN KEY (alert_id) REFERENCES ALERT(alert_id),
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id)
);
CREATE TABLE INCIDENT (
  incident_id   INT AUTO_INCREMENT PRIMARY KEY,
  incident_date DATETIME NOT NULL,
  severity      ENUM('MINOR','SERIOUS') NOT NULL,
  description   TEXT NOT NULL
);
CREATE TABLE INVOLVED_IN (
  incident_id INT NOT NULL,
  plan_id     INT NOT NULL,
  PRIMARY KEY (incident_id, plan_id),
  FOREIGN KEY (incident_id) REFERENCES INCIDENT(incident_id),
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id)
);

-- 4. Weather checks
CREATE TABLE WEATHER_READING (
  reading_id  INT AUTO_INCREMENT PRIMARY KEY,
  recorded_at DATETIME NOT NULL,
  latitude    DOUBLE NOT NULL,
  longitude   DOUBLE NOT NULL,
  wind_speed  DOUBLE NOT NULL
);
CREATE TABLE CHECKED_WITH (
  plan_id      INT NOT NULL,
  reading_id   INT NOT NULL,
  check_time   DATETIME NOT NULL,
  check_result ENUM('OK','HOLD') NOT NULL,
  PRIMARY KEY (plan_id, reading_id),
  FOREIGN KEY (plan_id) REFERENCES FLIGHT_PLAN(plan_id),
  FOREIGN KEY (reading_id) REFERENCES WEATHER_READING(reading_id)
);

-- 5. Residential areas and drone stations (later phase)
CREATE TABLE RESIDENTIAL_AREA (
  area_id              INT AUTO_INCREMENT PRIMARY KEY,
  name                 VARCHAR(100) NOT NULL,
  boundary             TEXT NOT NULL,
  resident_count       INT NOT NULL,
  max_flights_per_hour INT NOT NULL
);
CREATE TABLE PASSES_OVER (
  plan_id    INT NOT NULL,
  version_no INT NOT NULL,
  area_id    INT NOT NULL,
  PRIMARY KEY (plan_id, version_no, area_id),
  FOREIGN KEY (plan_id, version_no) REFERENCES ROUTE(plan_id, version_no),
  FOREIGN KEY (area_id) REFERENCES RESIDENTIAL_AREA(area_id)
);
CREATE TABLE ALLOCATED (
  operator_license VARCHAR(30) NOT NULL,
  area_id          INT NOT NULL,
  hourly_quota     INT NOT NULL,
  PRIMARY KEY (operator_license, area_id),
  FOREIGN KEY (operator_license) REFERENCES OPERATOR(license_number),
  FOREIGN KEY (area_id) REFERENCES RESIDENTIAL_AREA(area_id)
);
CREATE TABLE DRONE_STATION (
  station_id  INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  station_lat DOUBLE NOT NULL,
  station_lon DOUBLE NOT NULL
);
CREATE TABLE PAD_SLOT (
  station_id INT NOT NULL,
  slot_no    INT NOT NULL,
  slot_type  ENUM('CHARGING_PAD','LANDING_SLOT') NOT NULL,
  PRIMARY KEY (station_id, slot_no),
  FOREIGN KEY (station_id) REFERENCES DRONE_STATION(station_id)
);
CREATE TABLE BOOKING (
  booking_id       INT AUTO_INCREMENT PRIMARY KEY,
  operator_license VARCHAR(30) NOT NULL,
  station_id       INT NOT NULL,
  slot_no          INT NOT NULL,
  start_time       DATETIME NOT NULL,
  end_time         DATETIME NOT NULL,
  booking_status   ENUM('BOOKED','CANCELLED') NOT NULL DEFAULT 'BOOKED',
  FOREIGN KEY (operator_license) REFERENCES OPERATOR(license_number),
  FOREIGN KEY (station_id, slot_no) REFERENCES PAD_SLOT(station_id, slot_no),
  CHECK (end_time > start_time)
);
