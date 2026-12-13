package test;

import java.util.ArrayList;

import src.dispatch.RequestRegistry;
import src.model.Request;

public class RequestRegistryTests {

    public static void run() {

        System.out.println("\n--- RequestRegistry Tests ---");

        testArrivalNumbers();
        testDuplicateIds();
        testInvalidInput();
        testUrgencyRange();
        testLookupAndOrder();
        testPackageReferences();
    }

    private static void testArrivalNumbers() {

        RequestRegistry registry = new RequestRegistry();

        Request r1 = registry.submitRoutine("R1", "P1", "C");
        Request e1 = registry.submitEmergency("E1", "D", 5);
        Request r2 = registry.submitRoutine("R2", "P2", "B");

        TestUtil.checkEquals("First request gets arrival number 1", 1, r1.getArrivalNumber());
        TestUtil.checkEquals("Routine and emergency share one arrival counter", 2, e1.getArrivalNumber());
        TestUtil.checkEquals("Third request gets arrival number 3", 3, r2.getArrivalNumber());
    }

    private static void testDuplicateIds() {

        RequestRegistry registry = new RequestRegistry();
        registry.submitRoutine("R1", "P1", "C");

        TestUtil.expectError(
            "Duplicate routine request ID is rejected",
            () -> registry.submitRoutine("R1", "P2", "B")
        );

        TestUtil.expectError(
            "Emergency cannot reuse a routine request ID",
            () -> registry.submitEmergency("R1", "D", 3)
        );

        TestUtil.checkEquals("Rejected requests are not stored", 1, registry.size());
        TestUtil.checkEquals("Rejected requests do not use an arrival number", 2, registry.getNextArrivalNumber());
    }

    private static void testInvalidInput() {

        RequestRegistry registry = new RequestRegistry();

        TestUtil.expectError(
            "Empty request ID is rejected",
            () -> registry.submitRoutine(" ", "P1", "C")
        );

        TestUtil.expectError(
            "Empty destination is rejected",
            () -> registry.submitEmergency("E1", " ", 3)
        );

        TestUtil.expectError(
            "Routine request without package ID is rejected",
            () -> registry.submitRoutine("R1", null, "C")
        );
    }

    private static void testUrgencyRange() {

        RequestRegistry registry = new RequestRegistry();

        TestUtil.expectError(
            "Urgency 0 is rejected",
            () -> registry.submitEmergency("E1", "D", 0)
        );

        TestUtil.expectError(
            "Urgency 6 is rejected",
            () -> registry.submitEmergency("E2", "D", 6)
        );

        TestUtil.checkEquals("Urgency 1 is accepted", 1,
            registry.submitEmergency("E3", "D", 1).getUrgencyLevel());

        TestUtil.checkEquals("Urgency 5 is accepted", 5,
            registry.submitEmergency("E4", "D", 5).getUrgencyLevel());
    }

    private static void testLookupAndOrder() {

        RequestRegistry registry = new RequestRegistry();
        registry.submitRoutine("R1", "P1", "C");
        registry.submitEmergency("E1", "D", 5);

        TestUtil.checkEquals("Find returns the request", "E1", registry.findById("E1").getId());
        TestUtil.checkEquals("Find returns null for unknown ID", null, registry.findById("UNKNOWN"));

        ArrayList<Request> all = registry.getAllRequests();

        TestUtil.checkEquals("All requests are listed in arrival order", "R1", all.get(0).getId());

        all.clear();

        TestUtil.checkEquals("Request list is returned as a copy", 2, registry.size());
    }

    private static void testPackageReferences() {

        RequestRegistry registry = new RequestRegistry();
        Request pending = registry.submitRoutine("R1", "P1", "C");
        Request completed = registry.submitRoutine("R2", "P2", "C");
        Request cancelled = registry.submitRoutine("R3", "P3", "C");

        completed.markAssigned("V1");
        completed.markCompleted();
        cancelled.markCancelled();

        TestUtil.check("Package of pending request is referenced", registry.isPackageReferenced("P1"));
        TestUtil.check("Package of completed request is not referenced", !registry.isPackageReferenced("P2"));
        TestUtil.check("Package of cancelled request is not referenced", !registry.isPackageReferenced("P3"));
        TestUtil.check("Unknown package is not referenced", !registry.isPackageReferenced("P9"));

        pending.markAssigned("V1");

        TestUtil.check("Package of assigned request is referenced", registry.isPackageReferenced("P1"));
    }
}
