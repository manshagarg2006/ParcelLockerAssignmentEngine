
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {

    // Retrieve all assignment records
    public List<String> getAllAssignments() throws SQLException {

        List<String> assignments = new ArrayList<>();

        String sql = "SELECT a.assignment_id, a.parcel_id, "
                   + "a.locker_id, a.assigned_at, "
                   + "p.recipient_name "
                   + "FROM assignments a "
                   + "JOIN parcels p ON a.parcel_id = p.parcel_id "
                   + "ORDER BY a.assigned_at DESC";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String record =
                        "Assignment ID: " + rs.getInt("assignment_id")
                        + " | Parcel ID: " + rs.getString("parcel_id")
                        + " | Recipient: " + rs.getString("recipient_name")
                        + " | Locker ID: " + rs.getString("locker_id")
                        + " | Assigned At: " + rs.getTimestamp("assigned_at");

                assignments.add(record);
            }
        }

        return assignments;
    }

    // Display assignment history
    public void displayAssignments() throws SQLException {

        List<String> assignments = getAllAssignments();

        System.out.println("\n===== ASSIGNMENT HISTORY =====");

        if (assignments.isEmpty()) {
            System.out.println("No assignment records found!");
            return;
        }

        assignments.forEach(System.out::println);
    }
}
