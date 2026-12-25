package com.aryansoni.elevator.controller;

import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.ElevatorState;
import com.aryansoni.elevator.model.HallRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Mutable copy of elevator state used for hypothetical route calculations. */
public final class SimulationState {

    private int currentFloor;
    private final int maxFloor;
    private Direction direction;
    private ElevatorState state;
    private final List<Integer> carDestinations;
    private final List<HallRequest> hallPickups;
    private Integer activeDestination;
    private Direction activePickupDirection;

    public SimulationState(ElevatorSnapshot snapshot, int maxFloor) {
        if (snapshot == null) {
            throw new IllegalArgumentException("Elevator snapshot cannot be null");
        }
        if (maxFloor < 2) {
            throw new IllegalArgumentException("Maximum floor must be at least 2");
        }
        if (snapshot.getCurrentFloor() < 1 || snapshot.getCurrentFloor() > maxFloor) {
            throw new IllegalArgumentException("Snapshot floor is outside the building");
        }

        this.currentFloor = snapshot.getCurrentFloor();
        this.maxFloor = maxFloor;
        this.direction = snapshot.getDirection();
        this.state = snapshot.getState();
        this.carDestinations = new ArrayList<>(snapshot.getCarDestinations());
        this.hallPickups = new ArrayList<>(snapshot.getHallPickups());
        this.activeDestination = snapshot.getActiveDestination();
        this.activePickupDirection = snapshot.getActivePickupDirection();
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public void setCurrentFloor(int currentFloor) {
        validateFloor(currentFloor, "Current floor");
        this.currentFloor = currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = Objects.requireNonNull(direction, "direction cannot be null");
    }

    public ElevatorState getState() {
        return state;
    }

    public void setState(ElevatorState state) {
        this.state = Objects.requireNonNull(state, "state cannot be null");
    }

    public List<Integer> getCarDestinations() {
        return Collections.unmodifiableList(carDestinations);
    }

    public List<HallRequest> getHallPickups() {
        return Collections.unmodifiableList(hallPickups);
    }

    public boolean removeCarDestination(int floor) {
        return carDestinations.remove(Integer.valueOf(floor));
    }

    public boolean removeHallPickup(int floor, Direction pickupDirection) {
        return hallPickups.removeIf(request -> request.getFloor() == floor
                && request.getDirection() == pickupDirection);
    }

    public void addCarDestination(int floor) {
        validateFloor(floor, "Destination floor");
        if (floor != currentFloor && !carDestinations.contains(floor)) {
            carDestinations.add(floor);
        }
    }

    public void addHallPickup(HallRequest request) {
        Objects.requireNonNull(request, "request cannot be null");
        validateFloor(request.getFloor(), "Hall pickup floor");
        boolean alreadyPresent = hallPickups.stream().anyMatch(existing ->
                existing.getFloor() == request.getFloor()
                        && existing.getDirection() == request.getDirection());
        if (!alreadyPresent) {
            hallPickups.add(request);
        }
    }

    public Integer getActiveDestination() {
        return activeDestination;
    }

    public void setActiveDestination(Integer activeDestination) {
        if (activeDestination != null) {
            validateFloor(activeDestination, "Active destination");
        }
        this.activeDestination = activeDestination;
    }

    public Direction getActivePickupDirection() {
        return activePickupDirection;
    }

    public void setActivePickupDirection(Direction activePickupDirection) {
        if (activePickupDirection == Direction.IDLE) {
            throw new IllegalArgumentException("Active pickup direction must be UP, DOWN, or null");
        }
        this.activePickupDirection = activePickupDirection;
    }

    public int getMaxFloor() {
        return maxFloor;
    }

    private void validateFloor(int floor, String fieldName) {
        if (floor < 1 || floor > maxFloor) {
            throw new IllegalArgumentException(fieldName + " must be between 1 and " + maxFloor);
        }
    }
}
