# Elevator Logic

A Java console project for simulating elevator movement in a configurable building. The current code models individual elevator requests and basic building setup. Central dispatch and passenger interaction are still to be implemented.

## Current classes

- **`Elevator`** stores an elevator's ID, floor, direction, state, and pending destinations. It moves one floor per `move()` call, opens its doors at a destination, and resumes after `closeDoor()`. Its simple SCAN-style scheduling continues in the current direction while stops remain, then reverses when needed. Invalid destinations are rejected; duplicate and current-floor requests are ignored.
- **`Building`** validates the floor and elevator counts, creates the requested number of elevators, and starts them at floor 1.
- **`HallRequest`** represents an external request from a floor in the `UP` or `DOWN` direction. It rejects invalid directions and floor numbers below 1. Maximum-floor validation still needs to happen when requests are connected to a building.
- **`Direction`** defines `UP`, `DOWN`, and `IDLE`.
- **`ElevatorState`** defines `IDLE`, `MOVING`, and `DOOR_OPEN`.
- **`Main`** demonstrates one elevator starting on floor 1 and serving floors 3 and 5. It prints the floor, direction, and state after each movement and closes the doors at each stop.
- **`Status`** is currently an empty placeholder.

## Run the demo

Install a Java Development Kit, then run these commands from the project directory:

```sh
javac *.java
java Main
```

## Implemented so far

- Configurable building floor and elevator counts, with elevators starting on floor 1.
- Elevator destination validation, duplicate filtering, floor-by-floor movement, direction changes, and door open/close behavior.
- A `HallRequest` model for external UP and DOWN requests.
- Manual checks for idle behavior, ignored and duplicate requests, invalid floors, movement direction, stop order, and reversing direction.

## Remaining work

- Add an `ElevatorController` that assigns each hall request to one suitable elevator using its position, direction, and pending work.
- Connect hall requests to elevators while keeping them distinct from destination requests made inside an elevator.
- Handle requests when both elevators are busy and prevent a hall request from being assigned twice.
- Expand `Main` into a two-elevator simulation that accepts passenger input and displays elevator positions, directions, and pending requests.
- Add a persistent automated test suite. The edge-case checks completed so far were manual and are not part of the project source.
- Decide whether to implement or remove the empty `Status` class.
