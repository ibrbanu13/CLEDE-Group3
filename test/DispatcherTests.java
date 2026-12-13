package test;

import src.dispatch.Dispatcher;
import src.dispatch.RequestRegistry;
import src.graph.CampusGraph;
import src.graph.RouteResult;
import src.model.Package;
import src.model.Request;
import src.model.RequestState;
import src.model.Vehicle;
import src.model.VehicleState;
import src.structures.AuditLog;
import src.structures.EmergencyHeap;
import src.structures.PackageBST;
import src.structures.RequestQueue;
import src.structures.VehicleList;

public class DispatcherTests {

    public static void run() {

        System.out.println("\n--- Dispatcher Tests ---");

        testReferenceScenario();
        testEmergencyPriority();
        testRoutineFifo();
        testShortestVehicleChosen();
        testVehicleTieBreak();
        testSkipNoCapableVehicle();
        testSkipUnreachableRequest();
        testNothingToDispatch();
        testCancel();
        testIllegalTransitions();
        testSubmitErrors();
        testPackageDeletionGuard();
        testRouteForRequest();
        testAuditLog();
    }

    private static void testReferenceScenario() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitRoutineRequest("R1", "P1", "C");
        d.submitEmergencyRequest("E1", "D", 5);

        Request first = d.dispatchNext();

        TestUtil.checkEquals("Reference: E1 is dispatched before R1", "E1", first.getId());
        TestUtil.checkEquals("Reference: E1 is assigned to V1", "V1", first.getAssignedVehicleId());

        RouteResult route = d.getRouteForRequest("E1");

        TestUtil.checkEquals("Reference: route is A-B-C-D", "[A, B, C, D]", route.getPath().toString());
        TestUtil.checkEquals("Reference: route cost is 7", 7, route.getTotalCost());

        d.completeRequest("E1");

        Vehicle v1 = d.getVehicleList().findVehicleById("V1");

        TestUtil.checkEquals("Reference: V1 is available after COMPLETE", VehicleState.AVAILABLE, v1.getState());
        TestUtil.checkEquals("Reference: V1 is at D after COMPLETE", "D", v1.getLocation());
        TestUtil.checkEquals("Reference: R1 is still pending", RequestState.PENDING,
            d.getRegistry().findById("R1").getState());
    }

    private static void testEmergencyPriority() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitEmergencyRequest("E1", "B", 3);
        d.submitEmergencyRequest("E2", "C", 5);
        d.submitEmergencyRequest("E3", "D", 5);

        TestUtil.checkEquals("Higher urgency is dispatched first", "E2", dispatchAndComplete(d));
        TestUtil.checkEquals("Equal urgency: earlier arrival goes first", "E3", dispatchAndComplete(d));
        TestUtil.checkEquals("Lower urgency is dispatched last", "E1", dispatchAndComplete(d));
    }

    private static void testRoutineFifo() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitRoutineRequest("R1", "P1", "C");
        d.submitRoutineRequest("R2", "P2", "B");

        TestUtil.checkEquals("Routine requests are dispatched FIFO: R1 first", "R1", dispatchAndComplete(d));
        TestUtil.checkEquals("Routine requests are dispatched FIFO: R2 second", "R2", dispatchAndComplete(d));
    }

    private static void testShortestVehicleChosen() {

        Dispatcher d = dispatcher(
            vehicle("V1", "A", true, true),
            vehicle("V2", "C", true, true)
        );

        d.submitEmergencyRequest("E1", "D", 4);

        TestUtil.checkEquals("Vehicle with the shortest route is chosen", "V2",
            d.dispatchNext().getAssignedVehicleId());
    }

    private static void testVehicleTieBreak() {

        Dispatcher d = dispatcher(
            vehicle("V2", "A", true, true),
            vehicle("V1", "A", true, true)
        );

        d.submitEmergencyRequest("E1", "D", 4);

        TestUtil.checkEquals("Equal route cost: lower vehicle ID is chosen", "V1",
            d.dispatchNext().getAssignedVehicleId());
    }

    private static void testSkipNoCapableVehicle() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, false));

        d.submitEmergencyRequest("E1", "D", 5);
        d.submitRoutineRequest("R1", "P1", "C");

        TestUtil.checkEquals("Emergency without a capable vehicle is skipped", "R1",
            d.dispatchNext().getId());

        TestUtil.checkEquals("Skipped emergency stays pending", RequestState.PENDING,
            d.getRegistry().findById("E1").getState());
    }

    private static void testSkipUnreachableRequest() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitRoutineRequest("R1", "P1", "X");
        d.submitRoutineRequest("R2", "P2", "C");
        d.submitRoutineRequest("R3", "P3", "B");

        TestUtil.checkEquals("Unreachable request is skipped", "R2", dispatchAndComplete(d));

        TestUtil.checkEquals("Skipped request stays pending", RequestState.PENDING,
            d.getRegistry().findById("R1").getState());

        TestUtil.checkEquals("Skipped request keeps its place; next is R3", "R3", dispatchAndComplete(d));
    }

    private static void testNothingToDispatch() {

        Dispatcher empty = dispatcher(vehicle("V1", "A", true, true));

        TestUtil.checkEquals("Dispatch with empty queues returns nothing", null, empty.dispatchNext());

        Dispatcher noVehicles = dispatcher();
        noVehicles.submitEmergencyRequest("E1", "D", 5);

        TestUtil.checkEquals("Dispatch with no vehicles returns nothing", null, noVehicles.dispatchNext());
        TestUtil.checkEquals("Request stays pending when nothing can be assigned", RequestState.PENDING,
            noVehicles.getRegistry().findById("E1").getState());

        Dispatcher allBusy = dispatcher(vehicle("V1", "A", true, true));
        allBusy.submitEmergencyRequest("E1", "D", 5);
        allBusy.submitEmergencyRequest("E2", "C", 5);
        allBusy.dispatchNext();

        TestUtil.checkEquals("Dispatch with all vehicles busy returns nothing", null, allBusy.dispatchNext());
    }

    private static void testCancel() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitRoutineRequest("R1", "P1", "C");
        d.submitRoutineRequest("R2", "P2", "B");
        d.submitEmergencyRequest("E1", "D", 5);

        d.cancelRequest("E1");
        d.cancelRequest("R1");

        TestUtil.checkEquals("Cancelled request has state CANCELLED", RequestState.CANCELLED,
            d.getRegistry().findById("R1").getState());

        TestUtil.checkEquals("Cancel then dispatch: next pending request is used", "R2",
            d.dispatchNext().getId());
    }

    private static void testIllegalTransitions() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitEmergencyRequest("E1", "D", 5);

        TestUtil.expectError(
            "Cannot complete a pending request",
            () -> d.completeRequest("E1")
        );

        d.dispatchNext();

        TestUtil.expectError(
            "Cannot cancel an assigned request",
            () -> d.cancelRequest("E1")
        );

        d.completeRequest("E1");

        TestUtil.expectError(
            "Cannot complete a request twice",
            () -> d.completeRequest("E1")
        );

        d.submitRoutineRequest("R1", "P1", "C");
        d.cancelRequest("R1");

        TestUtil.expectError(
            "Cannot cancel an already cancelled request",
            () -> d.cancelRequest("R1")
        );

        TestUtil.expectError(
            "Cannot complete an unknown request",
            () -> d.completeRequest("UNKNOWN")
        );

        TestUtil.expectError(
            "Cannot cancel an unknown request",
            () -> d.cancelRequest("UNKNOWN")
        );
    }

    private static void testSubmitErrors() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        TestUtil.expectError(
            "Routine request with unknown package is rejected",
            () -> d.submitRoutineRequest("R1", "P9", "C")
        );

        TestUtil.expectError(
            "Routine request with malformed package ID is rejected",
            () -> d.submitRoutineRequest("R1", "BAD", "C")
        );

        d.submitEmergencyRequest("E1", "D", 5);

        TestUtil.expectError(
            "Duplicate request ID is rejected",
            () -> d.submitEmergencyRequest("E1", "C", 3)
        );

        TestUtil.expectError(
            "Urgency outside 1-5 is rejected",
            () -> d.submitEmergencyRequest("E2", "C", 9)
        );
    }

    private static void testPackageDeletionGuard() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitRoutineRequest("R1", "P1", "C");

        TestUtil.expectError(
            "Cannot delete package used by a pending request",
            () -> d.deletePackage("P1")
        );

        d.dispatchNext();

        TestUtil.expectError(
            "Cannot delete package used by an assigned request",
            () -> d.deletePackage("P1")
        );

        d.completeRequest("R1");
        d.deletePackage("P1");

        TestUtil.checkEquals("Package can be deleted after its request is completed", null,
            d.getPackageBST().find(1));

        TestUtil.expectError(
            "Cannot delete an unknown package",
            () -> d.deletePackage("P9")
        );
    }

    private static void testRouteForRequest() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitEmergencyRequest("E1", "D", 5);

        TestUtil.expectError(
            "Route is not available for a pending request",
            () -> d.getRouteForRequest("E1")
        );

        d.dispatchNext();

        Vehicle v1 = d.getVehicleList().findVehicleById("V1");

        TestUtil.checkEquals("Assigned vehicle is busy", VehicleState.BUSY, v1.getState());
        TestUtil.checkEquals("Request records its assigned vehicle", "V1",
            d.getRegistry().findById("E1").getAssignedVehicleId());
    }

    private static void testAuditLog() {

        Dispatcher d = dispatcher(vehicle("V1", "A", true, true));

        d.submitEmergencyRequest("E1", "D", 5);
        d.submitRoutineRequest("R1", "P1", "C");
        d.dispatchNext();
        d.completeRequest("E1");
        d.cancelRequest("R1");

        String[] lines = d.getAuditLog().toLinesOldestFirst();

        TestUtil.checkEquals("Audit log records every action", 5, lines.length);
        TestUtil.check("Audit log entries are numbered in order",
            lines[0].startsWith("#1 ") && lines[4].startsWith("#5 "));
        TestUtil.check("Audit log records the dispatch", lines[2].contains("assigned to vehicle V1"));
        TestUtil.check("Audit log records the completion", lines[3].contains("completed"));
        TestUtil.check("Audit log records the cancellation", lines[4].contains("cancelled"));
    }

    private static Dispatcher dispatcher(Vehicle... vehicles) {

        CampusGraph graph = new CampusGraph();

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addVertex("X");

        graph.addRoad("A", "B", 2);
        graph.addRoad("B", "C", 3);
        graph.addRoad("A", "C", 8);
        graph.addRoad("C", "D", 2);
        graph.addRoad("B", "D", 7);

        VehicleList vehicleList = new VehicleList();

        for (Vehicle vehicle : vehicles) {
            vehicleList.addVehicle(vehicle);
        }

        PackageBST packages = new PackageBST();
        packages.insert(new Package("P1", "C", 1, 1));
        packages.insert(new Package("P2", "B", 1, 1));
        packages.insert(new Package("P3", "B", 1, 1));

        return new Dispatcher(
            new RequestRegistry(),
            new RequestQueue(),
            new EmergencyHeap(),
            vehicleList,
            packages,
            graph,
            new AuditLog()
        );
    }

    private static Vehicle vehicle(String id, String location, boolean routine, boolean emergency) {
        return new Vehicle(id, location, routine, emergency);
    }

    private static String dispatchAndComplete(Dispatcher d) {

        Request request = d.dispatchNext();

        if (request == null) {
            return null;
        }

        d.completeRequest(request.getId());

        return request.getId();
    }
}
