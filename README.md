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

- **`Elevator`** stores an elevator's ID, floor, direction, state, and pending destinations. It moves one floor per `move()` call, opens its doors at a destination, and resumes after `closeDoor()`. Its simple SCAN-style scheduling continues in the current direction while stops remain, then reverses when needed. Invalid destinations are rejected; duplicate and current-floor requests are ignored.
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
- Elevator destination validation, duplicate filtering, floor-by-floor movement, direction changes, and door behavior.
- A model for external UP and DOWN hall requests.
- Manual checks for idle behavior, invalid and duplicate requests, direction, stop order, and reversal.

## Remaining

- Implement controller dispatch using elevator position, direction, and pending work.
- Connect hall requests to elevators, handle busy elevators, and prevent duplicate assignment.
- Expand the console simulation to accept passenger input and show both elevators and pending requests.
- Add a persistent automated test suite under `src/test/java/`.
- Implement or remove the empty `Status` placeholder.
