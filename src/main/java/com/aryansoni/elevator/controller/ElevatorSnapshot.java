package com.aryansoni.elevator.controller;

import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.Elevator;
import com.aryansoni.elevator.model.ElevatorState;
import com.aryansoni.elevator.model.HallRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable view of an elevator's current route and operating state. */
public final class ElevatorSnapshot {

    private final int currentFloor;
    private final Direction direction;
    private final ElevatorState state;
    private final Integer activeDestination;
    private final Direction activePickupDirection;
    private final List<Integer> carDestinations;
    private final List<HallRequest> hallPickups;

    public ElevatorSnapshot(Elevator elevator) {
        if (elevator == null) {
            throw new IllegalArgumentException("Elevator cannot be null");
        }

        this.currentFloor = elevator.getCurrentFloor();
        this.direction = elevator.getDirection();
        this.state = elevator.getState();
        this.activeDestination = elevator.getActiveDestination();
        this.activePickupDirection = elevator.getActivePickupDirection();
        this.carDestinations = Collections.unmodifiableList(
                new ArrayList<>(elevator.getCarDestinations()));
        this.hallPickups = Collections.unmodifiableList(
                new ArrayList<>(elevator.getHallPickups()));
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public ElevatorState getState() {
        return state;
    }

    public Integer getActiveDestination() {
        return activeDestination;
    }

    public Direction getActivePickupDirection() {
        return activePickupDirection;
    }

    public List<Integer> getCarDestinations() {
        return carDestinations;
    }

    public List<HallRequest> getHallPickups() {
        return hallPickups;
    }
}
