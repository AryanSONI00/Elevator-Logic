package com.aryansoni.elevator.controller;

import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.Elevator;
import com.aryansoni.elevator.model.ElevatorState;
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

    /**
     * Returns the floor movements required to finish this elevator's current route.
     */
    public int calculateRouteCost(Elevator elevator) {
        if (elevator == null || !elevators.contains(elevator)) {
            throw new IllegalArgumentException("Elevator must belong to this controller");
        }
        ElevatorSnapshot snapshot = new ElevatorSnapshot(elevator);
        SimulationState simulation = new SimulationState(snapshot, elevator.getMaxFloor());
        return calculateRouteCost(simulation);
    }

    private int calculateRouteCost(SimulationState simulation) {
        int movements = 0;
        java.util.Set<String> seenStates = new java.util.HashSet<>();

        while (hasPendingWork(simulation)) {
            String signature = routeSignature(simulation);
            if (!seenStates.add(signature)) {
                throw new IllegalStateException("Route simulation entered a cycle");
            }

            if (simulation.getState() == ElevatorState.DOOR_OPEN) {
                closeSimulatedDoor(simulation);
                continue;
            }

            int previousFloor = simulation.getCurrentFloor();
            simulateMove(simulation);
            movements += Math.abs(simulation.getCurrentFloor() - previousFloor);
        }
        return movements;
    }

    /**
     * Assigns the request to the elevator with the smallest additional route cost.
     */
    public Elevator allocateHallRequest(HallRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Hall request cannot be null");
        }

        Elevator bestElevator = null;
        int smallestAdditionalCost = Integer.MAX_VALUE;
        for (Elevator elevator : elevators) {
            if (request.getFloor() > elevator.getMaxFloor()) {
                throw new IllegalArgumentException("Hall request floor exceeds building floors");
            }

            int beforeCost = calculateRouteCost(elevator);
            SimulationState afterSimulation = new SimulationState(
                    new ElevatorSnapshot(elevator), elevator.getMaxFloor());
            afterSimulation.addHallPickup(request);
            int additionalCost = calculateRouteCost(afterSimulation) - beforeCost;

            if (bestElevator == null
                    || additionalCost < smallestAdditionalCost
                    || (additionalCost == smallestAdditionalCost
                            && elevator.getElevatorId() < bestElevator.getElevatorId())) {
                bestElevator = elevator;
                smallestAdditionalCost = additionalCost;
            }
        }

        bestElevator.addHallPickup(request);
        return bestElevator;
    }

    private boolean hasPendingWork(SimulationState simulation) {
        return simulation.getActiveDestination() != null
                || !simulation.getCarDestinations().isEmpty()
                || !simulation.getHallPickups().isEmpty();
    }

    private String routeSignature(SimulationState simulation) {
        return simulation.getCurrentFloor() + "|" + simulation.getDirection() + "|"
                + simulation.getState() + "|" + simulation.getActiveDestination() + "|"
                + simulation.getActivePickupDirection() + "|"
                + simulation.getCarDestinations() + "|" + simulation.getHallPickups();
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
        simulation.setState(ElevatorState.DOOR_OPEN);
    }

    /**
     * Advances a hypothetical elevator by one movement step, matching
     * Elevator.move().
     */
    public void simulateMove(SimulationState simulation) {
        if (simulation == null) {
            throw new IllegalArgumentException("Simulation state cannot be null");
        }
        if (simulation.getState() == ElevatorState.DOOR_OPEN) {
            return;
        }

        serveCurrentFloorPickup(simulation);
        if (simulation.getState() == ElevatorState.DOOR_OPEN) {
            return;
        }

        if (simulation.getActiveDestination() == null) {
            selectNextDestination(simulation);
        }

        serveCurrentFloorPickup(simulation);
        if (simulation.getState() == ElevatorState.DOOR_OPEN) {
            return;
        }

        Integer destination = simulation.getActiveDestination();
        if (destination == null) {
            simulation.setState(ElevatorState.IDLE);
            simulation.setDirection(Direction.IDLE);
            return;
        }

        simulation.setState(ElevatorState.MOVING);
        if (simulation.getDirection() == Direction.UP) {
            simulation.setCurrentFloor(simulation.getCurrentFloor() + 1);
        } else if (simulation.getDirection() == Direction.DOWN) {
            simulation.setCurrentFloor(simulation.getCurrentFloor() - 1);
        }

        if (simulation.getCurrentFloor() == destination) {
            processArrival(simulation);
        }
    }

    /** Closes simulated doors without advancing the elevator a floor. */
    public void closeSimulatedDoor(SimulationState simulation) {
        if (simulation == null) {
            throw new IllegalArgumentException("Simulation state cannot be null");
        }
        if (simulation.getState() != ElevatorState.DOOR_OPEN) {
            return;
        }

        simulation.setState(ElevatorState.IDLE);
        if (getPendingStopFloors(simulation, null).isEmpty()) {
            simulation.setDirection(Direction.IDLE);
            return;
        }
        selectNextDestination(simulation);
    }

    private void serveCurrentFloorPickup(SimulationState simulation) {
        if (simulation.getActiveDestination() != null
                || simulation.getState() != ElevatorState.IDLE) {
            return;
        }

        HallRequest selected = null;
        Direction direction = simulation.getDirection();
        if (direction == Direction.IDLE) {
            for (Direction candidate : List.of(Direction.UP, Direction.DOWN)) {
                for (HallRequest request : simulation.getHallPickups()) {
                    if (request.getFloor() == simulation.getCurrentFloor()
                            && request.getDirection() == candidate) {
                        selected = request;
                        break;
                    }
                }
                if (selected != null)
                    break;
            }
        } else {
            for (HallRequest request : simulation.getHallPickups()) {
                if (request.getFloor() == simulation.getCurrentFloor()
                        && request.getDirection() == direction) {
                    selected = request;
                    break;
                }
            }
        }

        if (selected != null) {
            simulation.removeHallPickup(selected.getFloor(), selected.getDirection());
            simulation.setDirection(selected.getDirection());
            simulation.setState(ElevatorState.DOOR_OPEN);
        }
    }
}
