package test;

import src.model.Vehicle;
import src.model.VehicleState;
import src.structures.VehicleList;

public class VehicleListTests {
    public static void run() {
        System.out.println("--- VehicleList ---");
        emptyList();
        insertAndLookup();
        duplicateRejected();
        statusUpdate();
        locationUpdate();
        illegalMove();
        deleteHeadMiddleTail();
        deleteOnlyElement();
    }

    static void add(VehicleList list, Vehicle v) { list.addVehicle(v); }
    static void remove(VehicleList list, String id) { list.removeVehicle(id); }

    static void emptyList() {
        VehicleList list = new VehicleList();
        TestUtil.checkEquals("VList empty: getAllVehicles size", 0, list.getAllVehicles().size());
        TestUtil.check("VList empty: find is null", list.findVehicleById("V1") == null);
        TestUtil.expectError("VList empty: delete throws", () -> remove(list, "V1"));
    }

    static void insertAndLookup() {
        VehicleList list = new VehicleList();
        add(list, TestUtil.vehicle(1));
        add(list, TestUtil.vehicle(2));
        add(list, TestUtil.vehicle(3));
        TestUtil.checkEquals("VList size 3", 3, list.getAllVehicles().size());
        TestUtil.check("VList find hit", list.findVehicleById("V2") != null);
        TestUtil.check("VList find miss", list.findVehicleById("V9") == null);
    }

    static void duplicateRejected() {
        VehicleList list = new VehicleList();
        add(list, TestUtil.vehicle(1));
        TestUtil.expectError("VList duplicate ID throws", () -> add(list, TestUtil.vehicle(1)));
        TestUtil.checkEquals("VList duplicate leaves size 1", 1, list.getAllVehicles().size());
    }

    static void statusUpdate() {
        VehicleList list = new VehicleList();
        add(list, TestUtil.vehicle(1));
        Vehicle v = list.findVehicleById("V1");
        TestUtil.check("VList new vehicle is available", v.getState() == VehicleState.AVAILABLE);
        v.markBusy();
        TestUtil.check("VList status -> busy",
                list.findVehicleById("V1").getState() == VehicleState.BUSY);
        v.markAvailable();
        TestUtil.check("VList status -> available",
                list.findVehicleById("V1").getState() == VehicleState.AVAILABLE);
    }

    static void locationUpdate() {
        VehicleList list = new VehicleList();
        add(list, TestUtil.vehicle(1, "A", true, true));
        Vehicle v = list.findVehicleById("V1");

        v.markBusy();
        v.moveTo("D");
        TestUtil.checkEquals("VList location after move", "D", v.getLocation());

        v.markAvailable();
        TestUtil.check("VList available again after move",
                v.getState() == VehicleState.AVAILABLE);
    }

    static void illegalMove() {
        VehicleList list = new VehicleList();
        add(list, TestUtil.vehicle(1, "A", true, true));
        Vehicle v = list.findVehicleById("V1");

        TestUtil.expectError("VList move while available throws", () -> v.moveTo("D"));
        TestUtil.checkEquals("VList failed move keeps location", "A", v.getLocation());
    }

    static void deleteHeadMiddleTail() {
        VehicleList list = new VehicleList();
        for (int i = 1; i <= 4; i++) add(list, TestUtil.vehicle(i));
        remove(list, "V1");   // head
        remove(list, "V3");   // middle
        remove(list, "V4");   // tail
        TestUtil.checkEquals("VList after 3 deletes: size", 1, list.getAllVehicles().size());
        TestUtil.check("VList survivor found", list.findVehicleById("V2") != null);
        TestUtil.check("VList deleted are gone",
                list.findVehicleById("V1") == null
                && list.findVehicleById("V3") == null
                && list.findVehicleById("V4") == null);
        add(list, TestUtil.vehicle(5));
        TestUtil.checkEquals("VList still usable after deletes", 2, list.getAllVehicles().size());
    }

    static void deleteOnlyElement() {
        VehicleList list = new VehicleList();
        add(list, TestUtil.vehicle(1));
        remove(list, "V1");
        TestUtil.checkEquals("VList delete only element: empty", 0, list.getAllVehicles().size());
        add(list, TestUtil.vehicle(2));
        TestUtil.check("VList reinsert after emptying", list.findVehicleById("V2") != null);
    }
}