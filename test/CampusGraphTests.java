package test;

import java.util.ArrayList;

import src.graph.CampusGraph;

public class CampusGraphTests {

    public static void run() {

        System.out.println("\n--- CampusGraph Tests ---");

        testVertices();
        testInvalidVertices();
        testRoads();
        testInvalidRoads();
        testInvalidIndexes();
        testDefensiveCopy();
    }

    private static void testVertices() {

        CampusGraph graph = new CampusGraph();

        TestUtil.checkEquals("New graph has zero vertices", 0, graph.getVertexCount());

        addVertices(graph, "A", "B", "C");

        TestUtil.checkEquals("Graph contains three vertices", 3, graph.getVertexCount());
        TestUtil.checkEquals("Vertex A has index zero", 0, graph.getVertexIndex("A"));
        TestUtil.checkEquals("Vertex C has correct name", "C", graph.getVertexName(2));
        TestUtil.checkEquals("Unknown vertex returns -1", -1, graph.getVertexIndex("UNKNOWN"));
    }

    private static void testInvalidVertices() {

        CampusGraph graph = new CampusGraph();
        addVertices(graph, "A", "B", "C");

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
    }

    private static void testRoads() {

        CampusGraph graph = new CampusGraph();
        addVertices(graph, "A", "B", "C");

        graph.addRoad("A", "B", 5);

        TestUtil.checkEquals("Road creates edge from A to B", 5,
            graph.getNeighbors(0).get(0).getWeight());

        TestUtil.checkEquals("Road is undirected: B connects to A", 0,
            graph.getNeighbors(1).get(0).getDestinationIndex());

        graph.addRoad("A", "B", 2);

        TestUtil.checkEquals("Duplicate road keeps smaller weight", 2,
            graph.getNeighbors(0).get(0).getWeight());

        TestUtil.checkEquals("Duplicate road updates reverse edge too", 2,
            graph.getNeighbors(1).get(0).getWeight());

        graph.addRoad("A", "B", 8);

        TestUtil.checkEquals("Larger duplicate road does not replace smaller weight", 2,
            graph.getNeighbors(0).get(0).getWeight());

        graph.addRoad("B", "C", 0);

        TestUtil.checkEquals("Zero-weight road is accepted", 0,
            graph.getNeighbors(1).get(1).getWeight());
    }

    private static void testInvalidRoads() {

        CampusGraph graph = new CampusGraph();
        addVertices(graph, "A", "B", "C");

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
    }

    private static void testInvalidIndexes() {

        CampusGraph graph = new CampusGraph();
        addVertices(graph, "A", "B", "C");

        TestUtil.expectError(
            "Invalid neighbor index is rejected",
            () -> graph.getNeighbors(10)
        );

        TestUtil.expectError(
            "Invalid vertex name index is rejected",
            () -> graph.getVertexName(-1)
        );
    }

    private static void testDefensiveCopy() {

        CampusGraph graph = new CampusGraph();
        addVertices(graph, "A", "B", "C");
        graph.addRoad("A", "B", 2);

        ArrayList<CampusGraph.Edge> copiedNeighbors = graph.getNeighbors(0);
        copiedNeighbors.clear();

        TestUtil.checkEquals("Neighbor list is returned as a defensive copy", 1,
            graph.getNeighbors(0).size());
    }


    private static void addVertices(CampusGraph graph, String... names) {

        for (String name : names) {
            graph.addVertex(name);
        }
    }
}
