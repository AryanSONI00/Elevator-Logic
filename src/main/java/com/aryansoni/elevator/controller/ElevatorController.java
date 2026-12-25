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

    private void selectNextDestination(SimulationState simulation) {

        if (simulation.getActiveDestination() != null) {
            return;
        }

        if (getPendingStopFloors(simulation, null).isEmpty()) {
            simulation.setDirection(Direction.IDLE);
            return;
        }

        if (simulation.getDirection() == Direction.IDLE) {

            Integer nearest = findNearestDestination(simulation);

            if (nearest != null) {

                Direction approachDirection = nearest > simulation.getCurrentFloor()
                        ? Direction.UP
                        : Direction.DOWN;

                simulation.setDirection(approachDirection);
                setActiveDestination(simulation, nearest, null);
            }

            return;
        }

        if (simulation.getDirection() == Direction.UP) {

            Integer nextUp = findNextUp(simulation);

            if (nextUp != null) {
                setActiveDestination(simulation, nextUp, Direction.UP);

            } else {
                simulation.setDirection(Direction.DOWN);

                Integer nextDown = findNextDown(simulation);

                if (nextDown != null) {
                    setActiveDestination(simulation, nextDown, Direction.DOWN);
                }
            }

            return;
        }

        if (simulation.getDirection() == Direction.DOWN) {

            Integer nextDown = findNextDown(simulation);

            if (nextDown != null) {
                setActiveDestination(simulation, nextDown, Direction.DOWN);

            } else {
                simulation.setDirection(Direction.UP);

                Integer nextUp = findNextUp(simulation);

                if (nextUp != null) {
                    setActiveDestination(simulation, nextUp, Direction.UP);
                }
            }
        }
    }

    private void setActiveDestination(
            SimulationState simulation,
            int floor,
            Direction travelDirection) {

        simulation.setActiveDestination(floor);
        simulation.setActivePickupDirection(null);

        if (travelDirection != null) {

            for (HallRequest request : simulation.getHallPickups()) {

                if (request.getFloor() == floor
                        && request.getDirection() == travelDirection) {

                    simulation.setActivePickupDirection(request.getDirection());
                    return;
                }
            }

            return;
        }

        for (Direction candidate : List.of(Direction.UP, Direction.DOWN)) {

            for (HallRequest request : simulation.getHallPickups()) {

                if (request.getFloor() == floor
                        && request.getDirection() == candidate) {

                    simulation.setActivePickupDirection(candidate);
                    return;
                }
            }
        }
    }

    private void processArrival(SimulationState simulation) {
        int arrivedFloor = simulation.getCurrentFloor();
        simulation.removeCarDestination(arrivedFloor);

        Direction pickupDirection = simulation.getActivePickupDirection();
        if (pickupDirection != null) {
            simulation.removeHallPickup(arrivedFloor, pickupDirection);
            simulation.setDirection(pickupDirection);
        }

        simulation.setActiveDestination(null);
        simulation.setActivePickupDirection(null);
    }
}
