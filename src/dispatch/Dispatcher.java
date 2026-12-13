
package src.dispatch;

import java.util.List;
import src.CledeException;
import src.IdUtil;
import src.algo.Dijkstra;
import src.algo.PackageLoader;
import src.graph.CampusGraph;
import src.graph.RouteResult;
import src.model.Package;
import src.model.Request;
import src.model.RequestState;
import src.model.RequestType;
import src.model.Vehicle;
import src.model.VehicleState;
import src.structures.AuditLog;
import src.structures.EmergencyHeap;
import src.structures.PackageBST;
import src.structures.RequestQueue;
import src.structures.VehicleList;

public class Dispatcher {

    private final RequestRegistry registry;
    private final RequestQueue routineQueue;
    private final EmergencyHeap emergencyHeap;
    private final VehicleList vehicleList;
    private final PackageBST packageBST;
    private final CampusGraph graph;
    private final Dijkstra dijkstra;
    private final AuditLog auditLog;

    public Dispatcher(
            RequestRegistry registry,
            RequestQueue routineQueue,
            EmergencyHeap emergencyHeap,
            VehicleList vehicleList,
            PackageBST packageBST,
            CampusGraph graph,
            AuditLog auditLog) {

        if (registry == null || routineQueue == null ||
            emergencyHeap == null || vehicleList == null ||
            packageBST == null || graph == null || auditLog == null) {

            throw new CledeException(
                "Dispatcher dependencies cannot be null."
            );
        }

        this.registry = registry;
        this.routineQueue = routineQueue;
        this.emergencyHeap = emergencyHeap;
        this.vehicleList = vehicleList;
        this.packageBST = packageBST;
        this.graph = graph;
        this.auditLog = auditLog;

        this.dijkstra = new Dijkstra(graph);
    }

    public Request submitRoutineRequest(
            String requestId,
            String packageId,
            String destination) {

        if (graph.getVertexIndex(destination) == -1) {
            throw new CledeException("Unknown destination: " + destination);
        }

        if (!packageExists(packageId)) {
            throw new CledeException("Package not found: " + packageId);
        }

        Request request = registry.submitRoutine(requestId, packageId, destination);
        routineQueue.enqueue(request);
        auditLog.append("Routine request " + requestId + " submitted.");
        return request;
    }

    public Request submitEmergencyRequest(
            String requestId,
            String destination,
            int urgencyLevel) {

        if (graph.getVertexIndex(destination) == -1) {
            throw new CledeException("Unknown destination: " + destination);
        }

        Request request = registry.submitEmergency(requestId, destination, urgencyLevel);
        emergencyHeap.insert(request);
        auditLog.append(
            "Emergency request " + requestId +
            " submitted with urgency " + urgencyLevel + "."
        );
        return request;
    }

    private boolean packageExists(String packageId) {
        if (packageId == null) {
            return false;
        }

        int numericId;
        try {
            numericId = IdUtil.numericPart(packageId, 'P', "package");
        } catch (CledeException e) {
            return false;
        }

        Package found = packageBST.find(numericId);
        return found != null && found.getId().equals(packageId);
    }

    public void deletePackage(String packageId) {
        if (!packageExists(packageId)) {
            throw new CledeException("Package not found: " + packageId);
        }
        if (registry.isPackageReferenced(packageId)) {
            throw new CledeException(
                "Cannot delete " + packageId + ": referenced by a pending or assigned request.");
        }
        packageBST.delete(IdUtil.numericPart(packageId, 'P', "package"));
        auditLog.append("Package " + packageId + " deleted.");
    }

    public PackageLoader.Result loadVan(int capacity, String[] packageIds) {
        Package[] items;

        if (packageIds.length == 0) {
            items = packageBST.toArray();
        } else {
            items = new Package[packageIds.length];
            for (int i = 0; i < packageIds.length; i++) {
                String id = packageIds[i];
                if (!packageExists(id)) {
                    throw new CledeException("Package not found: " + id);
                }
                for (int j = 0; j < i; j++) {
                    if (packageIds[j].equals(id)) {
                        throw new CledeException("Package listed twice: " + id);
                    }
                }
                items[i] = packageBST.find(IdUtil.numericPart(id, 'P', "package"));
            }
        }

        PackageLoader.Result result = PackageLoader.load(items, capacity);

        StringBuilder chosen = new StringBuilder();
        for (Package p : result.getChosen()) {
            if (chosen.length() > 0) chosen.append(", ");
            chosen.append(p.getId());
        }
        auditLog.append(
            "Van loaded: capacity " + capacity +
            ", value " + result.getTotalValue() +
            ", weight " + result.getTotalWeight() +
            ", packages [" + chosen + "].");

        return result;
    }

    private VehicleChoice findBestVehicle(Request request) {

        VehicleChoice bestChoice = null;

        List<Vehicle> vehicles = vehicleList.getAllVehicles();

        for (Vehicle vehicle : vehicles) {

            if (vehicle.getState() != VehicleState.AVAILABLE) {
                continue;
            }

            if (!vehicle.canDo(request.getType())) {
                continue;
            }

            RouteResult route = dijkstra.findShortestPath(
                vehicle.getLocation(),
                request.getDestination()
            );

            if (!route.isReachable()) {
                continue;
            }

            int cost = route.getTotalCost();

            if (bestChoice == null ||
                cost < bestChoice.route.getTotalCost() ||
                (cost == bestChoice.route.getTotalCost() &&
                 vehicle.getNumericId() < bestChoice.vehicle.getNumericId())) {

                bestChoice = new VehicleChoice(vehicle, route);
            }
        }

        return bestChoice;
    }

    public Request dispatchNext() {

        for (Request request : emergencyHeap.getOrderedRequests()) {

            VehicleChoice choice = findBestVehicle(request);

            if (choice != null) {

                emergencyHeap.removeById(request.getId());

                assignRequest(request, choice);

                return request;
            }
        }

        for (Request request : routineQueue) {

            VehicleChoice choice = findBestVehicle(request);

            if (choice != null) {

                routineQueue.removeById(request.getId());

                assignRequest(request, choice);

                return request;
            }
        }

        auditLog.append(
            "Dispatch attempted, but no pending request could be serviced."
        );

        return null;
    }

    private void assignRequest(
            Request request,
            VehicleChoice choice) {

        choice.vehicle.markBusy();

        request.markAssigned(choice.vehicle.getId());

        auditLog.append(
            "Request " + request.getId() +
            " assigned to vehicle " + choice.vehicle.getId() +
            ". Route: " + choice.route.getPath() +
            ", cost: " + choice.route.getTotalCost() + "."
        );
    }

    public void completeRequest(String requestId) {

        Request request = requireRequest(requestId);

        if (request.getState() != RequestState.ASSIGNED) {
            throw new CledeException(
                "Request " + requestId +
                " is not currently assigned."
            );
        }

        Vehicle vehicle = vehicleList.findVehicleById(
            request.getAssignedVehicleId()
        );

        if (vehicle == null) {
            throw new CledeException(
                "Assigned vehicle not found: " +
                request.getAssignedVehicleId()
            );
        }

        if (vehicle.getState() != VehicleState.BUSY) {
            throw new CledeException(
                "Assigned vehicle is not busy: " + vehicle.getId()
            );
        }

        vehicle.moveTo(request.getDestination());

        request.markCompleted();

        vehicle.markAvailable();

        auditLog.append(
            "Request " + requestId +
            " completed by vehicle " + vehicle.getId() +
            ". Vehicle is now at " + vehicle.getLocation() + "."
        );
    }

    // Cancel a pending request.
    public void cancelRequest(String requestId) {

        Request request = requireRequest(requestId);

        if (request.getState() != RequestState.PENDING) {
            throw new CledeException(
                "Only pending requests can be cancelled."
            );
        }

        boolean removed;

        if (request.getType() == RequestType.ROUTINE) {
            removed = routineQueue.removeById(requestId);
        } else {
            removed = emergencyHeap.removeById(requestId);
        }

        if (!removed) {
            throw new CledeException(
                "Request " + requestId +
                " was not found in its pending structure."
            );
        }

        request.markCancelled();

        auditLog.append(
            "Request " + requestId + " cancelled."
        );
    }

    public RouteResult getRouteForRequest(String requestId) {

        Request request = requireRequest(requestId);

        if (request.getState() != RequestState.ASSIGNED) {
            throw new CledeException(
                "Request must be assigned to view its route."
            );
        }

        Vehicle vehicle = vehicleList.findVehicleById(
            request.getAssignedVehicleId()
        );

        if (vehicle == null) {
            throw new CledeException(
                "Assigned vehicle not found."
            );
        }

        return dijkstra.findShortestPath(
            vehicle.getLocation(),
            request.getDestination()
        );
    }

    private Request requireRequest(String requestId) {

        if (requestId == null || requestId.isBlank()) {
            throw new CledeException(
                "Request ID cannot be null or empty."
            );
        }

        Request request = registry.findById(requestId);

        if (request == null) {
            throw new CledeException(
                "Request not found: " + requestId
            );
        }

        return request;
    }

    
    public void addRoad(String from, String to, int minutes) {

        if (minutes < 0) {
            throw new CledeException("Road travel time cannot be negative.");
        }

        if (graph.getVertexIndex(from) == -1) {
            graph.addVertex(from);
        }

        if (graph.getVertexIndex(to) == -1) {
            graph.addVertex(to);
        }

        graph.addRoad(from, to, minutes);

        auditLog.append(
            "Road " + from + "-" + to +
            " added, travel time " + minutes + "."
        );
    }


    public void addVehicle(String id, String location, boolean canRoutine, boolean canEmergency) {
        IdUtil.numericPart(id, 'V', "vehicle");

        if (graph.getVertexIndex(location) == -1) {
            throw new CledeException("Unknown location: " + location);
        }

        vehicleList.addVehicle(new Vehicle(id, location, canRoutine, canEmergency));
        auditLog.append("Vehicle " + id + " added at " + location + ".");
    }

    
    public void addPackage(String id, String destination, int weight, int value) {
        IdUtil.numericPart(id, 'P', "package");

        if (weight < 0) {
            throw new CledeException("Package weight must be nonnegative.");
        }

        if (value < 0) {
            throw new CledeException("Package value must be nonnegative.");
        }

        packageBST.insert(new Package(id, destination, weight, value));

        auditLog.append(
            "Package " + id + " added, destination " + destination + "."
        );
    }


    public RequestRegistry getRegistry() {
        return registry;
    }

    public VehicleList getVehicleList() {
        return vehicleList;
    }

    public PackageBST getPackageBST() {
        return packageBST;
    }

    public CampusGraph getGraph() {
        return graph;
    }

    public AuditLog getAuditLog() {
        return auditLog;
    }

    private static class VehicleChoice {

        private final Vehicle vehicle;
        private final RouteResult route;

        private VehicleChoice(
                Vehicle vehicle,
                RouteResult route) {

            this.vehicle = vehicle;
            this.route = route;
        }
    }
}
