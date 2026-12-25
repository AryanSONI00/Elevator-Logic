# Project Status

## Goal

Simulate several independent elevators in a building with floors numbered from 1 through N. Passengers can request an elevator from a floor and select destinations after boarding.

## Implemented

- Configurable building floor and elevator counts.
- Separate car destinations and hall pickups.
- Floor-by-floor movement, door states, pickup direction handling, and LOOK-style routing.
- Immutable elevator snapshots and isolated mutable simulation states.
- Controller route-cost comparison using `ΔC = C_after - C_before`, with lower elevator ID as the tie-breaker.
- A PowerShell test runner with persistent route and allocation checks.

## Still to build

- Interactive passenger input. `Main` currently runs a fixed two-elevator scenario and prints live status.
- More persistent tests for route-simulation parity, floor boundaries, and unusual request combinations.

The original project objective and basic logic documents remain in this folder as source references. This status note describes the current codebase.
