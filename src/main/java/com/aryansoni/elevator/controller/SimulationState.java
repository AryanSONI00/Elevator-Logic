package com.aryansoni.elevator.controller;

import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.HallRequest;

import java.util.ArrayList;
import java.util.List;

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
        this.direction = direction;
    }

    public List<Integer> getCarDestinations() {
        return carDestinations;
    }

    public List<HallRequest> getHallPickups() {
        return hallPickups;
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
