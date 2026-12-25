package com.aryansoni.elevator.app;

import com.aryansoni.elevator.building.Building;
import com.aryansoni.elevator.controller.ElevatorController;
import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.Elevator;
import com.aryansoni.elevator.model.ElevatorState;
import com.aryansoni.elevator.model.HallRequest;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Building building = new Building(5, 2);
        ElevatorController controller = new ElevatorController(building.getElevators());

        assign(controller, new HallRequest(4, Direction.DOWN));
        assign(controller, new HallRequest(2, Direction.UP));

        for (int step = 1; step <= 100; step++) {
            boolean allIdle = true;
            System.out.printf("%nStep %d%n", step);

            for (Elevator elevator : building.getElevators()) {
                if (elevator.getState() == ElevatorState.DOOR_OPEN) {
                    elevator.closeDoor();
                } else {
                    elevator.move();
                }

                System.out.printf("Elevator %d: floor %d, direction %s, state %s, hall pickups %d, car stops %d%n",
                        elevator.getElevatorId(), elevator.getCurrentFloor(), elevator.getDirection(),
                        elevator.getState(), elevator.getHallPickups().size(), elevator.getCarDestinations().size());
                allIdle &= elevator.isIdle();
            }

            if (allIdle) {
                System.out.println("All requests served.");
                return;
            }
        }

        throw new IllegalStateException("Simulation did not finish within 100 steps");
    }

    private static void assign(ElevatorController controller, HallRequest request) {
        Elevator assigned = controller.allocateHallRequest(request);
        System.out.printf("Assigned floor %d %s request to elevator %d.%n",
                request.getFloor(), request.getDirection(), assigned.getElevatorId());
    }
}
