# Elevator Logic

A Java console project that models elevator movement, passenger requests, route simulation, and hall request allocation. It uses the JDK directly and includes PowerShell scripts for running the demo and automated checks.

## Features

- Models multiple elevators in a building.
- Keeps **car destinations** (floors selected inside an elevator) separate from **hall requests** (passengers waiting at a floor and asking to travel UP or DOWN).
- Moves elevators one floor at a time, manages door states, and schedules stops using LOOK-style routing.
- Allocates hall requests by simulating each elevator's route and choosing the smallest additional movement cost.
- Breaks equal allocation costs by choosing the elevator with the lower ID.
- Includes automated checks for elevator behavior and controller allocation.

## Architecture

```mermaid
flowchart TD
    Main[Main: console demo] --> Building[Building: creates elevators]
    Main --> Controller[ElevatorController: allocation]
    Building --> Elevator[Elevator: requests and movement]
    Controller --> Snapshot[ElevatorSnapshot: immutable view]
    Snapshot --> Simulation[SimulationState: hypothetical route]
    Controller -->|assigns hall request| Elevator
    Elevator --> Car[Car destinations]
    Elevator --> Hall[Hall pickups]
    Hall --> Request[HallRequest: floor and direction]
```

`Elevator` owns actual movement and request servicing. `ElevatorController` compares route costs using copies of elevator state, so route calculations do not change real elevators. See [docs/Architecture.md](docs/Architecture.md) for more detail.

## Scheduling and allocation

An elevator serves eligible stops in its current direction and reverses when no eligible stops remain ahead. The direction requested by a waiting passenger is tracked separately from the direction the elevator travels to reach the pickup. When the pickup is served, the elevator adopts the passenger's requested direction. An idle elevator can serve a request at its current floor immediately; a request at that floor does not interrupt an active route.

For each elevator, the controller calculates the extra floor movement caused by adding a hall request:

```text
ΔC = C_after - C_before
```

The request goes to the elevator with the smallest `ΔC`. If costs are equal, the lower elevator ID wins. The simulator counts an active destination only once, since it is already included among pending requests.

## Project layout

```text
src/main/java/com/aryansoni/elevator/
├── app/          Main console entry point
├── building/     Building setup
├── controller/   Allocation, snapshots, and route simulation
└── model/        Elevator, requests, direction, and state
src/test/java/    Automated project checks
docs/             Architecture notes and project references
run.ps1           Compile and run the console demo
test.ps1          Compile and run automated checks
```

## Requirements and commands

Install JDK 17 or later and run these commands from the project folder in a PowerShell terminal, including the VS Code terminal:

```powershell
./run.ps1
./test.ps1
```

`run.ps1` compiles the application into the generated `out` folder and starts the demo. `test.ps1` compiles the application and test sources into `out-test`, then runs `ElevatorProjectTests`.

## Current scope

The core elevator movement, route simulation, and allocation logic are implemented. The console demo runs a fixed scenario; interactive passenger input and a graphical or web interface are not included.
