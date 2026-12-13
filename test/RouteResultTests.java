package test;

import java.util.ArrayList;

import src.graph.RouteResult;

public class RouteResultTests {

    public static void run() {

        System.out.println("\n--- RouteResult Tests ---");

        testReachableRoute();
        testDefensiveCopies();
        testUnreachableRoute();
    }

    private static void testReachableRoute() {

        ArrayList<String> path = samplePath();
        RouteResult result = new RouteResult(path, 5);

        TestUtil.check("Constructed route is reachable", result.isReachable());
        TestUtil.checkEquals("Route stores correct total cost", 5, result.getTotalCost());
        TestUtil.checkEquals("Route stores correct path", path, result.getPath());
    }

    private static void testDefensiveCopies() {

        ArrayList<String> path = samplePath();
        RouteResult result = new RouteResult(path, 5);

        path.clear();

        TestUtil.checkEquals("Changing original path does not change result", 3, result.getPath().size());

        ArrayList<String> returnedPath = result.getPath();
        returnedPath.clear();

        TestUtil.checkEquals("Changing returned path does not change result", 3, result.getPath().size());
    }

    private static void testUnreachableRoute() {

        RouteResult unreachable = RouteResult.unreachable();

        TestUtil.check("Unreachable result reports false", !unreachable.isReachable());
        TestUtil.checkEquals("Unreachable result has cost -1", -1, unreachable.getTotalCost());
        TestUtil.checkEquals("Unreachable result has empty path", 0, unreachable.getPath().size());
    }

    // ---------- helpers ----------

    private static ArrayList<String> samplePath() {

        ArrayList<String> path = new ArrayList<>();
        path.add("A");
        path.add("B");
        path.add("C");

        return path;
    }
}
