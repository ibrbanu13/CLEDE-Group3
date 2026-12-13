package test;

import src.CledeException;
import src.model.Package;
import src.model.Vehicle;

public class TestUtil {
    public static int passed = 0;
    public static int failed = 0;

    public static void suite(String name, Runnable suite) {
    try {
        suite.run();
    } catch (Throwable t) {
        failed++;
        System.out.println("FAIL  " + name + " crashed: " + t);
    }
}
    // ---------- assertions ----------

    public static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void checkEquals(String name, Object expected, Object actual) {
        boolean same = (expected == null) ? actual == null : expected.equals(actual);
        if (same) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name
                    + "  (expected " + expected + ", got " + actual + ")");
        }
    }

    public static void expectError(String name, Runnable code) {
        try {
            code.run();
            check(name + " (expected CledeException, none thrown)", false);
        } catch (CledeException e) {
            check(name, true);
        } catch (Exception e) {
            check(name + " (wrong exception: " + e.getClass().getSimpleName() + ")", false);
        }
    }

    // ---------- test data builders ----------

    public static Package pkg(int n) {
        return new Package("P" + n, "A", 1, 1);
    }
    public static Package pkg(int n, int weight, int value) {
        return new Package("P" + n, "A", weight, value);
    }

    public static Vehicle vehicle(int n) {
        return new Vehicle("V" + n, "A", true, true);
    }
    public static Vehicle vehicle(int n, String location, boolean canRoutine, boolean canEmergency) {
        return new Vehicle("V" + n, location, canRoutine, canEmergency);
    }
}