package src.model;

import src.CledeException;
import src.IdUtil;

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
    public VehicleState getState() { return state; }

    public boolean canRoutine() { return canRoutine; }
    public boolean canEmergency() { return canEmergency; }
    public boolean canDo(RequestType type) {
        return switch (type) {
            case ROUTINE -> canRoutine;
            case EMERGENCY -> canEmergency;
            default -> false;
        };
    }

    public void setState (VehicleState state) {
        switch (state) {
            case AVAILABLE -> this.markAvailable();
            case BUSY -> this.markBusy();
            default -> throw new CledeException("Invalid vehicle status: " + state);
        }
    }
    public void markBusy() {
        if (this.state != VehicleState.AVAILABLE) {
            throw new CledeException("Vehicle " + id + " cannot be marked as busy from state " + this.state + ". It must be in AVAILABLE state to be marked as busy.");
        }
        this.state = VehicleState.BUSY;
    }
    public void markAvailable() {
        if (this.state != VehicleState.BUSY) {
            throw new CledeException("Vehicle " + id + " cannot be marked as available from state " + this.state + ". It must be in BUSY state to be marked as available.");
        }
        this.state = VehicleState.AVAILABLE;
    }

    public void moveTo(String newLocation){
        if(this.state != VehicleState.BUSY){  
            throw new CledeException("Vehicle " + id + " cannot change location while in state " + this.state + ". It must be in BUSY state to be moved.");
        }
        if (newLocation == null || newLocation.trim().isEmpty()) {
            throw new CledeException("Location cannot be null or empty when moving vehicle " + id + ".");
        }
        this.location = newLocation;
    }

    public int getNumericId() {
        return IdUtil.numericPart(id, 'V', "vehicle");
    }

    @Override
    public String toString() {
        return id + " at " + location + " (Routine: " + canRoutine + ", Emergency: " + canEmergency + ", State: " + state + ")";
    }
}