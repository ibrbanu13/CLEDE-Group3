package test;

import java.util.ArrayList;

import src.model.Request;
import src.model.RequestType;
import src.structures.RequestQueue;

public class RequestQueueTests {

    public static void run() {

        System.out.println("\n--- RequestQueue Tests ---");

        testEmptyQueue();
        testFifoOrder();
        testRemoveMiddle();
        testRemoveTail();
        testRemoveHead();
        testRemoveOnlyRequest();
        testRemoveMissing();
        testInvalidInput();
        testIterator();
    }

    private static void testEmptyQueue() {

        RequestQueue queue = new RequestQueue();

        TestUtil.check("New queue is empty", queue.isEmpty());
        TestUtil.checkEquals("New queue size is zero", 0, queue.size());

        TestUtil.expectError(
            "Cannot dequeue from empty queue",
            () -> queue.dequeue()
        );

        TestUtil.expectError(
            "Cannot peek at empty queue",
            () -> queue.peek()
        );
    }

    private static void testFifoOrder() {

        RequestQueue queue = queueOf("R1", "R2", "R3");

        TestUtil.checkEquals("Queue size after three insertions", 3, queue.size());
        TestUtil.checkEquals("Peek returns first request", "R1", queue.peek().getId());
        TestUtil.checkEquals("Peek does not remove request", 3, queue.size());

        TestUtil.checkEquals("FIFO: first dequeue returns R1", "R1", queue.dequeue().getId());
        TestUtil.checkEquals("FIFO: second dequeue returns R2", "R2", queue.dequeue().getId());
        TestUtil.checkEquals("FIFO: third dequeue returns R3", "R3", queue.dequeue().getId());

        TestUtil.check("Queue becomes empty after all dequeues", queue.isEmpty());
    }

    private static void testRemoveMiddle() {

        RequestQueue queue = queueOf("R1", "R2", "R3");

        TestUtil.check("Remove middle request R2", queue.removeById("R2"));
        TestUtil.checkEquals("Removing middle request preserves order", "R1", queue.dequeue().getId());
        TestUtil.checkEquals("Request after removed item remains in queue", "R3", queue.dequeue().getId());
    }

    private static void testRemoveTail() {

        RequestQueue queue = queueOf("R1", "R2");

        TestUtil.check("Remove tail request", queue.removeById("R2"));

        queue.enqueue(routine("R3", 3));

        TestUtil.checkEquals("Head is unchanged after tail removal", "R1", queue.dequeue().getId());
        TestUtil.checkEquals("New request is linked after the updated tail", "R3", queue.dequeue().getId());
        TestUtil.check("Queue is empty after tail-removal test", queue.isEmpty());
    }

    private static void testRemoveHead() {

        RequestQueue queue = queueOf("R1", "R2");

        TestUtil.check("Remove head request", queue.removeById("R1"));
        TestUtil.checkEquals("Next request becomes head after head removal", "R2", queue.peek().getId());
    }

    private static void testRemoveOnlyRequest() {

        RequestQueue queue = queueOf("R1");

        TestUtil.check("Remove only request", queue.removeById("R1"));
        TestUtil.check("Queue is empty after removing only request", queue.isEmpty());

        queue.enqueue(routine("R2", 2));

        TestUtil.checkEquals("Enqueue works after removing only request", "R2", queue.peek().getId());
    }

    private static void testRemoveMissing() {

        RequestQueue queue = queueOf("R1");

        TestUtil.check(
            "Removing nonexistent request returns false",
            !queue.removeById("UNKNOWN")
        );
    }

    private static void testInvalidInput() {

        RequestQueue queue = new RequestQueue();

        TestUtil.expectError(
            "Cannot remove using null ID",
            () -> queue.removeById(null)
        );

        TestUtil.expectError(
            "Cannot enqueue null request",
            () -> queue.enqueue(null)
        );

        TestUtil.expectError(
            "Cannot enqueue emergency request in routine queue",
            () -> queue.enqueue(emergency("E1", 1, 5))
        );

        Request assigned = routine("R4", 4);
        assigned.markAssigned("V1");

        TestUtil.expectError(
            "Cannot enqueue assigned request",
            () -> queue.enqueue(assigned)
        );
    }

    private static void testIterator() {

        RequestQueue queue = queueOf("R1", "R2", "R3");

        ArrayList<String> iteratedIds = new ArrayList<>();

        for (Request request : queue) {
            iteratedIds.add(request.getId());
        }

        ArrayList<String> expectedIds = new ArrayList<>();
        expectedIds.add("R1");
        expectedIds.add("R2");
        expectedIds.add("R3");

        TestUtil.checkEquals("Iterator returns requests in FIFO order", expectedIds, iteratedIds);
        TestUtil.checkEquals("Iteration does not modify queue size", 3, queue.size());
        TestUtil.checkEquals("Queue still contains first request after iteration", "R1", queue.peek().getId());
    }


    private static RequestQueue queueOf(String... ids) {

        RequestQueue queue = new RequestQueue();

        for (int i = 0; i < ids.length; i++) {
            queue.enqueue(routine(ids[i], i + 1));
        }

        return queue;
    }

    private static Request routine(String id, int arrival) {
        return new Request(id, "P1", "A", arrival, 0, RequestType.ROUTINE);
    }

    private static Request emergency(String id, int arrival, int urgency) {
        return new Request(id, null, "A", arrival, urgency, RequestType.EMERGENCY);
    }
}
