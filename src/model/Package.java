package src.model;

import src.IdUtil;

public class Package {
    private String id, destination;
    private int weight, value;

    public Package(String id, String destination, int weight, int value) {
        this.id = id;
        this.destination = destination;
        this.weight = weight;
        this.value = value;
    }

    public String getId() { return id;  }
    public String getDestination() { return destination; }
    public int getWeight() { return weight; }
    public int getValue() { return value; }

    public int getNumericId() {
        return IdUtil.numericPart(id, 'P', "package");
    }

    @Override
    public String toString() {
        return id + " -> " + destination + " (Weight: " + weight + ", Value: " + value + ")";
    }
}
