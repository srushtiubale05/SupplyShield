package database;

import java.util.*;
import java.sql.*;
import java.util.ArrayList;

import graph.VisualEdge;

public class EdgeDAO {

    public void insertEdge(int source, int destination, double cost, int time) {

        try {

            Connection conn = DatabaseManager.getConnection();

            String query =
            "INSERT INTO edges(source_id,destination_id,cost,time) VALUES(?,?,?,?)";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, source);
            ps.setInt(2, destination);
            ps.setDouble(3, cost);
            ps.setInt(4, time);

            ps.executeUpdate();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    /* -------- THIS METHOD WAS MISSING -------- */

    public String getAllEdgesFormatted() {

        StringBuilder result = new StringBuilder();

        try {

            Connection conn = DatabaseManager.getConnection();

            String query = "SELECT * FROM edges";

            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {

                result.append(rs.getInt("source_id"))
                      .append(" → ")
                      .append(rs.getInt("destination_id"))
                      .append(" | Cost: ")
                      .append(rs.getDouble("cost"))
                      .append(" | Time: ")
                      .append(rs.getInt("time"))
                      .append("\n");
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }
 // EdgeDAO
    public List<VisualEdge> getVisualEdges() {

        List<VisualEdge> list = new ArrayList<>();

        try {

            Connection conn = DatabaseManager.getConnection();

            String q = "SELECT * FROM edges";
            PreparedStatement ps = conn.prepareStatement(q);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {

                list.add(new VisualEdge(
                    rs.getInt("source_id"),
                    rs.getInt("destination_id"),
                    rs.getDouble("cost"),
                    rs.getInt("time")
                ));
            }

        } catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }
}