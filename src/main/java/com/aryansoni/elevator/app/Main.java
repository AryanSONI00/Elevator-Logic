package com.aryansoni.elevator.app;

import com.aryansoni.elevator.model.*;

public class Main {

    public static void main(String[] args) {
        Elevator elevator = new Elevator(1, 1, 5);
        elevator.addDestination(3);
        elevator.addDestination(5);

        while (true) {
            elevator.move();
            System.out.printf(
                    "Floor: %d, Direction: %s, State: %s%n",
                    elevator.getCurrentFloor(),
                    elevator.getDirection(),
                    elevator.getState());

            if (elevator.getState() == ElevatorState.DOOR_OPEN) {
                elevator.closeDoor();
            }

            if (elevator.isIdle() && elevator.getDestinationFloors().isEmpty()) {
                break;
            }
        }
    }
}

