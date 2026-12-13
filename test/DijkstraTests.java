package test;

import java.util.ArrayList;

import src.algo.Dijkstra;
import src.graph.CampusGraph;
import src.graph.RouteResult;

public class DijkstraTests {

    public static void run() {

        System.out.println("\n--- Dijkstra Tests ---");

        testReferenceRoute();
        testSameVertex();
        testUnreachable();
        testZeroWeightEdge();
        testInvalidInput();
    }

    private static void testReferenceRoute() {

        Dijkstra dijkstra = new Dijkstra(referenceGraph());

        RouteResult route = dijkstra.findShortestPath("A", "D");

        TestUtil.check("Reference route is reachable", route.isReachable());
        TestUtil.checkEquals("Reference route has correct path", path("A", "B", "C", "D"), route.getPath());
        TestUtil.checkEquals("Reference route has total cost 7", 7, route.getTotalCost());
    }

    private static void testSameVertex() {

        Dijkstra dijkstra = new Dijkstra(referenceGraph());

        RouteResult sameVertex = dijkstra.findShortestPath("A", "A");

        TestUtil.check("Same source and destination is reachable", sameVertex.isReachable());
        TestUtil.checkEquals("Same vertex path contains only itself", path("A"), sameVertex.getPath());
        TestUtil.checkEquals("Same vertex route has zero cost", 0, sameVertex.getTotalCost());
    }

    private static void testUnreachable() {

        CampusGraph disconnected = new CampusGraph();
        disconnected.addVertex("X");
        disconnected.addVertex("Y");

        RouteResult unreachable = new Dijkstra(disconnected).findShortestPath("X", "Y");

        TestUtil.check("Disconnected destination is unreachable", !unreachable.isReachable());
        TestUtil.checkEquals("Unreachable route has no path", new ArrayList<String>(), unreachable.getPath());
    }

    private static void testZeroWeightEdge() {

        CampusGraph zeroGraph = new CampusGraph();
        zeroGraph.addVertex("A");
        zeroGraph.addVertex("B");
        zeroGraph.addVertex("C");
        zeroGraph.addRoad("A", "B", 0);
        zeroGraph.addRoad("B", "C", 4);

        RouteResult zeroRoute = new Dijkstra(zeroGraph).findShortestPath("A", "C");

        TestUtil.checkEquals("Dijkstra handles zero-weight edges", 4, zeroRoute.getTotalCost());
    }

    private static void testInvalidInput() {

        Dijkstra dijkstra = new Dijkstra(referenceGraph());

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

    private static CampusGraph referenceGraph() {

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

        return graph;
    }

    private static ArrayList<String> path(String... vertices) {

        ArrayList<String> result = new ArrayList<>();

        for (String vertex : vertices) {
            result.add(vertex);
        }

        return result;
    }
}
