# Elevator Logic

A Java console project that models elevators, hall requests, route simulation, and request allocation. The project uses a small set of classes with clear responsibilities and no external build dependencies.

## Architecture

The application starts in `Main`. `Building` creates elevators. `ElevatorController` considers hall requests, simulates each elevator's route, and assigns a request to the elevator with the lowest additional movement cost. Each `Elevator` owns its car destinations, hall pickups, movement, and door lifecycle.

```mermaid
flowchart TD
    Main[Main: console demo] --> Building[Building: creates elevators]
    Building --> Elevators[Elevator instances]
    Main --> Controller[ElevatorController]
    Controller -->|reads current state| Snapshot[ElevatorSnapshot: immutable copy]
    Snapshot --> SimState[SimulationState: mutable hypothetical copy]
    Controller -->|simulates steps and scores routes| SimState
    Controller -->|assigns selected request| Elevators
    Elevators -->|owns and serves| Car[Car destinations]
    Elevators -->|owns and serves| Hall[Hall pickups]
    Hall --> Request[HallRequest: floor and requested direction]
    Direction[Direction enum] --> Elevators
    Direction --> Request
    State[ElevatorState enum] --> Elevators
    State --> SimState
```

See [the architecture and scheduling notes](docs/Architecture.md) for the class relationships and step-by-step algorithms.

## Scheduling and allocation

Each elevator uses LOOK-style routing. It serves eligible stops ahead in its physical travel direction, then reverses when no eligible stops remain ahead. A hall pickup's requested direction is tracked separately from the direction used to approach its floor. After pickup, the elevator adopts the passenger's requested direction. A current-floor pickup is served when no destination is already active.

For a new hall request, the controller compares each elevator's current route cost with the cost after adding the request:

```text
ΔC = C_after - C_before
```

It assigns the request to the elevator with the smallest `ΔC`. Equal costs are resolved by choosing the lower elevator ID. Route costs count floor-to-floor movements; the active destination remains in its pending collection and is counted only once.

## Project layout

- `src/main/java/com/aryansoni/elevator/app/` — console entry point
- `src/main/java/com/aryansoni/elevator/building/` — building and elevator setup
- `src/main/java/com/aryansoni/elevator/controller/` — allocation, snapshots, and route simulation
- `src/main/java/com/aryansoni/elevator/model/` — elevator, requests, direction, and state
- `src/test/java/` — persistent automated checks
- `docs/` — architecture notes and original project references

## Run

Install JDK 17 or later. In PowerShell, run the demo or automated checks from the project directory:

```powershell
.\run.ps1
.\test.ps1
```

## Main classes

- `Elevator` owns its requests and performs real floor-by-floor movement.
- `ElevatorController` calculates route costs and assigns hall requests.
- `ElevatorSnapshot` is an immutable view of one elevator.
- `SimulationState` is a mutable copy used only for hypothetical route simulation.
- `Building` creates a configured set of elevators.
- `HallRequest` represents a waiting passenger's floor and requested direction.

The controller and allocation logic are implemented. The console demo runs a fixed two-elevator scenario and prints live status; interactive passenger input is future work.
