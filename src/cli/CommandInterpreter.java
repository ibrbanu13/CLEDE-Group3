package src.cli;

import java.util.List;
import java.util.Scanner;
import src.CledeException;
import src.dispatch.Dispatcher;
import src.graph.RouteResult;
import src.model.Request;
import src.model.Vehicle;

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
        System.out.println("HELP");
        System.out.println("ROUTINE <requestId> <packageId> <destination>");
        System.out.println("EMERGENCY <requestId> <destination> <urgency 1-5>");
        System.out.println("DISPATCH");
        System.out.println("COMPLETE <requestId>");
        System.out.println("CANCEL <requestId>");
        System.out.println("DELETEPKG <packageId>");
        System.out.println("REQUESTS");
        System.out.println("VEHICLES");
        System.out.println("ROUTE <requestId>");
        System.out.println("MAP");
        System.out.println("AUDIT");
        System.out.println("EXIT");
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
