package com.aryansoni.elevator.controller;

import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.HallRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Mutable copy of elevator state used for hypothetical route calculations. */
public final class SimulationState {

    private int currentFloor;
    private Direction direction;
    private final List<Integer> carDestinations;
    private final List<HallRequest> hallPickups;
    private Integer activeDestination;
    private Direction activePickupDirection;

    public SimulationState(ElevatorSnapshot snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("Elevator snapshot cannot be null");
        }

        this.currentFloor = snapshot.getCurrentFloor();
        this.direction = snapshot.getDirection();
        this.carDestinations = new ArrayList<>(snapshot.getCarDestinations());
        this.hallPickups = new ArrayList<>(snapshot.getHallPickups());
        this.activeDestination = snapshot.getActiveDestination();
        this.activePickupDirection = snapshot.getActivePickupDirection();
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public void setCurrentFloor(int currentFloor) {
        this.currentFloor = currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = Objects.requireNonNull(direction, "direction cannot be null");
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
        carDestinations.add(floor);
    }

    public void addHallPickup(HallRequest request) {
        hallPickups.add(Objects.requireNonNull(request, "request cannot be null"));
    }

    public Integer getActiveDestination() {
        return activeDestination;
    }

    public void setActiveDestination(Integer activeDestination) {
        this.activeDestination = activeDestination;
    }

    public Direction getActivePickupDirection() {
        return activePickupDirection;
    }

    public void setActivePickupDirection(Direction activePickupDirection) {
        this.activePickupDirection = activePickupDirection;
    }
}
