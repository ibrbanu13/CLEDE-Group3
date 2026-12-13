package src.graph;

import src.CledeException;
import java.util.ArrayList;

public class CampusGraph {

    public static class Edge {

        private final int destinationIndex;
        private final int weight;

        public Edge(int destinationIndex, int weight) {
            this.destinationIndex = destinationIndex;
            this.weight = weight;
        }

        public int getDestinationIndex() {
            return destinationIndex;
        }

        public int getWeight() {
            return weight;
        }
    }

    private static class Vertex {

        private String name;
        private ArrayList<Edge> edges;

        public Vertex(String name) {
            this.name = name;
            this.edges = new ArrayList<>();
        }
    }

    private ArrayList<Vertex> vertices;

    public CampusGraph() {
        vertices = new ArrayList<>();
    }

    public void addVertex(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new CledeException(
                "Vertex name cannot be null or empty."
            );
        }

        if (getVertexIndex(name) != -1) {
            throw new CledeException(
                "Vertex " + name + " already exists."
            );
        }

        vertices.add(new Vertex(name));
    }

    public int getVertexIndex(String name) {

        if (name == null) {
            return -1;
        }

        for (int i = 0; i < vertices.size(); i++) {

            if (vertices.get(i).name.equals(name)) {
                return i;
            }
        }

        return -1;
    }

    public void addRoad(String from, String to, int weight) {

        if (weight < 0) {
            throw new CledeException(
                "Road weight cannot be negative."
            );
        }

        int fromIndex = getVertexIndex(from);
        int toIndex = getVertexIndex(to);

        if (fromIndex == -1) {
            throw new CledeException(
                "Unknown vertex: " + from
            );
        }

        if (toIndex == -1) {
            throw new CledeException(
                "Unknown vertex: " + to
            );
        }

        int existingIndex = findEdgeIndex(fromIndex, toIndex);

        if (existingIndex != -1) {

            Edge existingEdge =
                vertices.get(fromIndex).edges.get(existingIndex);

            if (weight < existingEdge.getWeight()) {

                updateEdge(fromIndex, toIndex, weight);
            }

            return;
        }

        vertices.get(fromIndex).edges.add(
            new Edge(toIndex, weight)
        );

        if (fromIndex != toIndex) {

            vertices.get(toIndex).edges.add(
                new Edge(fromIndex, weight)
            );
        }
    }

    private int findEdgeIndex(int fromIndex, int toIndex) {

        ArrayList<Edge> edges = vertices.get(fromIndex).edges;

        for (int i = 0; i < edges.size(); i++) {

            if (edges.get(i).getDestinationIndex() == toIndex) {
                return i;
            }
        }

        return -1;
    }

    private void updateEdge(int fromIndex, int toIndex, int weight) {

        int firstIndex = findEdgeIndex(fromIndex, toIndex);

        vertices.get(fromIndex).edges.set(
            firstIndex,
            new Edge(toIndex, weight)
        );

        if (fromIndex != toIndex) {

            int secondIndex = findEdgeIndex(toIndex, fromIndex);

            vertices.get(toIndex).edges.set(
                secondIndex,
                new Edge(fromIndex, weight)
            );
        }
    }

    public String getVertexName(int index) {

        if (index < 0 || index >= vertices.size()) {
            throw new CledeException(
                "Invalid vertex index: " + index
            );
        }

        return vertices.get(index).name;
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public ArrayList<Edge> getNeighbors(int vertexIndex) {

        if (vertexIndex < 0 || vertexIndex >= vertices.size()) {
            throw new CledeException(
                "Invalid vertex index: " + vertexIndex
            );
        }

        return new ArrayList<>(
            vertices.get(vertexIndex).edges
        );
    }

    public void display() {

        System.out.println("Campus Graph:");

        for (int i = 0; i < vertices.size(); i++) {

            Vertex vertex = vertices.get(i);

            System.out.print(vertex.name + " -> ");

            for (int j = 0; j < vertex.edges.size(); j++) {

                Edge edge = vertex.edges.get(j);

                String neighbor =
                    getVertexName(edge.getDestinationIndex());

                System.out.print(
                    neighbor + "(" + edge.getWeight() + ")"
                );

                if (j < vertex.edges.size() - 1) {
                    System.out.print(", ");
                }
            }

            System.out.println();
        }
    }
}
