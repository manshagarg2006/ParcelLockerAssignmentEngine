
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CollectionDAO {

    // Retrieve all collection records
    public List<String> getAllCollections() throws SQLException {

        List<String> collections = new ArrayList<>();

        String sql = "SELECT c.collection_id, c.parcel_id, "
                   + "c.locker_id, c.pickup_time, "
                   + "p.recipient_name "
                   + "FROM collections c "
                   + "JOIN parcels p ON c.parcel_id = p.parcel_id "
                   + "ORDER BY c.pickup_time DESC";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String record =
                        "Collection ID: " + rs.getInt("collection_id")
                        + " | Parcel ID: " + rs.getString("parcel_id")
                        + " | Recipient: " + rs.getString("recipient_name")
                        + " | Locker ID: " + rs.getString("locker_id")
                        + " | Pickup Time: " + rs.getTimestamp("pickup_time");

                collections.add(record);
            }
        }

        return collections;
    }

    // Display collection history
    public void displayCollections() throws SQLException {

        List<String> collections = getAllCollections();

        System.out.println("\n===== COLLECTION HISTORY =====");

        if (collections.isEmpty()) {
            System.out.println("No collection records found!");
            return;
        }

        collections.forEach(System.out::println);
    }
}
