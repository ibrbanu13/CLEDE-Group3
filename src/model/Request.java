package src.model;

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
}
