package com.aryansoni.elevator.building;

import com.aryansoni.elevator.model.Elevator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Building {

    private final int maxFloors;
    private final List<Elevator> elevators;

    public Building(int maxFloors, int elevatorCount) {
        if (maxFloors < 2) {
            throw new IllegalArgumentException("A building must have at least 2 floors");
        }
        if (elevatorCount < 1) {
            throw new IllegalArgumentException("elevatorCount must be at least 1");
        }

        this.maxFloors = maxFloors;
        List<Elevator> created = new ArrayList<>(elevatorCount);

        for (int i = 0; i < elevatorCount; i++) {
            created.add(new Elevator(i + 1, 1, maxFloors));
        }
        this.elevators = Collections.unmodifiableList(created);
    }

    public int getMaxFloors() {
        return maxFloors;
    }

    public int getElevatorCount() {
        return elevators.size();
    }

    public List<Elevator> getElevators() {
        return elevators;
    }

    public Elevator getElevator(int index) {
        return elevators.get(index);
    }
}


