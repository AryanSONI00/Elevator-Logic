package com.aryansoni.elevator.controller;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.aryansoni.elevator.model.Elevator;
public class ElevatorController {
    private final List<Elevator> elevators;

    public ElevatorController(List<Elevator> elevators) {
        if (elevators == null || elevators.isEmpty()) {
            throw new IllegalArgumentException("Elevator list must not be null or empty");
        }
        List<Elevator> validElevators = new ArrayList<>(elevators.size());
        for (int i = 0; i < elevators.size(); i++) {
            Elevator elevator = elevators.get(i);
            if (elevator == null) {
                throw new IllegalArgumentException("Elevator at index " + i + " must not be null");
            }
            validElevators.add(elevator);
        }
        this.elevators = Collections.unmodifiableList(validElevators);
    }
}
