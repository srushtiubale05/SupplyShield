package graph;

public class Edge {

    private int source;
    private int destination;
    private double cost;
    private int time;

    public Edge(int source, int destination, double cost, int time) {
        this.source = source;
        this.destination = destination;
        this.cost = cost;
        this.time = time;
    }

    public int getSource() { return source; }
    public int getDestination() { return destination; }
    public double getCost() { return cost; }
    public int getTime() { return time; }
}