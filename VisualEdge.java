// graph/VisualEdge.java
package graph;

public class VisualEdge {
    public int sourceId;
    public int destId;
    public double cost;
    public int time;

    public VisualEdge(int s, int d, double c, int t) {
        sourceId = s;
        destId = d;
        cost = c;
        time = t;
    }
}