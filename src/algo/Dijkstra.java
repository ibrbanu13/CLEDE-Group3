package src.algo;

import src.CledeException;
import src.graph.CampusGraph;
import src.graph.RouteResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class Dijkstra {

    private static final int INF = Integer.MAX_VALUE;

    private CampusGraph graph;

    public Dijkstra(CampusGraph graph) {

        if (graph == null) {
            throw new CledeException("Graph cannot be null.");
        }

        this.graph = graph;
    }

    private static class HeapEntry {

        int distance;
        int vertex;

        public HeapEntry(int distance, int vertex) {
            this.distance = distance;
            this.vertex = vertex;
        }
    }

    private static class MinHeap {

        private ArrayList<HeapEntry> heap;

        public MinHeap() {
            heap = new ArrayList<>();
        }

        public boolean isEmpty() {
            return heap.isEmpty();
        }

        private boolean hasHigherPriority(HeapEntry a, HeapEntry b) {

            if (a.distance != b.distance) {
                return a.distance < b.distance;
            }

            return a.vertex < b.vertex;
        }

        public void insert(int distance, int vertex) {

            heap.add(new HeapEntry(distance, vertex));

            siftUp(heap.size() - 1);
        }

        public HeapEntry extractMin() {

            if (isEmpty()) {
                throw new CledeException("Cannot extract from an empty min-heap.");
            }

            HeapEntry minimum = heap.get(0);

            HeapEntry last = heap.remove(heap.size() - 1);

            if (!isEmpty()) {
                heap.set(0, last);
                siftDown(0);
            }

            return minimum;
        }

        private void siftUp(int index) {

            while (index > 0) {

                int parent = (index - 1) / 2;

                if (hasHigherPriority(heap.get(index), heap.get(parent))) {

                    swap(index, parent);
                    index = parent;

                } else {
                    break;
                }
            }
        }

        private void siftDown(int index) {

            int size = heap.size();

            while (true) {

                int left = 2 * index + 1;
                int right = 2 * index + 2;

                int smallest = index;

                if (left < size &&
                    hasHigherPriority(heap.get(left), heap.get(smallest))) {

                    smallest = left;
                }

                if (right < size &&
                    hasHigherPriority(heap.get(right), heap.get(smallest))) {

                    smallest = right;
                }

                if (smallest == index) {
                    break;
                }

                swap(index, smallest);
                index = smallest;
            }
        }

        private void swap(int i, int j) {

            HeapEntry temp = heap.get(i);
            heap.set(i, heap.get(j));
            heap.set(j, temp);
        }
    }

    public RouteResult findShortestPath(String source, String destination) {

        int sourceIndex = graph.getVertexIndex(source);
        int destinationIndex = graph.getVertexIndex(destination);

        if (sourceIndex == -1) {
            throw new CledeException("Unknown source vertex: " + source);
        }

        if (destinationIndex == -1) {
            throw new CledeException("Unknown destination vertex: " + destination);
        }

        int vertexCount = graph.getVertexCount();

        int[] dist = new int[vertexCount];
        int[] parent = new int[vertexCount];

        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);

        dist[sourceIndex] = 0;

        MinHeap heap = new MinHeap();

        heap.insert(0, sourceIndex);

        while (!heap.isEmpty()) {

            HeapEntry current = heap.extractMin();

            int d = current.distance;
            int u = current.vertex;

            if (d != dist[u]) {
                continue;
            }

            for (CampusGraph.Edge edge : graph.getNeighbors(u)) {

                int v = edge.getDestinationIndex();
                int weight = edge.getWeight();

                if (d > INF - weight) {
                    continue;
                }

                int candidateDistance = d + weight;

                if (candidateDistance < dist[v]) {

                    dist[v] = candidateDistance;
                    parent[v] = u;

                    heap.insert(candidateDistance, v);
                }
            }
        }

        if (dist[destinationIndex] == INF) {
            return RouteResult.unreachable();
        }

        ArrayList<String> path = new ArrayList<>();

        int currentVertex = destinationIndex;

        while (currentVertex != -1) {

            path.add(graph.getVertexName(currentVertex));

            if (currentVertex == sourceIndex) {
                break;
            }

            currentVertex = parent[currentVertex];
        }

        Collections.reverse(path);

        return new RouteResult(path, dist[destinationIndex]);
    }
}
