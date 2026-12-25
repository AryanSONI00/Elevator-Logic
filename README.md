# Elevator Logic

A Java console project for simulating elevator movement in a configurable building. It currently models individual elevators, building setup, and external hall requests. Dispatch and passenger interaction are planned next.

## Project structure

- `src/main/java/com/aryansoni/elevator/app/` — console entry point
- `src/main/java/com/aryansoni/elevator/building/` — building configuration
- `src/main/java/com/aryansoni/elevator/controller/` — route snapshots, mutable route simulation, and hall-request allocation
- `src/main/java/com/aryansoni/elevator/model/` — elevator, request, direction, and state classes
- `docs/` — project objective and elevator logic reference documents
- `run.ps1` — compiles the Java sources and launches the demo

## Classes

- **`Elevator`** stores car destinations separately from hall pickups. It moves one floor per `move()` call and uses LOOK-style scheduling: it serves eligible stops ahead, then reverses when none remain. Hall pickup direction is tracked separately from the physical direction used to approach the floor. A current-floor pickup is served when the elevator is idle; a new pickup does not interrupt an active destination. Read-only accessors expose pending requests and the active destination and pickup direction.
- **`Building`** validates the floor and elevator counts, creates the requested number of elevators, and starts them at floor 1.
- **`HallRequest`** represents an external request from a floor in the `UP` or `DOWN` direction. The elevator and controller validate requests against their building's maximum floor.
- **`ElevatorController`** simulates elevator routes to calculate movement cost, then assigns a hall request to the elevator with the lowest additional cost. It breaks equal-cost ties by elevator ID. It also advances hypothetical routes one simulation step at a time.
- **`ElevatorSnapshot`** captures an elevator's current floor, travel direction, state, active stop, and pending requests. It returns read-only copies so controller code can inspect elevator state without changing the elevator.
- **`SimulationState`** is a mutable copy of an `ElevatorSnapshot` for hypothetical route calculations. It owns separate request lists, so simulated stop removals do not change the snapshot or real elevator.
- **`Direction`** and **`ElevatorState`** define movement directions and elevator states.
- **`Main`** demonstrates one elevator starting on floor 1 and serving floors 3 and 5.
- **`Status`** is an empty placeholder.

## Project terms

- **Hall request:** A request made by someone waiting on a floor. It includes the floor and the direction they want to travel, such as “floor 3, UP.” The controller assigns these requests to elevators.
- **Car destination:** A floor selected by a passenger who is already inside an elevator. It belongs to that elevator directly.
- **Pickup direction:** The direction requested by a waiting passenger. The elevator may travel the other way first to reach that floor, then adopt the pickup direction after opening its doors.
- **Travel direction:** The direction the elevator is physically moving right now: `UP`, `DOWN`, or `IDLE` when it is not travelling.
- **Active destination:** The next floor the elevator is currently travelling toward. Other requested floors remain pending until served.
- **Elevator state:** What the elevator is doing: `IDLE`, `MOVING`, or `DOOR_OPEN`.
- **LOOK-style routing:** The elevator serves eligible stops ahead in its current direction. When none remain ahead, it reverses to serve stops in the other direction.

## Controller allocation rule

For each new hall request, the controller estimates how many floor movements each elevator needs to finish its existing requests, then estimates the movements after adding the new request:

```text
ΔC = C_after - C_before
```

`C_before` is the total movement cost for the elevator's current requests. `C_after` is the cost with the new hall request included. The controller assigns the request to the elevator with the smallest additional cost (`ΔC`). If costs are equal, it chooses the elevator with the lower ID.

## Run the demo

With JDK 17 or later installed, run this in PowerShell from the project directory:

```powershell
.\run.ps1
```

## Implemented

- Configurable building floor and elevator counts, with elevators starting on floor 1.
- Car destinations and hall pickups are stored separately, with validation and duplicate filtering.
- Floor-by-floor movement, door behavior, same-floor pickup handling, direction-aware hall pickups, and LOOK-style reversal.
- Seven focused route checks passed: approach and pickup direction, deterministic same-floor UP/DOWN handling, combined car and hall stops, skipping an opposite-direction pickup during an active route, reversal to a DOWN pickup, and not interrupting an active destination.
- Six allocation checks passed: choosing the closer idle elevator, choosing the lower additional cost, lower-ID tie-breaking, avoiding duplicate assignments, rejecting out-of-range requests, and leaving other elevators unchanged.

## Remaining

- Add persistent automated tests for route simulation and controller allocation; the checks run so far were temporary harnesses.
- Expand the console simulation to accept passenger input and show both elevators and pending requests.
- Add persistent automated tests under `src/test/java/`; current route and allocation checks were temporary harnesses.
- Implement or remove the empty `Status` placeholder.
