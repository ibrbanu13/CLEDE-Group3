package test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import src.cli.CommandInterpreter;
import src.dispatch.Dispatcher;
import src.dispatch.RequestRegistry;
import src.graph.CampusGraph;
import src.model.Package;
import src.model.RequestState;
import src.model.Vehicle;
import src.structures.AuditLog;
import src.structures.EmergencyHeap;
import src.structures.PackageBST;
import src.structures.RequestQueue;
import src.structures.VehicleList;

public class CommandInterpreterTests {

    public static void run() {

        System.out.println("\n--- CommandInterpreter Tests ---");

        testReferenceScenarioCommands();
        testCaseInsensitiveCommands();
        testUnknownCommand();
        testWrongArgumentCount();
        testNonNumericUrgency();
        testIllegalTransitionCommand();
        testExit();
        testDeterministicOutput();
        testNullDispatcher();
        testSetupCommands();
        testSetupValidation();
        testReferenceScenarioFromSetupCommands();
        testBonusCommands();
    }

    private static void testReferenceScenarioCommands() {

        Dispatcher d = dispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        String output = runSilently(cli,
            "ROUTINE R1 P1 C",
            "EMERGENCY E1 D 5",
            "DISPATCH",
            "ROUTE E1",
            "COMPLETE E1");

        TestUtil.check("Commands: E1 is dispatched", output.contains("Successfully dispatched: Request E1"));
        TestUtil.check("Commands: ROUTE shows A-B-C-D with cost 7",
            output.contains("Path: [A, B, C, D], Total cost: 7"));
        TestUtil.checkEquals("Commands: R1 is still pending", RequestState.PENDING,
            d.getRegistry().findById("R1").getState());
        TestUtil.checkEquals("Commands: V1 ends at D", "D",
            d.getVehicleList().findVehicleById("V1").getLocation());
    }

    private static void testCaseInsensitiveCommands() {

        Dispatcher d = dispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        runSilently(cli, "emergency E1 D 5");

        TestUtil.check("Lower-case command is accepted", d.getRegistry().findById("E1") != null);
    }

    private static void testUnknownCommand() {

        Dispatcher d = dispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        String output = runSilently(cli, "FLY");

        TestUtil.check("Unknown command prints an error", output.contains("Unknown command"));
        TestUtil.check("Unknown command is logged as an error", lastLogLine(d).contains("ERROR"));
    }

    private static void testWrongArgumentCount() {

        Dispatcher d = dispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        String output = runSilently(cli, "COMPLETE", "DISPATCH now");

        TestUtil.check("Missing argument is rejected", output.contains("Incorrect number of arguments"));
        TestUtil.checkEquals("Both wrong commands are logged as errors", 2, countErrors(d));
    }

    private static void testNonNumericUrgency() {

        Dispatcher d = dispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        String output = runSilently(cli, "EMERGENCY E1 D high");

        TestUtil.check("Non-numeric urgency is rejected", output.contains("Expected a valid integer"));
        TestUtil.checkEquals("Rejected emergency is not stored", null, d.getRegistry().findById("E1"));
    }

    private static void testIllegalTransitionCommand() {

        Dispatcher d = dispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        String output = runSilently(cli, "EMERGENCY E1 D 5", "COMPLETE E1");

        TestUtil.check("COMPLETE on a pending request is rejected", output.contains("is not currently assigned"));
    }

    private static void testExit() {

        CommandInterpreter cli = new CommandInterpreter(dispatcher());

        boolean[] results = new boolean[2];
        runSilently(() -> {
            results[0] = cli.executeCommand("HELP");
            results[1] = cli.executeCommand("EXIT");
        });

        TestUtil.check("Program keeps running after a normal command", results[0]);
        TestUtil.check("EXIT stops the program", !results[1]);
    }

    private static void testDeterministicOutput() {

        String[] script = {
            "ROUTINE R1 P1 C", "EMERGENCY E1 D 5", "DISPATCH",
            "COMPLETE E1", "CANCEL R1", "REQUESTS", "AUDIT"
        };

        String first = runSilently(new CommandInterpreter(dispatcher()), script);
        String second = runSilently(new CommandInterpreter(dispatcher()), script);

        TestUtil.checkEquals("Same input gives the same output", first, second);
    }

    private static void testNullDispatcher() {

        TestUtil.expectError(
            "Interpreter rejects a null dispatcher",
            () -> new CommandInterpreter(null)
        );
    }

    private static void testSetupCommands() {

        Dispatcher d = emptyDispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        runSilently(cli,
            "ADDROAD A B 2",
            "ADDROAD B C 3",
            "ADDVEHICLE V1 A BOTH",
            "ADDPKG P1 C",
            "ADDPKG P2 C 20 100");

        TestUtil.checkEquals("ADDROAD creates the buildings", 3, d.getGraph().getVertexCount());
        TestUtil.check("ADDROAD reuses an existing building",
            d.getGraph().getVertexIndex("B") != -1);
        TestUtil.check("ADDVEHICLE registers the vehicle",
            d.getVehicleList().findVehicleById("V1") != null);
        TestUtil.check("ADDPKG registers the package", d.getPackageBST().find(1) != null);
        TestUtil.checkEquals("ADDPKG default weight is 1", 1, d.getPackageBST().find(1).getWeight());
        TestUtil.checkEquals("ADDPKG explicit weight", 20, d.getPackageBST().find(2).getWeight());
        TestUtil.checkEquals("ADDPKG explicit value", 100, d.getPackageBST().find(2).getValue());
        TestUtil.checkEquals("Valid setup commands log no errors", 0, countErrors(d));
    }

    private static void testSetupValidation() {

        Dispatcher d = emptyDispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        runSilently(cli, "ADDROAD A B 2", "ADDPKG P1 B");

        TestUtil.check("Negative road time is rejected",
            runSilently(cli, "ADDROAD A B -1").contains("negative"));
        TestUtil.check("Non-numeric road time is rejected",
            runSilently(cli, "ADDROAD A B slow").contains("valid integer"));
        TestUtil.check("Vehicle at an unknown building is rejected",
            runSilently(cli, "ADDVEHICLE V1 Z BOTH").contains("Unknown location"));
        TestUtil.check("Unknown vehicle type is rejected",
            runSilently(cli, "ADDVEHICLE V1 A TRUCK").contains("ROUTINE, EMERGENCY, or BOTH"));
        TestUtil.check("Malformed vehicle ID is rejected",
            runSilently(cli, "ADDVEHICLE Vx A BOTH").contains("Invalid vehicle ID"));
        TestUtil.check("Malformed package ID is rejected",
            runSilently(cli, "ADDPKG X1 B").contains("Invalid package ID"));
        TestUtil.check("ADDPKG with 3 arguments is rejected",
            runSilently(cli, "ADDPKG P2 B 5").contains("Usage"));
        TestUtil.check("Duplicate package is rejected",
            runSilently(cli, "ADDPKG P1 B").contains("Duplicate"));

        runSilently(cli, "ADDVEHICLE V1 A BOTH");
        int before = countErrors(d);
        runSilently(cli, "ADDVEHICLE V1 B ROUTINE");
        TestUtil.checkEquals("Duplicate vehicle is rejected", before + 1, countErrors(d));

        TestUtil.check("Request to an unknown destination is rejected",
            runSilently(cli, "ROUTINE R9 P1 Z").contains("Unknown destination"));
        TestUtil.check("Emergency to an unknown destination is rejected",
            runSilently(cli, "EMERGENCY E9 Z 3").contains("Unknown destination"));
        TestUtil.checkEquals("Rejected requests are not stored", 0, d.getRegistry().size());
    }

    private static void testReferenceScenarioFromSetupCommands() {

        Dispatcher d = emptyDispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        String output = runSilently(cli,
            "ADDROAD A B 2",
            "ADDROAD B C 3",
            "ADDROAD A C 8",
            "ADDROAD C D 2",
            "ADDROAD B D 7",
            "ADDVEHICLE V1 A BOTH",
            "ADDPKG P1 C",
            "ROUTINE R1 P1 C",
            "EMERGENCY E1 D 5",
            "DISPATCH",
            "ROUTE E1",
            "COMPLETE E1");

        TestUtil.checkEquals("Setup scenario: no command failed", 0, countErrors(d));
        TestUtil.check("Setup scenario: E1 dispatched first",
            output.contains("Successfully dispatched: Request E1"));
        TestUtil.check("Setup scenario: route A-B-C-D with cost 7",
            output.contains("Path: [A, B, C, D], Total cost: 7"));
        TestUtil.checkEquals("Setup scenario: V1 ends at D", "D",
            d.getVehicleList().findVehicleById("V1").getLocation());
        TestUtil.checkEquals("Setup scenario: R1 still pending", RequestState.PENDING,
            d.getRegistry().findById("R1").getState());
    }

    private static void testBonusCommands() {

        Dispatcher d = emptyDispatcher();
        CommandInterpreter cli = new CommandInterpreter(d);

        runSilently(cli,
            "ADDPKG P1 A 10 60",
            "ADDPKG P2 A 20 100",
            "ADDPKG P3 A 30 120");

        String all = runSilently(cli, "LOAD 50");
        TestUtil.check("LOAD picks the optimal subset", all.contains("Total value: 220"));
        TestUtil.check("LOAD takes P2 and P3", all.contains("P2 ->") && all.contains("P3 ->"));
        TestUtil.check("LOAD leaves out P1", !all.contains("P1 ->"));

        TestUtil.check("LOAD with explicit IDs",
            runSilently(cli, "LOAD 50 P1 P2").contains("Total value: 160"));
        TestUtil.check("LOAD when nothing fits",
            runSilently(cli, "LOAD 5").contains("No package selected"));
        TestUtil.check("LOAD with an unknown package",
            runSilently(cli, "LOAD 50 P9").contains("Package not found"));
        TestUtil.check("LOAD with a repeated package",
            runSilently(cli, "LOAD 50 P1 P1").contains("listed twice"));
        TestUtil.check("LOAD with a negative capacity",
            runSilently(cli, "LOAD -1").contains("nonnegative"));
        TestUtil.check("LOAD with a non-numeric capacity",
            runSilently(cli, "LOAD abc").contains("valid integer"));
        TestUtil.check("LOAD without a capacity",
            runSilently(cli, "LOAD").contains("Usage"));

        String demo = runSilently(cli, "AVLDEMO");
        TestUtil.check("AVLDEMO shows an RR rotation", demo.contains("rotation RR"));
        TestUtil.check("AVLDEMO shows an LL rotation", demo.contains("rotation LL"));
        TestUtil.check("AVLDEMO shows an LR rotation", demo.contains("rotation LR"));
        TestUtil.check("AVLDEMO shows an RL rotation", demo.contains("rotation RL"));
        TestUtil.check("AVLDEMO stays balanced", !demo.contains("Balanced: false"));
        TestUtil.check("AVLDEMO custom sequence",
            runSilently(cli, "AVLDEMO 10 20 30").contains("Root: P20"));
        TestUtil.check("AVLDEMO duplicate insert",
            runSilently(cli, "AVLDEMO 10 10").contains("Duplicate"));
        TestUtil.check("AVLDEMO rejects zero",
            runSilently(cli, "AVLDEMO 0").contains("non-zero"));
    }

    private static Dispatcher emptyDispatcher() {
        return new Dispatcher(
            new RequestRegistry(),
            new RequestQueue(),
            new EmergencyHeap(),
            new VehicleList(),
            new PackageBST(),
            new CampusGraph(),
            new AuditLog()
        );
    }
    
    private static Dispatcher dispatcher() {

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

        VehicleList vehicles = new VehicleList();
        vehicles.addVehicle(new Vehicle("V1", "A", true, true));

        PackageBST packages = new PackageBST();
        packages.insert(new Package("P1", "C", 1, 1));

        return new Dispatcher(
            new RequestRegistry(),
            new RequestQueue(),
            new EmergencyHeap(),
            vehicles,
            packages,
            graph,
            new AuditLog()
        );
    }

    private static String runSilently(CommandInterpreter cli, String... commands) {

        return runSilently(() -> {
            for (String command : commands) {
                cli.executeCommand(command);
            }
        });
    }

    private static String runSilently(Runnable code) {

        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        System.setOut(new PrintStream(buffer));

        try {
            code.run();
        } finally {
            System.setOut(original);
        }

        return buffer.toString();
    }

    private static String lastLogLine(Dispatcher d) {

        String[] lines = d.getAuditLog().toLinesOldestFirst();

        return lines.length == 0 ? "" : lines[lines.length - 1];
    }

    private static int countErrors(Dispatcher d) {

        int count = 0;

        for (String line : d.getAuditLog().toLinesOldestFirst()) {
            if (line.contains("ERROR")) {
                count++;
            }
        }

        return count;
    }
}
