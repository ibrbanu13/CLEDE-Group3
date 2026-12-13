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
