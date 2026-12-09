package src.structures;

import java.util.ArrayList;
import java.util.List;
import src.CledeException;
import src.model.Vehicle;
import src.model.VehicleState;

public class VehicleList {
    private static class VehicleNode {
        Vehicle vehicle;
        VehicleNode next; // newer vehicle
        VehicleNode prev; // older vehicle

        VehicleNode(Vehicle vehicle) {
            this.vehicle = vehicle;
            this.next = null;
            this.prev = null;
        }
    }

    private VehicleNode head;
    private VehicleNode tail;
    private int size;

    public VehicleList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    // getters
    public int getSize() { return size; }

    public void addVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new CledeException("Cannot insert null vehicle into the list.");
        }
        if (vehicle.getId() == null || vehicle.getId().isBlank()) throw new CledeException("Vehicle ID must not be blank.");

        if(findVehicleById(vehicle.getId()) != null) {
            throw new CledeException("Vehicle with ID " + vehicle.getId() + " already exists.");
        }

        VehicleNode newNode = new VehicleNode(vehicle);
        if (head == null ) { // list is empty
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
    }

    public Vehicle findVehicleById(String id) {
        VehicleNode current = head;

        while (current != null){
            if (current.vehicle.getId().equals(id)) { return current.vehicle; }
            current = current.next;
        }

        return null;
    }

    public void updateVehicleStatus(String id, VehicleState state) {
        if (state == null) {
            throw new CledeException("Vehicle status cannot be null.");
        }

        Vehicle vehicleToUpdate = findVehicleById(id);
        if (vehicleToUpdate == null) {
            throw new CledeException("Vehicle not found: " + id);
        }

        vehicleToUpdate.setState(state);
    }

    public void removeVehicle(String id) {
        VehicleNode current = head;

        // find what node to remove
        while (current != null && !current.vehicle.getId().equals(id)) {
            current = current.next;
        }

        // could you find it though?
        if(current == null) { throw new CledeException("Vehicle not found: " + id); }

        if (current.vehicle.getState() == VehicleState.BUSY) {
            throw new CledeException("Cannot delete busy vehicle: " + id);
        }

        // is current head?
        if (current.prev != null) { current.prev.next = current.next; } 
        else { head = current.next; }

        // is current tail?
        if (current.next != null) { current.next.prev = current.prev; } 
        else { tail = current.prev; }       

        // detach the removed node
        current.prev = null;
        current.next = null;

        size--;
    }

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> out = new ArrayList<>(size);
        for (VehicleNode current = head; current != null; current = current.next) out.add(current.vehicle);
        return out;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}