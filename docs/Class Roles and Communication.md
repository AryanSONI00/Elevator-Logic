# Class Roles and Communication

This guide explains what each class does and how information moves through the project.

## Class roles

| Class | Package | Role |
| --- | --- | --- |
| `Main` | `app` | Starts the console demonstration, creates the building and controller, and drives the example scenario. |
| `Building` | `building` | Validates building configuration and creates the configured elevators. Provides access to the building's elevator collection. |
| `Elevator` | `model` | Represents one working elevator. Stores its floor, travel direction, state, car destinations, and hall pickups; selects stops, moves, and manages doors. |
| `HallRequest` | `model` | Represents a passenger waiting at a floor and the direction they want to travel. |
| `ElevatorController` | `controller` | Allocates a hall request by simulating each elevator's route, comparing added movement cost, and assigning the request to the best candidate. |
| `ElevatorSnapshot` | `controller` | Captures an elevator's current state and copies its request lists so the controller can inspect it without changing the real elevator. |
| `SimulationState` | `controller` | Mutable, bounded copy of an elevator snapshot. The controller changes this copy while simulating a possible route. |
| `Direction` | `model` | Defines `UP`, `DOWN`, and `IDLE`; used for elevator travel and hall request direction. |
| `ElevatorState` | `model` | Defines the elevator lifecycle states, including idle, moving, and doors open. |
| `ElevatorProjectTests` | test source | Runs automated checks for elevator movement and request allocation. |

## How the classes communicate

```mermaid
sequenceDiagram
    participant Main
    participant Building
    participant Controller as ElevatorController
    participant Elevator
    participant Snapshot as ElevatorSnapshot
    participant Simulation as SimulationState

    Main->>Building: create building configuration
    Building-->>Main: configured elevators
    Main->>Controller: provide elevator collection
    Main->>Controller: allocate HallRequest
    loop For each candidate elevator
        Controller->>Snapshot: capture elevator state
        Snapshot-->>Controller: copied state and request lists
        Controller->>Simulation: create mutable simulation copy
        Controller->>Simulation: add candidate request and simulate route
        Simulation-->>Controller: simulated movement cost
    end
    Controller->>Elevator: assign request to lowest-cost elevator
    Main->>Elevator: call move during demonstration
    Elevator-->>Main: updated floor, direction, and state
```

## Request allocation flow

1. `Main` creates a `HallRequest` and asks `ElevatorController` to allocate it.
2. The controller creates an `ElevatorSnapshot` for each candidate. The snapshot copies the elevator's current values and pending requests.
3. The controller creates a `SimulationState` from each snapshot. It calculates the route cost before and after adding the new request.
4. The controller selects the elevator with the smallest additional cost, `ΔC = C_after - C_before`. If costs tie, the lower elevator ID wins.
5. The controller adds the request to the selected real `Elevator`. Other elevators are not modified.
6. The caller drives the real elevator with `move()`. `Elevator` selects and serves stops, changes direction when needed, and opens or closes its doors.

The snapshot and simulation are separate from the actual elevator. This lets the controller test possible routes without moving elevators or changing their real request lists.

## Movement flow

`Elevator` owns the live route. Car destinations and hall pickups are stored separately because they represent different request types. The elevator selects a stop according to its current direction and LOOK-style rules, moves one floor per `move()` call, and handles arrival and door state changes. The requested direction of a hall pickup is kept distinct from the physical direction used to approach its floor.

`Direction` and `ElevatorState` are shared value types used to describe elevator and simulation state. `HallRequest` is shared between the controller, simulation, and elevator as the data object for a pickup request.
