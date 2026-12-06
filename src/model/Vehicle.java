package src.model;

public class Vehicle {
    private String id, location;
    private boolean canRoutine, canEmergency;
    private VehicleState state;

    public Vehicle(String id, String location, boolean canRoutine, boolean canEmergency) {
        this.id = id;
        this.location = location;
        this.canRoutine = canRoutine;
        this.canEmergency = canEmergency;
        this.state = VehicleState.AVAILABLE;
    }

    public String getId() { return id; }
    public String getLocation() { return location; }
    public boolean canRoutine() { return canRoutine; }
    public boolean canEmergency() { return canEmergency; }
    public VehicleState getState() { return state; }
}
