package test;

import src.model.RequestType;
import src.model.Vehicle;
import src.model.VehicleState;

public class VehicleTests {

    public static void run() {

        System.out.println("\n--- Vehicle Tests ---");

        testNewVehicle();
        testCapabilities();
        testStateChanges();
        testMove();
        testNumericId();
    }

    private static void testNewVehicle() {

        Vehicle vehicle = new Vehicle("V1", "A", true, true);

        TestUtil.checkEquals("New vehicle is available", VehicleState.AVAILABLE, vehicle.getState());
        TestUtil.checkEquals("New vehicle stores its location", "A", vehicle.getLocation());
    }

    private static void testCapabilities() {

        Vehicle routineOnly = new Vehicle("V1", "A", true, false);
        Vehicle emergencyOnly = new Vehicle("V2", "A", false, true);

        TestUtil.check("Routine-only vehicle can do routine work", routineOnly.canDo(RequestType.ROUTINE));
        TestUtil.check("Routine-only vehicle cannot do emergency work", !routineOnly.canDo(RequestType.EMERGENCY));
        TestUtil.check("Emergency-only vehicle can do emergency work", emergencyOnly.canDo(RequestType.EMERGENCY));
        TestUtil.check("Emergency-only vehicle cannot do routine work", !emergencyOnly.canDo(RequestType.ROUTINE));
    }

    private static void testStateChanges() {

        Vehicle vehicle = new Vehicle("V1", "A", true, true);

        vehicle.markBusy();
        TestUtil.checkEquals("Vehicle becomes busy", VehicleState.BUSY, vehicle.getState());

        TestUtil.expectError(
            "Cannot mark a busy vehicle busy again",
            () -> vehicle.markBusy()
        );

        vehicle.markAvailable();
        TestUtil.checkEquals("Vehicle becomes available again", VehicleState.AVAILABLE, vehicle.getState());

        TestUtil.expectError(
            "Cannot mark an available vehicle available again",
            () -> vehicle.markAvailable()
        );
    }

    private static void testMove() {

        Vehicle available = new Vehicle("V1", "A", true, true);

        TestUtil.expectError(
            "Cannot move an available vehicle",
            () -> available.moveTo("D")
        );

        Vehicle busy = new Vehicle("V2", "A", true, true);
        busy.markBusy();
        busy.moveTo("D");

        TestUtil.checkEquals("Busy vehicle moves to new location", "D", busy.getLocation());

        TestUtil.expectError(
            "Cannot move to an empty location",
            () -> busy.moveTo(" ")
        );
    }

    private static void testNumericId() {

        TestUtil.checkEquals("Vehicle numeric ID is parsed", 12,
            new Vehicle("V12", "A", true, true).getNumericId());

        TestUtil.expectError(
            "Invalid vehicle ID is rejected",
            () -> new Vehicle("X1", "A", true, true).getNumericId()
        );
    }
}
