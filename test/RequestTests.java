package test;

import src.model.Request;
import src.model.RequestState;
import src.model.RequestType;

public class RequestTests {

    public static void run() {

        System.out.println("\n--- Request Tests ---");

        testNewRequest();
        testAssign();
        testComplete();
        testCancel();
        testIllegalTransitions();
    }

    private static void testNewRequest() {

        Request request = routine("R1");

        TestUtil.checkEquals("New request is pending", RequestState.PENDING, request.getState());
        TestUtil.checkEquals("New request has no assigned vehicle", null, request.getAssignedVehicleId());
        TestUtil.checkEquals("Request stores its package ID", "P1", request.getPackageId());
        TestUtil.checkEquals("Request stores its destination", "C", request.getDestination());
        TestUtil.checkEquals("Request stores its arrival number", 1, request.getArrivalNumber());
    }

    private static void testAssign() {

        Request request = routine("R1");
        request.markAssigned("V1");

        TestUtil.checkEquals("Assigned request has state ASSIGNED", RequestState.ASSIGNED, request.getState());
        TestUtil.checkEquals("Assigned request stores vehicle ID", "V1", request.getAssignedVehicleId());

        TestUtil.expectError(
            "Cannot assign with null vehicle ID",
            () -> routine("R2").markAssigned(null)
        );

        TestUtil.expectError(
            "Cannot assign with empty vehicle ID",
            () -> routine("R3").markAssigned(" ")
        );
    }

    private static void testComplete() {

        Request request = routine("R1");
        request.markAssigned("V1");
        request.markCompleted();

        TestUtil.checkEquals("Completed request has state COMPLETED", RequestState.COMPLETED, request.getState());
    }

    private static void testCancel() {

        Request request = emergency("E1");
        request.markCancelled();

        TestUtil.checkEquals("Cancelled request has state CANCELLED", RequestState.CANCELLED, request.getState());
    }

    private static void testIllegalTransitions() {

        TestUtil.expectError(
            "Cannot complete a pending request",
            () -> routine("R1").markCompleted()
        );

        Request assigned = routine("R2");
        assigned.markAssigned("V1");

        TestUtil.expectError(
            "Cannot assign an already assigned request",
            () -> assigned.markAssigned("V2")
        );

        TestUtil.expectError(
            "Cannot cancel an assigned request",
            () -> assigned.markCancelled()
        );

        Request completed = routine("R3");
        completed.markAssigned("V1");
        completed.markCompleted();

        TestUtil.expectError(
            "Cannot cancel a completed request",
            () -> completed.markCancelled()
        );

        TestUtil.expectError(
            "Cannot complete a completed request twice",
            () -> completed.markCompleted()
        );

        Request cancelled = routine("R4");
        cancelled.markCancelled();

        TestUtil.expectError(
            "Cannot cancel an already cancelled request",
            () -> cancelled.markCancelled()
        );

        TestUtil.expectError(
            "Cannot assign a cancelled request",
            () -> cancelled.markAssigned("V1")
        );
    }

    // ---------- helpers ----------

    private static Request routine(String id) {
        return new Request(id, "P1", "C", 1, 0, RequestType.ROUTINE);
    }

    private static Request emergency(String id) {
        return new Request(id, null, "D", 1, 5, RequestType.EMERGENCY);
    }
}
