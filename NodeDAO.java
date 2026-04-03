package database;

import graph.Node;
import graph.VisualNode;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NodeDAO {

    public void insertNode(Node node) {

        String query =
        "INSERT INTO nodes(name,type,location) VALUES(?,?,?)";

        try {

            Connection conn = DatabaseManager.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(query);

            ps.setString(1,node.getName());
            ps.setString(2,node.getType());
            ps.setString(3,node.getLocation());

            ps.executeUpdate();

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    public List<String> getAllNodes() {

        List<String> nodes = new ArrayList<>();

        try {

            Connection conn = DatabaseManager.getConnection();

            String query = "SELECT node_id,name FROM nodes";

            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {

                nodes.add(rs.getInt("node_id") + "-" + rs.getString("name"));
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return nodes;
    }
    public String getAllNodesFormatted() {

        StringBuilder result = new StringBuilder();

        try {
            Connection conn = DatabaseManager.getConnection();

            String query = "SELECT * FROM nodes";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                result.append(rs.getString("name"))
                      .append(" (")
                      .append(rs.getString("type"))
                      .append(") - ")
                      .append(rs.getString("location"))
                      .append("\n");
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }
 // NodeDAO
    public List<VisualNode> getVisualNodes() {
        List<VisualNode> list = new ArrayList<>();

        try {

            Connection conn = DatabaseManager.getConnection();

            String q = "SELECT node_id,name FROM nodes";
            PreparedStatement ps = conn.prepareStatement(q);
            ResultSet rs = ps.executeQuery();

            int x = 100;
            int y = 100;

            while(rs.next()) {
                list.add(new VisualNode(
                        rs.getInt("node_id"),
                        rs.getString("name"),
                        x,y
                ));
                x += 150;
            }

        } catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }
}