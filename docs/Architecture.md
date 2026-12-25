# Architecture and Scheduling

```mermaid
flowchart TD
    Main[Main] --> Building[Building]
    Building --> E1[Elevator objects]
    Main --> C[ElevatorController]
    C -->|snapshot| Snap[ElevatorSnapshot]
    Snap --> Sim[SimulationState]
    C -->|simulate and score| Sim
    C -->|assign selected hall request| E1
    E1 --> Car[Car destinations]
    E1 --> Hall[Hall pickups]
    Hall --> HR[HallRequest]
    Dir[Direction] --> E1
    Dir --> HR
    State[ElevatorState] --> E1
    State --> Sim
```

## Responsibilities

`Main` is the console entry point. `Building` validates the configured floor and elevator counts, then creates the elevator objects. Each `Elevator` owns its car destinations and assigned hall pickups and controls its own movement and doors.

`ElevatorController` is responsible for assigning new hall requests. It does not move real elevators while evaluating options. It reads an `ElevatorSnapshot`, copies it into a mutable `SimulationState`, and advances that copy to estimate route cost. After choosing an elevator, it adds the request to that real elevator.

`HallRequest` stores a floor and requested direction. `Direction` is shared by requests and elevators; `ElevatorState` represents whether an elevator is idle, moving, or has its doors open.

## Route simulation

1. Copy the elevator's floor, physical direction, state, active stop, and pending requests into `SimulationState`.
2. Advance one simulation step at a time using the same stop selection and LOOK-style direction changes as the real elevator.
3. Count one movement whenever the simulated elevator changes floors. Door opening and closing do not add movement cost.
4. Stop when no car destinations, hall pickups, or active destination remain.

The active destination is already represented by a pending car destination or hall pickup. The simulation keeps it as active state but does not add it to the pending requests a second time.

## LOOK scheduling

While moving UP, an elevator serves car destinations and UP hall pickups above its current floor. If none remain ahead, it reverses and looks for DOWN stops below. While moving DOWN, it serves car destinations and DOWN hall pickups below; when none remain, it reverses and looks above. A hall pickup's direction is distinct from the physical direction used to approach it. When the selected pickup is served, the elevator adopts the pickup direction for its next sweep.

At an idle elevator's current floor, a waiting pickup is served immediately. If both directions are waiting there, UP is selected first; the other request remains queued for a later sweep. A new pickup does not interrupt an active destination.

## Allocation algorithm

For each elevator, the controller calculates:

```text
before = movements to finish current work
after  = movements to finish current work plus the new hall request
ΔC     = after - before
```

The controller assigns the request to the elevator with the smallest `ΔC`. When costs tie, it selects the lower elevator ID. The real elevator is changed only after the winning candidate has been selected.

## Current boundaries

The core model and controller allocation are implemented. The console entry point remains a small demonstration rather than a full passenger-facing simulation. The persistent tests cover allocation and important route cases; they can be expanded with more simulation parity and floor-boundary cases.
