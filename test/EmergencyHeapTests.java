package test;

import java.util.ArrayList;

import src.model.Request;
import src.model.RequestType;
import src.structures.EmergencyHeap;

public class EmergencyHeapTests {

    public static void run() {

        System.out.println("\n--- EmergencyHeap Tests ---");

        testEmptyHeap();
        testPriorityOrder();
        testOrderedTraversal();
        testRemoveById();
        testInvalidInsert();
    }

    private static void testEmptyHeap() {

        EmergencyHeap heap = new EmergencyHeap();

        TestUtil.check("New heap is empty", heap.isEmpty());
        TestUtil.checkEquals("New heap size is zero", 0, heap.size());

        TestUtil.expectError(
            "Cannot extract from empty heap",
            () -> heap.extractMax()
        );

        TestUtil.expectError(
            "Cannot peek at empty heap",
            () -> heap.peek()
        );
    }

    private static void testPriorityOrder() {

        EmergencyHeap heap = sampleHeap();

        TestUtil.checkEquals("Heap size after four insertions", 4, heap.size());
        TestUtil.checkEquals("Peek returns highest urgency", "E2", heap.peek().getId());
        TestUtil.checkEquals("Peek does not remove item", 4, heap.size());

        TestUtil.checkEquals("Higher urgency is extracted first", "E2", heap.extractMax().getId());
        TestUtil.checkEquals("Equal urgency uses earlier arrival number", "E3", heap.extractMax().getId());
        TestUtil.checkEquals("Next highest urgency is extracted", "E1", heap.extractMax().getId());
        TestUtil.checkEquals("Lowest urgency is extracted last", "E4", heap.extractMax().getId());

        TestUtil.check("Heap becomes empty after extraction", heap.isEmpty());
    }

    private static void testOrderedTraversal() {

        EmergencyHeap heap = sampleHeap();

        TestUtil.checkEquals(
            "Ordered traversal returns correct priority order",
            ids("E2", "E3", "E1", "E4"),
            orderedIds(heap)
        );

        TestUtil.checkEquals("Ordered traversal does not modify original heap", 4, heap.size());
        TestUtil.checkEquals("Original heap root remains unchanged", "E2", heap.peek().getId());
    }

    private static void testRemoveById() {

        EmergencyHeap heap = sampleHeap();

        TestUtil.check("Remove request E1 by ID", heap.removeById("E1"));
        TestUtil.checkEquals("Heap size decreases after removal", 3, heap.size());

        TestUtil.checkEquals(
            "Heap order is still correct after removal",
            ids("E2", "E3", "E4"),
            orderedIds(heap)
        );

        TestUtil.check(
            "Removing nonexistent ID returns false",
            !heap.removeById("UNKNOWN")
        );

        TestUtil.expectError(
            "Cannot remove using null ID",
            () -> heap.removeById(null)
        );
    }

    private static void testInvalidInsert() {

        EmergencyHeap heap = new EmergencyHeap();

        heap.insert(emergency("E5", 5, 4));

        TestUtil.expectError(
            "Cannot insert duplicate emergency ID",
            () -> heap.insert(emergency("E5", 6, 5))
        );

        TestUtil.expectError(
            "Cannot insert null request",
            () -> heap.insert(null)
        );

        TestUtil.expectError(
            "Cannot insert routine request in emergency heap",
            () -> heap.insert(routine("R10", 10))
        );

        Request completed = emergency("E6", 6, 4);
        completed.markAssigned("V1");
        completed.markCompleted();

        TestUtil.expectError(
            "Cannot insert completed emergency request",
            () -> heap.insert(completed)
        );
    }

    private static EmergencyHeap sampleHeap() {

        EmergencyHeap heap = new EmergencyHeap();

        heap.insert(emergency("E1", 1, 3));
        heap.insert(emergency("E2", 2, 5));
        heap.insert(emergency("E3", 3, 5));
        heap.insert(emergency("E4", 4, 2));

        return heap;
    }

    private static ArrayList<String> orderedIds(EmergencyHeap heap) {

        ArrayList<String> result = new ArrayList<>();

        for (Request request : heap.getOrderedRequests()) {
            result.add(request.getId());
        }

        return result;
    }

    private static ArrayList<String> ids(String... values) {

        ArrayList<String> result = new ArrayList<>();

        for (String value : values) {
            result.add(value);
        }

        return result;
    }

    private static Request routine(String id, int arrival) {
        return new Request(id, "P1", "A", arrival, 0, RequestType.ROUTINE);
    }

    private static Request emergency(String id, int arrival, int urgency) {
        return new Request(id, null, "A", arrival, urgency, RequestType.EMERGENCY);
    }
}
