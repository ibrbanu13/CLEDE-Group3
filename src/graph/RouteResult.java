
package src.graph;

import java.util.ArrayList;

public class RouteResult {

    private final ArrayList<String> path;
    private final int totalCost;
    private final boolean reachable;

    public RouteResult(ArrayList<String> path, int totalCost) {
        this.path = new ArrayList<>(path);
        this.totalCost = totalCost;
        this.reachable = true;
    }

    private RouteResult() {
        this.path = new ArrayList<>();
        this.totalCost = -1;
        this.reachable = false;
    }

    public static RouteResult unreachable() {
        return new RouteResult();
    }

    public ArrayList<String> getPath() {
        return new ArrayList<>(path);
    }

    public int getTotalCost() {
        return totalCost;
    }

    public boolean isReachable() {
        return reachable;
    }

    @Override
    public String toString() {

        if (!reachable) {
            return "No route exists.";
        }

        return "Path: " + path + ", Total cost: " + totalCost;
    }
}
