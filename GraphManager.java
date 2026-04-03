package graph;

import java.util.*;

public class GraphManager {

    private Map<Integer, Node> nodes = new HashMap<>();
    private Map<Integer, List<Edge>> adjacencyList = new HashMap<>();

    public void addNode(Node node) {

        nodes.put(node.getId(), node);
        adjacencyList.putIfAbsent(node.getId(), new ArrayList<>());
    }

    public void addEdge(Edge edge) {

        adjacencyList
                .get(edge.getSource())
                .add(edge);
    }

    public Collection<Node> getAllNodes() {
        return nodes.values();
    }

    public List<Edge> getEdges(int nodeId) {
        return adjacencyList.get(nodeId);
    }
}