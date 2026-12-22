package com.aryansoni.elevator.model;

public class HallRequest {

    private final int floor;
    private final Direction direction;

    public HallRequest(int floor, Direction direction) {
        if (floor < 1) {
            throw new IllegalArgumentException("floor must be atleast 1");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Direction can not be null");
        }
        if (direction == Direction.IDLE) {
            throw new IllegalArgumentException("Hall Request direction can not be Idle");
        }

        this.floor = floor;
        this.direction = direction;
    }

    public int getFloor() {
        return floor;
    }

    public Direction getDirection() {
        return direction;
    }
}

