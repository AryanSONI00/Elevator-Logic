package com.aryansoni.elevator.controller;

import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.Elevator;
import com.aryansoni.elevator.model.HallRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    private List<Integer> getPendingStopFloors(
            SimulationState simulation, Direction travelDirection) {
        List<Integer> floors = new ArrayList<>(simulation.getCarDestinations());
        for (HallRequest request : simulation.getHallPickups()) {
            if ((travelDirection == null || request.getDirection() == travelDirection)
                    && !floors.contains(request.getFloor())) {
                floors.add(request.getFloor());
            }
        }
        return floors;
    }

    private Integer findNextUp(SimulationState simulation) {
        Integer nextFloor = null;
        for (int floor : getPendingStopFloors(simulation, Direction.UP)) {
            if (floor > simulation.getCurrentFloor()
                    && (nextFloor == null || floor < nextFloor)) {
                nextFloor = floor;
            }
        }
        return nextFloor;
    }

    private Integer findNextDown(SimulationState simulation) {
        Integer nextFloor = null;
        for (int floor : getPendingStopFloors(simulation, Direction.DOWN)) {
            if (floor < simulation.getCurrentFloor()
                    && (nextFloor == null || floor > nextFloor)) {
                nextFloor = floor;
            }
        }
        return nextFloor;
    }

    private Integer findNearestDestination(SimulationState simulation) {
        Integer nearest = null;
        int minDistance = Integer.MAX_VALUE;
        for (int floor : getPendingStopFloors(simulation, null)) {
            int distance = Math.abs(floor - simulation.getCurrentFloor());
            if (distance < minDistance
                    || (distance == minDistance && (nearest == null || floor < nearest))) {
                minDistance = distance;
                nearest = floor;
            }
        }
        return nearest;
    }
}
