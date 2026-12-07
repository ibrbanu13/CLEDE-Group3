package src.structures;

import src.model.Vehicle;

class VehicleNode { // no public because only VehicleList needs access to this class
    public Vehicle vehicle;
    public VehicleNode next; // newer vehicle
    public VehicleNode prev; // older vehicle

    // constructor
    public VehicleNode(Vehicle vehicle) {
        this.vehicle = vehicle;
        this.next = null;
        this.prev = null;
    }
}