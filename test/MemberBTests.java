package test;

import java.util.ArrayList;

import src.CledeException;
import src.model.Request;
import src.model.RequestState;
import src.model.RequestType;
import src.structures.RequestQueue;
import src.structures.EmergencyHeap;
import src.graph.CampusGraph;
import src.graph.RouteResult;
import src.algo.Dijkstra;

public class MemberBTests {

    public static void run() {

        System.out.println("\n==================================");
        System.out.println(" MEMBER B TESTS");
        System.out.println("==================================");

        testRequestQueue();
        testEmergencyHeap();
        testCampusGraph();
        testDijkstra();
        testRouteResult();
    }

    // ==========================================
    // 1. REQUEST QUEUE TESTS
    // ==========================================

    private static void testRequestQueue() {

        System.out.println("\n--- RequestQueue Tests ---");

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

        Request r1 = routine("R1", 1);
        Request r2 = routine("R2", 2);
        Request r3 = routine("R3", 3);

        queue.enqueue(r1);
        queue.enqueue(r2);
        queue.enqueue(r3);

        TestUtil.checkEquals("Queue size after three insertions", 3, queue.size());

        TestUtil.checkEquals(
            "Peek returns first request",
            "R1",
            queue.peek().getId()
        );

        TestUtil.checkEquals(
            "Peek does not remove request",
            3,
            queue.size()
        );

        TestUtil.checkEquals(
            "FIFO: first dequeue returns R1",
            "R1",
            queue.dequeue().getId()
        );

        TestUtil.checkEquals(
            "FIFO: second dequeue returns R2",
            "R2",
            queue.dequeue().getId()
        );

        TestUtil.checkEquals(
            "FIFO: third dequeue returns R3",
            "R3",
            queue.dequeue().getId()
        );

        TestUtil.check("Queue becomes empty after all dequeues", queue.isEmpty());

        queue.enqueue(r1);
        queue.enqueue(r2);
        queue.enqueue(r3);

        TestUtil.check(
            "Remove middle request R2",
            queue.removeById("R2")
        );

        TestUtil.checkEquals(
            "Removing middle request preserves order",
            "R1",
            queue.dequeue().getId()
        );

        TestUtil.checkEquals(
            "Request after removed item remains in queue",
            "R3",
            queue.dequeue().getId()
        );

        queue.enqueue(r1);
        queue.enqueue(r2);

        TestUtil.check(
            "Remove tail request",
            queue.removeById("R2")
        );

        queue.enqueue(r3);

                TestUtil.checkEquals(
            "Head is unchanged after tail removal",
            "R1",
            queue.dequeue().getId()
        );

        TestUtil.checkEquals(
            "New request is linked after the updated tail",
            "R3",
            queue.dequeue().getId()
        );

        TestUtil.check("Queue is empty after tail-removal test", queue.isEmpty());

        TestUtil.check(
            "Removing nonexistent request returns false",
            !queue.removeById("UNKNOWN")
        );
                queue.enqueue(r1);
        queue.enqueue(r2);

        TestUtil.check("Remove head request", queue.removeById("R1"));

        TestUtil.checkEquals(
            "Next request becomes head after head removal",
            "R2",
            queue.peek().getId()
        );

        queue.dequeue();

        queue.enqueue(r1);

        TestUtil.check("Remove only request", queue.removeById("R1"));
        TestUtil.check("Queue is empty after removing only request", queue.isEmpty());

        queue.enqueue(r2);

        TestUtil.checkEquals(
            "Enqueue works after removing only request",
            "R2",
            queue.peek().getId()
        );

        queue.dequeue();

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

        queue.enqueue(r1);
        queue.enqueue(r2);
        queue.enqueue(r3);

        ArrayList<String> iteratedIds = new ArrayList<>();

        for (Request request : queue) {
            iteratedIds.add(request.getId());
        }

        ArrayList<String> expectedIds = new ArrayList<>();
        expectedIds.add("R1");
        expectedIds.add("R2");
        expectedIds.add("R3");

        TestUtil.checkEquals(
            "Iterator returns requests in FIFO order",
            expectedIds,
            iteratedIds
        );

        TestUtil.checkEquals(
            "Iteration does not modify queue size",
            3,
            queue.size()
        );

        TestUtil.checkEquals(
            "Queue still contains first request after iteration",
            "R1",
            queue.peek().getId()
        );
    }

    // ==========================================
    // 2. EMERGENCY HEAP TESTS
    // ==========================================

    private static void testEmergencyHeap() {

        System.out.println("\n--- EmergencyHeap Tests ---");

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

        Request e1 = emergency("E1", 1, 3);
        Request e2 = emergency("E2", 2, 5);
        Request e3 = emergency("E3", 3, 5);
        Request e4 = emergency("E4", 4, 2);

        heap.insert(e1);
        heap.insert(e2);
        heap.insert(e3);
        heap.insert(e4);

        TestUtil.checkEquals(
            "Heap size after four insertions",
            4,
            heap.size()
        );

        TestUtil.checkEquals(
            "Peek returns highest urgency",
            "E2",
            heap.peek().getId()
        );

        TestUtil.checkEquals(
            "Peek does not remove item",
            4,
            heap.size()
        );

        TestUtil.checkEquals(
            "Higher urgency is extracted first",
            "E2",
            heap.extractMax().getId()
        );

        TestUtil.checkEquals(
            "Equal urgency uses earlier arrival number",
            "E3",
            heap.extractMax().getId()
        );

        TestUtil.checkEquals(
            "Next highest urgency is extracted",
            "E1",
            heap.extractMax().getId()
        );

        TestUtil.checkEquals(
            "Lowest urgency is extracted last",
            "E4",
            heap.extractMax().getId()
        );

        TestUtil.check("Heap becomes empty after extraction", heap.isEmpty());

        heap.insert(e1);
        heap.insert(e2);
        heap.insert(e3);
        heap.insert(e4);

        ArrayList<Request> ordered = heap.getOrderedRequests();

        ArrayList<String> actualOrder = new ArrayList<>();

        for (Request request : ordered) {
            actualOrder.add(request.getId());
        }


        ArrayList<String> expectedOrder = new ArrayList<>();
        expectedOrder.add("E2");
        expectedOrder.add("E3");
        expectedOrder.add("E1");
        expectedOrder.add("E4");

        TestUtil.checkEquals(
            "Ordered traversal returns correct priority order",
            expectedOrder,
            actualOrder
        );

        TestUtil.checkEquals(
            "Ordered traversal does not modify original heap",
            4,
            heap.size()
        );

        TestUtil.checkEquals(
            "Original heap root remains unchanged",
            "E2",
            heap.peek().getId()
        );

        TestUtil.check(
            "Remove request E1 by ID",
            heap.removeById("E1")
        );

        TestUtil.checkEquals(
            "Heap size decreases after removal",
            3,
            heap.size()
        );
        ArrayList<String> afterRemoval = new ArrayList<>();

        for (Request request : heap.getOrderedRequests()) {
            afterRemoval.add(request.getId());
        }

        ArrayList<String> expectedAfterRemoval = new ArrayList<>();
        expectedAfterRemoval.add("E2");
        expectedAfterRemoval.add("E3");
        expectedAfterRemoval.add("E4");

        TestUtil.checkEquals(
            "Heap order is still correct after removal",
            expectedAfterRemoval,
            afterRemoval
        );


        TestUtil.check(
            "Removing nonexistent ID returns false",
            !heap.removeById("UNKNOWN")
        );

        TestUtil.expectError(
            "Cannot remove using null ID",
            () -> heap.removeById(null)
        );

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

    // ==========================================
    // 3. CAMPUS GRAPH TESTS
    // ==========================================

    private static void testCampusGraph() {

        System.out.println("\n--- CampusGraph Tests ---");

        CampusGraph graph = new CampusGraph();

        TestUtil.checkEquals(
            "New graph has zero vertices",
            0,
            graph.getVertexCount()
        );

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        TestUtil.checkEquals(
            "Graph contains three vertices",
            3,
            graph.getVertexCount()
        );

        TestUtil.checkEquals(
            "Vertex A has index zero",
            0,
            graph.getVertexIndex("A")
        );

        TestUtil.checkEquals(
            "Vertex C has correct name",
            "C",
            graph.getVertexName(2)
        );

        TestUtil.checkEquals(
            "Unknown vertex returns -1",
            -1,
            graph.getVertexIndex("UNKNOWN")
        );

        TestUtil.expectError(
            "Cannot add duplicate vertex",
            () -> graph.addVertex("A")
        );

        TestUtil.expectError(
            "Cannot add null vertex",
            () -> graph.addVertex(null)
        );

        TestUtil.expectError(
            "Cannot add empty vertex name",
            () -> graph.addVertex(" ")
        );

        graph.addRoad("A", "B", 5);

        TestUtil.checkEquals(
            "Road creates edge from A to B",
            5,
            graph.getNeighbors(0).get(0).getWeight()
        );

        TestUtil.checkEquals(
            "Road is undirected: B connects to A",
            0,
            graph.getNeighbors(1).get(0).getDestinationIndex()
        );

        graph.addRoad("A", "B", 2);

        TestUtil.checkEquals(
            "Duplicate road keeps smaller weight",
            2,
            graph.getNeighbors(0).get(0).getWeight()
        );

        TestUtil.checkEquals(
            "Duplicate road updates reverse edge too",
            2,
            graph.getNeighbors(1).get(0).getWeight()
        );

        graph.addRoad("A", "B", 8);

        TestUtil.checkEquals(
            "Larger duplicate road does not replace smaller weight",
            2,
            graph.getNeighbors(0).get(0).getWeight()
        );

        graph.addRoad("B", "C", 0);

        TestUtil.checkEquals(
            "Zero-weight road is accepted",
            0,
            graph.getNeighbors(1).get(1).getWeight()
        );

        TestUtil.expectError(
            "Negative road weight is rejected",
            () -> graph.addRoad("A", "C", -1)
        );

        TestUtil.expectError(
            "Unknown source vertex is rejected",
            () -> graph.addRoad("UNKNOWN", "A", 3)
        );

        TestUtil.expectError(
            "Unknown destination vertex is rejected",
            () -> graph.addRoad("A", "UNKNOWN", 3)
        );

        TestUtil.expectError(
            "Invalid neighbor index is rejected",
            () -> graph.getNeighbors(10)
        );

        TestUtil.expectError(
            "Invalid vertex name index is rejected",
            () -> graph.getVertexName(-1)
        );

        ArrayList<CampusGraph.Edge> copiedNeighbors =
            graph.getNeighbors(0);

        copiedNeighbors.clear();

        TestUtil.checkEquals(
            "Neighbor list is returned as a defensive copy",
            1,
            graph.getNeighbors(0).size()
        );
    }

    // ==========================================
    // 4. DIJKSTRA TESTS
    // ==========================================

    private static void testDijkstra() {

        System.out.println("\n--- Dijkstra Tests ---");

        CampusGraph graph = new CampusGraph();

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");

        graph.addRoad("A", "B", 2);
        graph.addRoad("B", "C", 3);
        graph.addRoad("A", "C", 8);
        graph.addRoad("C", "D", 2);
        graph.addRoad("B", "D", 7);

        Dijkstra dijkstra = new Dijkstra(graph);

        RouteResult route =
            dijkstra.findShortestPath("A", "D");

        ArrayList<String> expectedPath = new ArrayList<>();
        expectedPath.add("A");
        expectedPath.add("B");
        expectedPath.add("C");
        expectedPath.add("D");

        TestUtil.check(
            "Reference route is reachable",
            route.isReachable()
        );

        TestUtil.checkEquals(
            "Reference route has correct path",
            expectedPath,
            route.getPath()
        );

        TestUtil.checkEquals(
            "Reference route has total cost 7",
            7,
            route.getTotalCost()
        );

        RouteResult sameVertex =
            dijkstra.findShortestPath("A", "A");

        ArrayList<String> samePath = new ArrayList<>();
        samePath.add("A");

        TestUtil.check(
            "Same source and destination is reachable",
            sameVertex.isReachable()
        );

        TestUtil.checkEquals(
            "Same vertex path contains only itself",
            samePath,
            sameVertex.getPath()
        );

        TestUtil.checkEquals(
            "Same vertex route has zero cost",
            0,
            sameVertex.getTotalCost()
        );

        CampusGraph disconnected = new CampusGraph();

        disconnected.addVertex("X");
        disconnected.addVertex("Y");

        Dijkstra disconnectedDijkstra =
            new Dijkstra(disconnected);

        RouteResult unreachable =
            disconnectedDijkstra.findShortestPath("X", "Y");

        TestUtil.check(
            "Disconnected destination is unreachable",
            !unreachable.isReachable()
        );

        TestUtil.checkEquals(
            "Unreachable route has no path",
            new ArrayList<String>(),
            unreachable.getPath()
        );

        CampusGraph zeroGraph = new CampusGraph();

        zeroGraph.addVertex("A");
        zeroGraph.addVertex("B");
        zeroGraph.addVertex("C");

        zeroGraph.addRoad("A", "B", 0);
        zeroGraph.addRoad("B", "C", 4);

        Dijkstra zeroDijkstra = new Dijkstra(zeroGraph);

        RouteResult zeroRoute =
            zeroDijkstra.findShortestPath("A", "C");

        TestUtil.checkEquals(
            "Dijkstra handles zero-weight edges",
            4,
            zeroRoute.getTotalCost()
        );

        TestUtil.expectError(
            "Dijkstra rejects unknown source",
            () -> dijkstra.findShortestPath("UNKNOWN", "A")
        );

        TestUtil.expectError(
            "Dijkstra rejects unknown destination",
            () -> dijkstra.findShortestPath("A", "UNKNOWN")
        );

        TestUtil.expectError(
            "Dijkstra rejects null graph",
            () -> new Dijkstra(null)
        );
    }

    // ==========================================
    // 5. ROUTE RESULT TESTS
    // ==========================================

    private static void testRouteResult() {

        System.out.println("\n--- RouteResult Tests ---");

        ArrayList<String> path = new ArrayList<>();
        path.add("A");
        path.add("B");
        path.add("C");

        RouteResult result = new RouteResult(path, 5);

        TestUtil.check(
            "Constructed route is reachable",
            result.isReachable()
        );

        TestUtil.checkEquals(
            "Route stores correct total cost",
            5,
            result.getTotalCost()
        );

        TestUtil.checkEquals(
            "Route stores correct path",
            path,
            result.getPath()
        );

        path.clear();

        TestUtil.checkEquals(
            "Changing original path does not change result",
            3,
            result.getPath().size()
        );

        ArrayList<String> returnedPath = result.getPath();
        returnedPath.clear();

        TestUtil.checkEquals(
            "Changing returned path does not change result",
            3,
            result.getPath().size()
        );

        RouteResult unreachable = RouteResult.unreachable();

        TestUtil.check(
            "Unreachable result reports false",
            !unreachable.isReachable()
        );

        TestUtil.checkEquals(
            "Unreachable result has cost -1",
            -1,
            unreachable.getTotalCost()
        );

        TestUtil.checkEquals(
            "Unreachable result has empty path",
            0,
            unreachable.getPath().size()
        );
    }

    // ==========================================
    // TEST DATA BUILDERS
    // ==========================================

    private static Request routine(String id, int arrival) {

        return new Request(
            id,
            "P1",
            "A",
            arrival,
            0,
            RequestType.ROUTINE
        );
    }

    private static Request emergency(
            String id,
            int arrival,
            int urgency) {

        return new Request(
            id,
            null,
            "A",
            arrival,
            urgency,
            RequestType.EMERGENCY
        );
    }
}
