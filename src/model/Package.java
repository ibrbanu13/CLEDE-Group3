package src.model;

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

    @Override
    public String toString() {
        return id + " -> " + destination + " (Weight: " + weight + ", Value: " + value + ")";
    }
}
