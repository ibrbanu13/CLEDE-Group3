package src;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import src.cli.CommandInterpreter;
import src.dispatch.Dispatcher;
import src.dispatch.RequestRegistry;
import src.graph.CampusGraph;
import src.structures.AuditLog;
import src.structures.EmergencyHeap;
import src.structures.PackageAVL;
import src.structures.RequestQueue;
import src.structures.VehicleList;

public class Main {

    public static void main(String[] args) {
        Dispatcher dispatcher = new Dispatcher(
            new RequestRegistry(),
            new RequestQueue(),
            new EmergencyHeap(),
            new VehicleList(),
            new PackageAVL(),
            new CampusGraph(),
            new AuditLog());

        CommandInterpreter interpreter = new CommandInterpreter(dispatcher);

        if (args.length > 0) {
            runScript(interpreter, args[0]);
        } else {
            interpreter.run();
        }
    }

    private static void runScript(CommandInterpreter interpreter, String path) {
        try (BufferedReader in = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;   // blank lines and comments
                System.out.println("CLEDE> " + line);
                if (!interpreter.executeCommand(line)) break;           // EXIT or QUIT
            }
        } catch (IOException e) {
            System.out.println("Could not read " + path + ": " + e.getMessage());
        }
    }
}