# Elevator Logic

A Java console project for simulating elevator movement in a configurable building. It currently models individual elevators, building setup, and external hall requests. Dispatch and passenger interaction are planned next.

## Project structure

- `src/main/java/com/aryansoni/elevator/app/` — console entry point
- `src/main/java/com/aryansoni/elevator/building/` — building configuration
- `src/main/java/com/aryansoni/elevator/controller/` — dispatch logic; controller is currently an empty placeholder
- `src/main/java/com/aryansoni/elevator/model/` — elevator, request, direction, and state classes
- `docs/` — project objective and elevator logic reference documents
- `run.ps1` — compiles the Java sources and launches the demo

## Classes

- **`Elevator`** stores car destinations separately from hall pickups. It moves one floor per `move()` call and uses LOOK-style scheduling: it serves eligible stops ahead, then reverses when none remain. Hall pickup direction is tracked separately from the physical direction used to approach the floor. A current-floor pickup is served when the elevator is idle; a new pickup does not interrupt an active destination. Read-only accessors expose pending requests and the active destination and pickup direction.
- **`Building`** validates the floor and elevator counts, creates the requested number of elevators, and starts them at floor 1.
- **`HallRequest`** represents an external request from a floor in the `UP` or `DOWN` direction. Maximum-floor validation will be handled when requests are connected to a building.
- **`ElevatorController`** is an empty placeholder for future hall-request assignment logic.
- **`Direction`** and **`ElevatorState`** define movement directions and elevator states.
- **`Main`** demonstrates one elevator starting on floor 1 and serving floors 3 and 5.
- **`Status`** is an empty placeholder.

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

## Remaining

- Implement controller dispatch using elevator position, direction, and pending work.
- Connect hall requests to elevators, handle busy elevators, and prevent duplicate assignment.
- Expand the console simulation to accept passenger input and show both elevators and pending requests.
- Move the focused route checks into a persistent automated test suite under `src/test/java/`.
- Implement or remove the empty `Status` placeholder.
