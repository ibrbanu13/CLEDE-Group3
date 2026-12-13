package src.cli;

import java.util.List;
import java.util.Scanner;
import src.CledeException;
import src.dispatch.Dispatcher;
import src.graph.RouteResult;
import src.model.Request;
import src.model.Vehicle;
import java.util.Arrays;
import src.algo.PackageLoader;
import src.model.Package;

public class CommandInterpreter {

    private final Dispatcher dispatcher;
    private boolean running;

    public CommandInterpreter(Dispatcher dispatcher) {

        if (dispatcher == null) {
            throw new CledeException(
                "Dispatcher cannot be null."
            );
        }

        this.dispatcher = dispatcher;
        this.running = true;
    }

    public void run() {

        Scanner scanner = new Scanner(System.in);

        System.out.println("====================================");
        System.out.println(" CLEDE - Campus Dispatch Engine");
        System.out.println(" Type HELP to see available commands.");
        System.out.println("====================================");

        while (running) {

            System.out.print("\nCLEDE> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine();

            executeCommand(line);
        }

        System.out.println("CLEDE application closed.");
    }

    public boolean executeCommand(String line) {

        if (line == null || line.isBlank()) {
            return running;
        }

        String[] parts = line.trim().split("\\s+");
        String command = parts[0].toUpperCase();

        try {

            switch (command) {

                case "HELP":
                    requireArguments(parts, 1);
                    showHelp();
                    logCommand(line);
                    break;

                case "ROUTINE":
                    requireArguments(parts, 4);

                    Request routine = dispatcher.submitRoutineRequest(
                        parts[1],
                        parts[2],
                        parts[3]
                    );

                    System.out.println(
                        "Routine request submitted: " + routine
                    );

                    logCommand(line);
                    break;

                case "EMERGENCY":
                    requireArguments(parts, 4);

                    int urgency = Integer.parseInt(parts[3]);

                    Request emergency =
                        dispatcher.submitEmergencyRequest(
                            parts[1],
                            parts[2],
                            urgency
                        );

                    System.out.println(
                        "Emergency request submitted: " + emergency
                    );

                    logCommand(line);
                    break;

                case "DISPATCH":
                    requireArguments(parts, 1);

                    Request assigned = dispatcher.dispatchNext();

                    if (assigned == null) {
                        System.out.println(
                            "No serviceable pending request or available vehicle."
                        );
                    } else {
                        System.out.println(
                            "Successfully dispatched: " + assigned
                        );
                    }

                    logCommand(line);
                    break;

                case "COMPLETE":
                    requireArguments(parts, 2);

                    dispatcher.completeRequest(parts[1]);

                    System.out.println(
                        "Request " + parts[1] + " completed."
                    );

                    logCommand(line);
                    break;

                case "CANCEL":
                    requireArguments(parts, 2);

                    dispatcher.cancelRequest(parts[1]);

                    System.out.println(
                        "Request " + parts[1] + " cancelled."
                    );

                    logCommand(line);
                    break;

                case "DELETEPKG":
                    requireArguments(parts, 2);

                    dispatcher.deletePackage(parts[1]);

                    System.out.println(
                        "Package " + parts[1] + " deleted."
                    );

                    logCommand(line);
                    break;

                case "ADDROAD":
                    requireArguments(parts, 4);
                    dispatcher.addRoad(parts[1], parts[2], Integer.parseInt(parts[3]));
                    System.out.println("Road added: " + parts[1] + "-" + parts[2] + " (" + parts[3] + ")");
                    logCommand(line);
                    break;

                case "ADDVEHICLE":
                    requireArguments(parts, 4);
                    String kind = parts[3].toUpperCase();
                    if (!kind.equals("ROUTINE") && !kind.equals("EMERGENCY") && !kind.equals("BOTH")) {
                        throw new CledeException("Vehicle type must be ROUTINE, EMERGENCY, or BOTH.");
                    }
                    dispatcher.addVehicle(parts[1], parts[2],
                        kind.equals("ROUTINE") || kind.equals("BOTH"),
                        kind.equals("EMERGENCY") || kind.equals("BOTH"));
                    System.out.println("Vehicle added: " + parts[1] + " at " + parts[2]);
                    logCommand(line);
                    break;

                case "ADDPKG":
                    if (parts.length != 3 && parts.length != 5) {
                        throw new CledeException("Usage: ADDPKG <id> <destination> [<weight> <value>]");
                    }
                    int weight = parts.length == 5 ? Integer.parseInt(parts[3]) : 1;
                    int value = parts.length == 5 ? Integer.parseInt(parts[4]) : 1;
                    dispatcher.addPackage(parts[1], parts[2], weight, value);
                    System.out.println("Package added: " + parts[1] + " -> " + parts[2]);
                    logCommand(line);
                    break;

                case "LOAD": {
                    if (parts.length < 2) {
                        throw new CledeException("Usage: LOAD <capacity> [<packageId> ...]");
                    }
                    int capacity = Integer.parseInt(parts[1]);
                    String[] ids = Arrays.copyOfRange(parts, 2, parts.length);
                    showLoad(dispatcher.loadVan(capacity, ids), capacity);
                    logCommand(line);
                    break;
                }

                case "AVLDEMO": {
                    AvlDemo.run(Arrays.copyOfRange(parts, 1, parts.length));
                    logCommand(line);
                    break;
                }

                case "REQUESTS":
                    requireArguments(parts, 1);
                    showRequests();
                    logCommand(line);
                    break;

                case "VEHICLES":
                    requireArguments(parts, 1);
                    showVehicles();
                    logCommand(line);
                    break;

                case "ROUTE":
                    requireArguments(parts, 2);
                    showRoute(parts[1]);
                    logCommand(line);
                    break;

                case "MAP":
                    requireArguments(parts, 1);
                    dispatcher.getGraph().display();
                    logCommand(line);
                    break;

                case "AUDIT":
                    requireArguments(parts, 1);
                    showAuditLog();
                    logCommand(line);
                    break;

                case "EXIT":
                case "QUIT":
                    requireArguments(parts, 1);

                    logCommand(line);
                    running = false;
                    break;

                default:
                    throw new CledeException(
                        "Unknown command: " + command +
                        ". Type HELP to see available commands."
                    );
            }

        } catch (NumberFormatException e) {

            logError(
                "Invalid number format in command: " + line
            );

            System.out.println(
                "Error: Expected a valid integer."
            );

        } catch (RuntimeException e) {

            logError(
                "Command failed: " + line +
                " | Reason: " + e.getMessage()
            );

            System.out.println(
                "Error: " + e.getMessage()
            );
        }

        return running;
    }

    private void requireArguments(
            String[] parts,
            int expectedCount) {

        if (parts.length != expectedCount) {
            throw new CledeException(
                "Incorrect number of arguments. Type HELP for usage."
            );
        }
    }

    private void showHelp() {

        System.out.println("\nAvailable commands:");
        System.out.println("------------------------------------");
        System.out.println("Setup:");
        System.out.println("  ADDROAD <from> <to> <minutes>");
        System.out.println("  ADDVEHICLE <vehicleId> <location> <ROUTINE|EMERGENCY|BOTH>");
        System.out.println("  ADDPKG <packageId> <destination> [<weight> <value>]");
        System.out.println("  DELETEPKG <packageId>");
        System.out.println();
        System.out.println("Requests:");
        System.out.println("  ROUTINE <requestId> <packageId> <destination>");
        System.out.println("  EMERGENCY <requestId> <destination> <urgency 1-5>");
        System.out.println("  DISPATCH");
        System.out.println("  COMPLETE <requestId>");
        System.out.println("  CANCEL <requestId>");
        System.out.println();
        System.out.println("Inspection:");
        System.out.println("  REQUESTS");
        System.out.println("  VEHICLES");
        System.out.println("  ROUTE <requestId>");
        System.out.println("  MAP");
        System.out.println("  AUDIT");
        System.out.println();
        System.out.println("Bonus demonstrations:");
        System.out.println("  LOAD <capacity> [<packageId> ...]");
        System.out.println("  AVLDEMO [<n> ...]");
        System.out.println();
        System.out.println("Other:");
        System.out.println("  HELP");
        System.out.println("  EXIT (or QUIT)");
        System.out.println("------------------------------------");
    }

    private void showRequests() {

        List<Request> requests =
            dispatcher.getRegistry().getAllRequests();

        if (requests.isEmpty()) {
            System.out.println("No requests have been submitted.");
            return;
        }

        System.out.println("\nAll requests:");

        for (Request request : requests) {
            System.out.println(request);
        }
    }

    private void showVehicles() {

        List<Vehicle> vehicles =
            dispatcher.getVehicleList().getAllVehicles();

        if (vehicles.isEmpty()) {
            System.out.println("No vehicles are registered.");
            return;
        }

        System.out.println("\nVehicles:");

        for (Vehicle vehicle : vehicles) {
            System.out.println(vehicle);
        }
    }

    private void showRoute(String requestId) {

        RouteResult route =
            dispatcher.getRouteForRequest(requestId);

        System.out.println("\nRoute for request " + requestId + ":");
        System.out.println(route);
    }

    private void showAuditLog() {

        String[] entries =
            dispatcher.getAuditLog().toLinesOldestFirst();

        if (entries.length == 0) {
            System.out.println("Audit log is empty.");
            return;
        }

        System.out.println("\nAudit log:");

        for (String entry : entries) {
            System.out.println(entry);
        }
    }

    private void showLoad(PackageLoader.Result result, int capacity) {

        System.out.println("\nVan loading (capacity " + capacity + "):");

        if (result.getChosen().length == 0) {
            System.out.println("No package selected.");
        }

        for (Package pack : result.getChosen()) {
            System.out.println("  " + pack);
        }

        System.out.println("Total weight: " + result.getTotalWeight() + " / " + capacity);
        System.out.println("Total value: " + result.getTotalValue());
    }

    private void logCommand(String command) {

        dispatcher.getAuditLog().append(
            "Command accepted: " + command
        );
    }

    private void logError(String message) {

        dispatcher.getAuditLog().append(
            "ERROR: " + message
        );
    }
}
