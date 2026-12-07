package src.model;

import src.CledeException;

public class Request {
    private String id, packageId, destination, assignedVehicleId;
    private int arrivalNumber, urgencyLevel;
    private RequestType type;
    private RequestState state;

    public Request(String id, String packageId, String destination, int arrivalNumber, int urgencyLevel, RequestType type) {
        this.id = id;
        this.packageId = packageId;
        this.destination = destination;
        this.assignedVehicleId = null;
        this.arrivalNumber = arrivalNumber;
        this.urgencyLevel = urgencyLevel;
        this.type = type;
        this.state = RequestState.PENDING;
    }

    public String getId() { return id; }
    public String getPackageId() { return packageId; }
    public String getDestination() { return destination; }
    public String getAssignedVehicleId() { return assignedVehicleId; }
    public int getArrivalNumber() { return arrivalNumber; }
    public int getUrgencyLevel() { return urgencyLevel; }
    public RequestType getType() { return type; }
    public RequestState getState() { return state; }

    public void markAssigned(String vehicleId) {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new CledeException("Vehicle ID cannot be null or empty when marking request " + id + " as assigned.");
        }

        if (this.state != RequestState.PENDING) {
            throw new CledeException("Request " + id + " cannot be assigned from state " + this.state + ". It must be in PENDING state to be assigned.");
        }

        this.assignedVehicleId = vehicleId;
        this.state = RequestState.ASSIGNED;
    }

    public void markCompleted() {
        if (this.state != RequestState.ASSIGNED){
            throw new CledeException("Request " + id + " cannot be completed from state " + this.state + ". It must be in ASSIGNED state to be completed.");
        }
        this.state = RequestState.COMPLETED;
    }

    public void markCancelled() {
        if (this.state != RequestState.PENDING) {
            throw new CledeException("Request " + id + " cannot be cancelled from state " + this.state + ". It must be in PENDING state to be cancelled.");
        }
        this.state = RequestState.CANCELLED;
        // this.assignedVehicleId = null; -> pending already has it as null broski
    }

    @Override
    public String toString() {
        return "Request " + id + " for package " + packageId + " to " + destination + " (Arrival: " + arrivalNumber + ", Urgency: " + urgencyLevel + ", Type: " + type + ", State: " + state + ", Assigned Vehicle: " + (assignedVehicleId != null ? assignedVehicleId : "None") + ")";
    }
}