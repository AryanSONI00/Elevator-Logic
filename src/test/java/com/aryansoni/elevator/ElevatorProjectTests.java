package com.aryansoni.elevator;

import com.aryansoni.elevator.controller.ElevatorController;
import com.aryansoni.elevator.controller.ElevatorSnapshot;
import com.aryansoni.elevator.controller.SimulationState;
import com.aryansoni.elevator.model.Direction;
import com.aryansoni.elevator.model.Elevator;
import com.aryansoni.elevator.model.ElevatorState;
import com.aryansoni.elevator.model.HallRequest;

import java.util.List;

public final class ElevatorProjectTests {
    private static int passed;

    public static void main(String[] args) {
        run("hall request assignment and service", ElevatorProjectTests::completeFlow);
        run("same-floor direction requests are deterministic", ElevatorProjectTests::sameFloorRequests);
        run("car and hall stops at one floor are both served", ElevatorProjectTests::combinedStop);
        run("opposite-direction request does not interrupt active route", ElevatorProjectTests::doesNotInterrupt);
        run("LOOK route reverses to remaining request", ElevatorProjectTests::reverses);
        run("snapshot and simulation lists are isolated", ElevatorProjectTests::snapshotIsolation);
        run("allocation chooses lower additional cost", ElevatorProjectTests::allocationCost);
        run("equal allocation cost uses lower elevator ID", ElevatorProjectTests::allocationTie);
        run("duplicate hall request is not added twice", ElevatorProjectTests::duplicateRequest);
        run("request outside building is rejected", ElevatorProjectTests::invalidRequest);
        System.out.println("Passed " + passed + "/10 tests.");
    }

    private static void completeFlow() {
        Elevator near = new Elevator(1, 1, 5);
        Elevator best = new Elevator(2, 5, 5);
        ElevatorController controller = new ElevatorController(List.of(near, best));
        HallRequest request = new HallRequest(4, Direction.DOWN);
        equal(best, controller.allocateHallRequest(request), "wrong elevator allocated");
        runUntilDoor(best, 4);
        equal(Direction.DOWN, best.getDirection(), "pickup direction not adopted");
        check(best.getHallPickups().isEmpty(), "request not removed");
        best.closeDoor();
        check(best.isIdle(), "elevator should become idle");
        check(near.getHallPickups().isEmpty(), "other elevator changed");
    }

    private static void sameFloorRequests() {
        Elevator e = new Elevator(1, 3, 5);
        e.addHallPickup(new HallRequest(3, Direction.DOWN));
        e.addHallPickup(new HallRequest(3, Direction.UP));
        e.move();
        equal(Direction.UP, e.getDirection(), "UP should be selected first");
        equal(1, e.getHallPickups().size(), "opposite request should remain");
        e.closeDoor(); e.move();
        equal(Direction.DOWN, e.getDirection(), "remaining DOWN request should be served");
        check(e.getHallPickups().isEmpty(), "DOWN request not removed");
    }

    private static void combinedStop() {
        Elevator e = new Elevator(1, 1, 5);
        e.addDestination(3); e.addHallPickup(new HallRequest(3, Direction.UP));
        runUntilDoor(e, 3);
        check(e.getCarDestinations().isEmpty() && e.getHallPickups().isEmpty(), "both stop types should clear");
    }

    private static void doesNotInterrupt() {
        Elevator e = new Elevator(1, 1, 5);
        e.addDestination(5); e.move(); e.addHallPickup(new HallRequest(3, Direction.DOWN)); e.move();
        equal(3, e.getCurrentFloor(), "unexpected floor");
        equal(5, e.getActiveDestination(), "active stop changed");
        equal(ElevatorState.MOVING, e.getState(), "opposite request interrupted route");
    }

    private static void reverses() {
        Elevator e = new Elevator(1, 3, 5);
        e.addDestination(5); e.move(); e.addHallPickup(new HallRequest(2, Direction.DOWN));
        runUntilDoor(e, 5); e.closeDoor();
        equal(Direction.DOWN, e.getDirection(), "did not reverse");
        runUntilDoor(e, 2);
        check(e.getHallPickups().isEmpty(), "reversed pickup not served");
    }

    private static void snapshotIsolation() {
        Elevator e = new Elevator(1, 1, 5); e.addDestination(4);
        SimulationState sim = new SimulationState(new ElevatorSnapshot(e), 5);
        sim.removeCarDestination(4);
        check(e.getCarDestinations().contains(4), "simulation mutated real elevator");
    }

    private static void allocationCost() {
        Elevator a = new Elevator(1, 1, 5), b = new Elevator(2, 4, 5);
        a.addDestination(5); b.addDestination(5);
        ElevatorController controller = new ElevatorController(List.of(a, b));
        equal(a, controller.allocateHallRequest(new HallRequest(2, Direction.UP)), "wrong cost winner");
    }

    private static void allocationTie() {
        Elevator a = new Elevator(1, 2, 5), b = new Elevator(2, 2, 5);
        ElevatorController controller = new ElevatorController(List.of(b, a));
        equal(a, controller.allocateHallRequest(new HallRequest(4, Direction.UP)), "tie should use lower ID");
    }

    private static void duplicateRequest() {
        Elevator e = new Elevator(1, 1, 5); HallRequest r = new HallRequest(4, Direction.UP);
        e.addHallPickup(r); new ElevatorController(List.of(e)).allocateHallRequest(r);
        equal(1, e.getHallPickups().size(), "duplicate was added");
    }

    private static void invalidRequest() {
        Elevator a = new Elevator(1, 1, 5), b = new Elevator(2, 1, 4);
        boolean thrown = false;
        try { new ElevatorController(List.of(a, b)).allocateHallRequest(new HallRequest(5, Direction.UP)); }
        catch (IllegalArgumentException expected) { thrown = true; }
        check(thrown, "out-of-range request was accepted");
    }

    private static void runUntilDoor(Elevator elevator, int floor) {
        for (int i = 0; i < 30 && elevator.getState() != ElevatorState.DOOR_OPEN; i++) elevator.move();
        equal(floor, elevator.getCurrentFloor(), "wrong arrival floor");
        equal(ElevatorState.DOOR_OPEN, elevator.getState(), "doors did not open");
    }

    private static void run(String name, Runnable test) {
        try { test.run(); passed++; System.out.println("PASS: " + name); }
        catch (RuntimeException | AssertionError failure) { throw new AssertionError("FAIL: " + name, failure); }
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    private static void equal(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) throw new AssertionError(message + "; expected=" + expected + ", actual=" + actual);
    }
}
