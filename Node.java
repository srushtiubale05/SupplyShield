package graph;

public class Node {

    private int id;
    private String name;
    private String type;
    private String location;

    public Node(int id, String name, String type, String location) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.location = location;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getLocation() { return location; }

    @Override
    public String toString() {
        return name + " (" + type + ")";
    }
}