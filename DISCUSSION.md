# How to explain the two Java use cases

## Start with the data, then show the result

Open the editable model in StarUML. Locate holm → domain → entity → FlightPlan. Compare it with skeleton/holm/domain/entity/FlightPlan.java, then src/main/java/holm/domain/entity/FlightPlan.java. The names, visibility and signatures come from the model. The generator gave the method declarations. Validation, the route algorithm, SQL and error handling were added afterward.

The walking skeleton is a small working path through every layer. The best first example is a plan that is rejected for altitude, saved, and displayed again. Both acceptance and rejection pass through the same layers. An invalid timestamp, by contrast, cannot form a valid database row and is returned as a form error.

## UC-06 · Submit Flight Plan

| Step to show | What happens |
| --- | --- |
| Enter 140 m | WebView parses the request. FlightPlanForm turns the fields into a FlightPlanRequest and calls submitFlightPlan. |
| Open FlightPlanController | The controller asks the DA classes for the drone, pilot, corridor and overlapping plan count. It creates the FlightPlan and calls validate. |
| Open FlightPlan.validate | The plan asks Drone and Pilot about eligibility and accumulates reasons. A 140 m ceiling is above the 120 m limit. The plan is rejected and saved with its reasons. |
| Click Revise | FlightPlanDetailsView calls the form, which asks the controller to reload the row. The controller accepts only a rejected plan. Resubmitting creates a new ID, keeping the earlier result available. |
| Change to 85 m | The controller loads applicable zones. Route tests each segment, checks detours and calculates the length. Drone checks that the route uses at most 80% of available range. |
| Show approval | FlightPlanDA writes FLIGHT_PLAN, ROUTE and WAYPOINT. The controller reads back the saved plan. FlightPlanDetailsView prepares the result for the browser. |

**Conflict example.** Two flights at the same moment with 42 m horizontal separation and 14 m vertical separation conflict. With the vertical gap at exactly 15 m they do not. Conflict.between compares only overlapping time intervals. It minimizes the distance between two moving points on each pair of straight legs, including points between waypoints. That catches crossings a waypoint-only check could miss.

If a proposed flight wins priority, explain how a lower-priority approval can be replanned. If a fix changes departure time or altitude, the candidate is checked again. A changed existing plan and the new plan are committed together. ConflictDA sorts their IDs so plan_a is always smaller than plan_b.

## UC-13 · Raise Flight Alert

1. Main schedules a check every two seconds. The simulator supplies positions to FlightPlanDA.record. A stopped feed deliberately sends nothing.
2. AlertController.checkFlights loads flying plans. FlightPlan.detectDeviation first tests silence and then calculates the shortest distance to a route segment. A fresh point 31 m away triggers an off-route deviation. A point exactly 30 m away does not.
3. AlertDA.hasOpenAlert includes OPEN and ACKNOWLEDGED. Polling does not create a second unresolved alert for one flight. A new alert receives a generated ID before its deviation and nearby notifications are inserted.
4. AlertPanel shows the response. Acknowledge records the control-room user and time. A recovered flight can be marked resolved and remains airborne.
5. For a continuing fault, confirm landing. The controller closes the plan, saves INCIDENT and INVOLVED_IN, removes the simulation feed and resolves the alert in the same transaction. No flight history is deleted.

## Questions worth practising

**Why is flight approval outside the form?** A second UI or API must produce the same decision for the same flight. Putting that decision in FlightPlan keeps it reusable and testable.

**Why does the controller call DA classes?** It coordinates the workflow. The DA layer owns connection management, prepared SQL, generated keys and row mapping. Entities have no SQL dependencies. The controller requests an atomic operation through Database.transaction.

**What happens if a database write fails?** The transaction rolls back. For example, a landing cannot leave a persisted incident with an unchanged flight. The tests deliberately delete a simulator row in a failing transaction and verify that it is restored.

**What is the difference between resolve and land?** Resolution after recovery closes the alert only. Confirmed landing closes the flight, adds an incident and closes the alert.

**What did the UML tool actually generate?** The generated Java snapshot contains the structure of the supplied two-case design package. The host ran StarUML’s Java extension. The implementation completed those declarations and added supporting code. The final twelve-use-case model still needs its own comparison.

**What would you improve for production?** Use authenticated roles, external telemetry, approved map data, a more complete planner, reliable message delivery and database-level concurrency protection. The classroom demo serializes work in one process.

## Rehearsal
Close this guide. Trace a rejected request from the browser to a database row and back. Then explain why clicking acknowledge twice is refused, why exactly ten seconds matters and which records would change if the supervisor orders a landing. Open the implementation while answering so you can point to each decision.

