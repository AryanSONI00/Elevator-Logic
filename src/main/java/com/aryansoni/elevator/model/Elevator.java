package com.aryansoni.elevator.model;

import java.util.*;

public class Elevator {

    private final int elevatorId;
    private int currentFloor;
    private Direction direction;
    private ElevatorState state;
    private final int maxFloor;
    private Integer activeDestination;

    private final List<Integer> destinationFloors;

    public Elevator(int elevatorId, int currentFloor, int maxFloor) {
        if (elevatorId <= 0) {
            throw new IllegalArgumentException("Elevator Id must be positive!!");
        }
        if (maxFloor < 2) {
            throw new IllegalArgumentException("Max floor must be at least 2!!");
        }
        if (currentFloor < 1 || currentFloor > maxFloor) {
            throw new IllegalArgumentException("Invalid Floor Entered");
        }
        this.elevatorId = elevatorId;
        this.currentFloor = currentFloor;
        this.maxFloor = maxFloor;
        this.direction = Direction.IDLE;
        this.state = ElevatorState.IDLE;
        this.destinationFloors = new ArrayList<>();
    }

    public void addDestination(int floor) {
        if (floor < 1 || floor > maxFloor) {
            throw new IllegalArgumentException("Invalid floor entered");
        }
        if (floor == currentFloor) {
            return;
        }
        if (destinationFloors.contains(floor)) {
            return;
        }
        destinationFloors.add(floor);
    }

    private Integer findNextUp() {
        List<Integer> above = new ArrayList<>();
        for (int floor : destinationFloors) {
            if (floor > currentFloor) {
                above.add(floor);
            }
        }
        if (above.isEmpty()) {
            return null;
        }
        return Collections.min(above);
    }

    private Integer findNextDown() {
        List<Integer> below = new ArrayList<>();

        for (int floor : destinationFloors) {
            if (floor < currentFloor) {
                below.add(floor);
            }
        }

        if (below.isEmpty()) {
            return null;
        }

        return Collections.max(below);
    }

    private Integer findNearestDestination() {

        if (destinationFloors.isEmpty()) {
            return null;
        }

        Integer nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (int floor : destinationFloors) {

            int distance = Math.abs(floor - currentFloor);

            if (distance < minDistance) {
                minDistance = distance;
                nearest = floor;
            } else if (distance == minDistance && floor < nearest) {
                nearest = floor;
            }
        }

        return nearest;
    }

    private void selectNextDestination() {
        if (activeDestination != null) {
            return;
        }
        if (destinationFloors.isEmpty()) {
            direction = Direction.IDLE;
            return;
        }
        if (direction == Direction.IDLE) {
            Integer nearest = findNearestDestination();
            if (nearest != null) {
                activeDestination = nearest;
                direction = nearest > currentFloor ? Direction.UP : Direction.DOWN;
            }
            return;
        }
        if (direction == Direction.UP) {
            Integer nextUp = findNextUp();
            if (nextUp != null) {
                activeDestination = nextUp;
            } else {
                direction = Direction.DOWN;
                activeDestination = findNextDown();
            }
            return;
        }
        if (direction == Direction.DOWN) {
            Integer nextDown = findNextDown();
            if (nextDown != null) {
                activeDestination = nextDown;
            } else {
                direction = Direction.UP;
                activeDestination = findNextUp();
            }
            return;
        }
    }

    public void move() {
        if (state == ElevatorState.DOOR_OPEN) {
            return;
        }
        if (activeDestination == null) {
            selectNextDestination();
        }
        if (activeDestination == null) {
            state = ElevatorState.IDLE;
            direction = Direction.IDLE;
            return;
        }
        state = ElevatorState.MOVING;
        if (direction == Direction.UP) {
            currentFloor++;
        } else if (direction == Direction.DOWN) {
            currentFloor--;
        }
        if (currentFloor == activeDestination) {

            destinationFloors.remove(activeDestination);

            activeDestination = null;

            state = ElevatorState.IDLE;
            openDoor();
        }
    }

    public void openDoor() {
        if (state == ElevatorState.MOVING) {
            return;
        }
        state = ElevatorState.DOOR_OPEN;
    }

    public void closeDoor() {

        if (state != ElevatorState.DOOR_OPEN) {
            return;
        }

        state = ElevatorState.IDLE;

        if (destinationFloors.isEmpty()) {
            direction = Direction.IDLE;
            return;
        }

        selectNextDestination();
    }

    public boolean isIdle() {
        return state == ElevatorState.IDLE
                && activeDestination == null
                && destinationFloors.isEmpty();
    }

    public int getElevatorId() {
        return elevatorId;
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

    public int getMaxFloor() {
        return maxFloor;
    }

    public List<Integer> getDestinationFloors() {
        return Collections.unmodifiableList(destinationFloors);
    }
}

