# HOLM UTM · Team 38
C-SW312 • Deliverable 5 • Project 3 • Java implementation

UC-06 submits and revises flight plans. UC-13 monitors simulated aircraft, records alerts and lets a supervisor resolve them or order landing. The Java HTTP server listens only on 127.0.0.1. All times use Cairo local time.

**Scope.** This project covers the two supplied StarUML realizations. A consolidated design model for the twelve selected use cases is still required for final team-wide consistency. The Part I report is outside this package. AI assistance was used for implementation and tests under the student-reported verbal exception. The initial skeleton is conventional StarUML Java generator output.

## Run
* The full Windows x64 ZIP includes HOLM.jar, the H2 driver and a Java runtime. Extract all files before launching. The JAR embeds schema.sql, demo.sql, index.html, app.js and style.css from src/main/resources. Run Build.cmd with a JDK 17+ after changing code or resources.
* FlightPlanRequest belongs to holm.domain.entity. FlightPlanController accepts this object when an operator submits a plan.
* In this Windows bundle, extract the entire folder to a writable location. Double-click Run.cmd and leave its console open. Test.cmd runs the isolated checks. This standalone build includes Java and an H2 driver.
* From a **source checkout on Windows**, install a JDK 17 or newer and run Run.cmd. Build.cmd downloads the pinned H2 driver from Maven Central on the first build and checks its checksum. Test.cmd runs the integration suite.
* With a JDK and Maven on any platform run `mvn compile exec:java` in the repository root. Maven fetches the dependencies.
* Open [HOLM](http://127.0.0.1:8738/) if the browser did not open. Stop the console with Ctrl+C. Only one server should use the file at a time. The local database is data/holm.mv.db. Use an empty working directory or an isolated new copy for a fresh demo. Avoid deleting an existing database.

## Five-minute demonstration
1. In **Submit Flight Plan**, keep DAL-125, Nadia, the Wingcopter and NC-COR-01. Change altitude to **140**. Submit and show the saved rejection. Use **Revise plan**, change it to **85**, then resubmit. The first plan remains in history. A separate approved row contains a route with four timed fixes.
2. Click **Launch in simulator**. The supervisor sees a moving marker. Click **Off route**, then **Acknowledge**. Try **Mark resolved** while still off route. The domain refuses. Click **On route** and then **Mark resolved**.
3. Click **Stop signal** and allow 10–14 seconds for the timeout and display refresh. Acknowledge the new alert. Click **Order landing** and confirm. Show the incident number, the two resolved alerts under **All alerts**, and the completed plan under **Drone Operator → My Flight Plans**.
4. For a conflict, use a different future window. Submit two plans with the same start time, route and altitude, using different aircraft and 1.8 kg payloads. Make the second emergency. Reopen the first plan to see the changed route version. NC-COR-02 demonstrates a blocked endpoint. NC-COR-04 demonstrates a detour.
5. Restart the app and check **My Flight Plans**. Status, reasons, route versions, incidents and alert history persist. If you repeat before landing, use a new departure window or a free drone.

## Architecture and evidence
| Area | Evidence |
| --- | --- |
| Model | [Editable StarUML file](model/HOLM_D5.mdj) and its holm package |
| Transformation | [Generated skeleton](skeleton/holm), [headless host](tools/generate.cjs) and [StarUML Java 0.9.7](tools/staruml) |
| UI-01 / UI-03 | FlightPlanForm, FlightPlanDetailsView, WebView and the browser files in src/main/resources |
| UI-04 / UI-05 | AlertPanel, live map, simulator and confirmation dialog |
| Domain | [Controllers](src/main/java/holm/domain/controller) and [entities](src/main/java/holm/domain/entity) |
| JDBC | [Data access](src/main/java/holm/dataaccess), [schema](src/main/resources/schema.sql) and [demo data](src/main/resources/demo.sql) |
| Verification | [Java suite](src/test/java/holm/dataaccess/IntegrationTest.java), [browser regression](tests/browser.cjs) and [trace check](tools/verify.py) |
| Discussion | [Walkthrough and oral questions](DISCUSSION.md) |
| Tracking | [Team timeline](https://students-team-u41h17ww.atlassian.net/jira/software/projects/HOLM/boards/3/timeline) |

### Reproduce the transformation
With Node.js run `node tools/generate.cjs out/new-skeleton` from the root, choosing a fresh destination. The host loads the StarUML model, resolves IDs and supplies the subset of StarUML's model and repository API used by the bundled official generator. It treats unspecified reverse ends as non-navigable. The extension generates the skeleton. It was invoked headlessly, without a GUI export. Source of the MIT-licensed extension is [staruml/staruml-java](https://github.com/staruml/staruml-java). The copyright and permission notice is in tools/staruml/LICENSE.txt. This copy suppresses generated comments and TODO placeholders.

The snapshot deliberately retains plugin defaults including stub returns and incomplete cross-package imports. Compile only src/main/java. The implementation fixes imports, adds accessors, supplies method bodies, and adds HTTP, transaction and simulation helpers. There are 29 classes, five enumerations and no UML interfaces in this package. Database.Reader is a Java-only callback interface. Run `python tools/verify.py` to compare the model declarations to source. The check covers declared structure and selected dependency boundaries. It cannot prove behavior or check absent use cases.

### Database choices
The demo uses file-backed H2 2.3.232 through JDBC in MySQL mode. The schema is the supplied MySQL DDL without its DROP DATABASE, CREATE DATABASE and USE statements. Initialization seeds a single demo operator and supervisor only when FLIGHT_PLAN is absent. DEMO_FEED is the one extra simulator table. Never run the destructive original script on a shared database.

For an optional MySQL 8 trial, prepare an **empty, dedicated demo schema** and a user allowed to create and modify its tables. Set HOLM_URL to a JDBC URL such as `jdbc:mysql://localhost:3306/holm_demo`, and set HOLM_USER and HOLM_PASSWORD privately in your process environment. Run `mvn compile exec:java` to include Connector/J. The isolated Windows package always chooses local H2. The MySQL path has not been exercised against a live server.

### Tests
The compiled Java suite uses isolated in-memory and temporary disk databases. Run `mvn test-compile exec:java -Dexec.mainClass=holm.dataaccess.IntegrationTest -Dexec.classpathScope=test` or Test.cmd. The class uses a main method, so running Maven test alone does not run these assertions. The browser test requires compiled classes under out, the H2 jar under lib, Node and Playwright with Chromium. Set CHROME_PATH to a local Chrome executable if needed, then run `node tests/browser.cjs`. The test uses port 18738 and a separate memory database. It creates diagnostic screenshots under out.

### Assumptions and limits
* This is a single-operator teaching simulator. The role switch is for demonstrating screens and is not authentication. The map is a local schematic. Flight launch, positions and landing are simulated. Warnings to nearby aircraft are recorded in NOTIFIES and displayed in the panel. There is no connection to real drones, external dispatch or messaging.
* Planning uses a local metre approximation for New Cairo, constant-altitude legs at 15 m/s, four waypoints, bounded detour candidates and a two-hour search allowance. Delay candidates are 60 and 300 seconds within the window, then a 15 m altitude reduction and two lateral options. Every candidate must pass the zone, battery and traffic checks. The search is bounded and can reject a path that a more general planner could find.
* An overlapping reservation for the same drone is refused. The pilot load is the count of overlapping active reservations. Priority order is emergency, commercial, leisure. Equal priority keeps the existing booking. In-flight traffic is protected. Candidate route versions are retained for explanation. The latest version is used for monitoring.
* Active alerts include acknowledged ones. Silence is at least 10 seconds, off-route is strictly over 30 m, and the nearby warning radius is assumed to be 1 km. Recovery requires a fresh on-route report. The simulator treats a confirmed landing order as immediate completion in line with the supplied sequence. A single serialized connection is intended for local coursework, not operational traffic control.
* The supplied diagrams and the D4 mockups differ on timing. The UC-13 sequence and SRS determine the 10-second rule. Static mockup data without a persisted source is omitted. Real weather, registration, legal airspace feeds and the remaining use cases are outside this slice.

