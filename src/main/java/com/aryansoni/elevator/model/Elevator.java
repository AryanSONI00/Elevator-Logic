package com.aryansoni.elevator.model;

import java.util.*;

public class Elevator {

    private final int elevatorId;
    private int currentFloor;
    private Direction direction;
    private ElevatorState state;
    private final int maxFloor;
    private Integer activeDestination;
    private Direction activePickupDirection;

    private final List<Integer> carDestinations;
    private final List<HallRequest> hallPickups;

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
        this.carDestinations = new ArrayList<>();
        this.hallPickups = new ArrayList<>();
    }

    public void addDestination(int floor) {
        if (floor < 1 || floor > maxFloor) {
            throw new IllegalArgumentException("Invalid floor entered");
        }
        if (floor == currentFloor) {
            return;
        }
        if (carDestinations.contains(floor)) {
            return;
        }
        carDestinations.add(floor);
    }

    public void addHallPickup(HallRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (request.getFloor() > maxFloor) {
            throw new IllegalArgumentException("Invalid floor");
        }
        for (HallRequest existing : hallPickups) {
            if (existing.getFloor() == request.getFloor()
                    && existing.getDirection() == request.getDirection()) {
                return;
            }
        }
        hallPickups.add(request);
    }

    private List<Integer> getPendingStopFloors(Direction travelDirection) {

        Set<Integer> floors = new HashSet<>(carDestinations);

        for (HallRequest request : hallPickups) {
            if (travelDirection == null || request.getDirection() == travelDirection) {
                floors.add(request.getFloor());
            }
        }

        return new ArrayList<>(floors);
    }

    private Integer findNextUp() {

        List<Integer> above = new ArrayList<>();

        for (int floor : getPendingStopFloors(Direction.UP)) {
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

        for (int floor : getPendingStopFloors(Direction.DOWN)) {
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

        Set<Integer> floors = new HashSet<>(carDestinations);

        for (HallRequest request : hallPickups) {
            floors.add(request.getFloor());
        }

        if (floors.isEmpty()) {
            return null;
        }

        Integer nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (int floor : floors) {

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

    private void setActiveDestination(int floor, Direction travelDirection) {
        activeDestination = floor;
        activePickupDirection = null;
        if (travelDirection != null) {
            for (HallRequest request : hallPickups) {
                if (request.getFloor() == floor && request.getDirection() == travelDirection) {
                    activePickupDirection = request.getDirection();
                    return;
                }
            }
            return;
        }
        // Deterministic choice when both request directions share the nearest floor.
        for (Direction candidate : List.of(Direction.UP, Direction.DOWN)) {
            for (HallRequest request : hallPickups) {
                if (request.getFloor() == floor && request.getDirection() == candidate) {
                    activePickupDirection = candidate;
                    return;
                }
            }
        }
    }

    private void selectNextDestination() {
        if (activeDestination != null) {
            return;
        }
        if (getPendingStopFloors(null).isEmpty()) {
            direction = Direction.IDLE;
            return;
        }
        if (direction == Direction.IDLE) {
            Integer nearest = findNearestDestination();
            if (nearest != null) {
                direction = nearest > currentFloor ? Direction.UP : Direction.DOWN;
                setActiveDestination(nearest, null);
            }
            return;
        }
        if (direction == Direction.UP) {
            Integer nextUp = findNextUp();
            if (nextUp != null) {
                setActiveDestination(nextUp, Direction.UP);
            } else {
                direction = Direction.DOWN;
                Integer nextDown = findNextDown();
                if (nextDown != null) setActiveDestination(nextDown, Direction.DOWN);
            }
            return;
        }
        if (direction == Direction.DOWN) {
            Integer nextDown = findNextDown();
            if (nextDown != null) {
                setActiveDestination(nextDown, Direction.DOWN);
            } else {
                direction = Direction.UP;
                Integer nextUp = findNextUp();
                if (nextUp != null) setActiveDestination(nextUp, Direction.UP);
            }
            return;
        }
    }

    public void move() {
        if (state == ElevatorState.DOOR_OPEN) {
            return;
        }
        serveCurrentFloorPickup();
        if (state == ElevatorState.DOOR_OPEN) {
            return;
        }
        if (activeDestination == null) {
            selectNextDestination();
        }
        serveCurrentFloorPickup();
        if (state == ElevatorState.DOOR_OPEN) {
            return;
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

            carDestinations.remove(activeDestination);
            Direction servedDirection = activePickupDirection;
            if (servedDirection != null) {
                hallPickups.removeIf(request -> request.getFloor() == activeDestination
                        && request.getDirection() == servedDirection);
            }
            if (servedDirection != null) direction = servedDirection;
            activeDestination = null;
            activePickupDirection = null;
            state = ElevatorState.IDLE;
            openDoor();
        }
    }

    private void serveCurrentFloorPickup() {
        if (activeDestination != null || state != ElevatorState.IDLE) {
            return;
        }
        HallRequest pickup = null;
        if (direction != Direction.IDLE) {
            for (HallRequest request : hallPickups) {
                if (request.getFloor() == currentFloor && request.getDirection() == direction) {
                    pickup = request;
                    break;
                }
            }
        } else {
            for (Direction candidate : List.of(Direction.UP, Direction.DOWN)) {
                for (HallRequest request : hallPickups) {
                    if (request.getFloor() == currentFloor && request.getDirection() == candidate) {
                        pickup = request;
                        break;
                    }
                }
                if (pickup != null) break;
            }
        }
        if (pickup != null) {
            direction = pickup.getDirection();
            hallPickups.remove(pickup);
            activePickupDirection = null;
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

        if (getPendingStopFloors(null).isEmpty()) {
            direction = Direction.IDLE;
            return;
        }

        selectNextDestination();
    }

    public boolean isIdle() {
        return state == ElevatorState.IDLE
                && activeDestination == null
                && carDestinations.isEmpty()
                && hallPickups.isEmpty();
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

    public Integer getActiveDestination() {
        return activeDestination;
    }

    public Direction getActivePickupDirection() {
        return activePickupDirection;
    }

    public List<Integer> getDestinationFloors() {
        return getCarDestinations();
    }

    public List<Integer> getCarDestinations() {
        return Collections.unmodifiableList(carDestinations);
    }

    public List<HallRequest> getHallPickups() {
        return Collections.unmodifiableList(hallPickups);
    }
}
