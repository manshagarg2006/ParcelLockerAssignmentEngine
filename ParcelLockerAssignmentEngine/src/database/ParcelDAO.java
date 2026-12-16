
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.LockerSize;


import model.Parcel;
import model.ParcelStatus;

public class ParcelDAO {

    // Register a new parcel
    public boolean registerParcel(Parcel parcel) throws SQLException {

        String sql = "INSERT INTO parcels "
                + "(parcel_id, recipient_name, recipient_phone, "
                + "parcel_size, arrival_time, collection_deadline, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, parcel.getParcelId());
            ps.setString(2, parcel.getRecipientName());
            ps.setString(3, parcel.getRecipientPhone());
            ps.setString(4, parcel.getSize().name());

            ps.setTimestamp(5,
                    Timestamp.valueOf(parcel.getArrivalTime()));

            ps.setTimestamp(6,
                    Timestamp.valueOf(parcel.getCollectionDeadline()));

            ps.setString(7, parcel.getStatus().name());

            return ps.executeUpdate() > 0;
        }
    }

    // Assign a locker to a parcel
    public boolean assignParcel(String parcelId,
                                 String lockerId,
                                 String pickupCode) throws SQLException {

        String updateParcel =
                "UPDATE parcels SET assigned_locker_id = ?, "
              + "pickup_code = ?, status = 'ASSIGNED' "
              + "WHERE parcel_id = ? AND status = 'WAITING'";

        String updateLocker =
                "UPDATE lockers SET status = 'OCCUPIED' "
              + "WHERE locker_id = ? AND status = 'AVAILABLE'";

        String insertAssignment =
                "INSERT INTO assignments (parcel_id, locker_id) "
              + "VALUES (?, ?)";

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Reserve available locker
                try (PreparedStatement ps =
                        con.prepareStatement(updateLocker)) {

                    ps.setString(1, lockerId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Assign parcel
                try (PreparedStatement ps =
                        con.prepareStatement(updateParcel)) {

                    ps.setString(1, lockerId);
                    ps.setString(2, pickupCode);
                    ps.setString(3, parcelId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Record assignment
                try (PreparedStatement ps =
                        con.prepareStatement(insertAssignment)) {

                    ps.setString(1, parcelId);
                    ps.setString(2, lockerId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Collect parcel and release locker
    public boolean collectParcel(String parcelId,
                                 String pickupCode) throws SQLException {

        String updateParcel =
                "UPDATE parcels SET status = 'COLLECTED', "
              + "pickup_code = NULL "
              + "WHERE parcel_id = ? AND pickup_code = ? "
              + "AND status = 'ASSIGNED'";

        String updateLocker =
                "UPDATE lockers SET status = 'AVAILABLE' "
              + "WHERE locker_id = ? AND status = 'OCCUPIED'";

        String insertCollection =
                "INSERT INTO collections (parcel_id, locker_id) "
              + "VALUES (?, ?)";

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String lockerId;

                // Verify pickup code and get locker ID
                String findParcel =
                        "SELECT assigned_locker_id FROM parcels "
                      + "WHERE parcel_id = ? AND pickup_code = ? "
                      + "AND status = 'ASSIGNED' FOR UPDATE";

                try (PreparedStatement ps =
                        con.prepareStatement(findParcel)) {

                    ps.setString(1, parcelId);
                    ps.setString(2, pickupCode);

                    try (java.sql.ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        lockerId = rs.getString("assigned_locker_id");
                    }
                }

                // Mark parcel collected
                try (PreparedStatement ps =
                        con.prepareStatement(updateParcel)) {

                    ps.setString(1, parcelId);
                    ps.setString(2, pickupCode);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Release locker
                try (PreparedStatement ps =
                        con.prepareStatement(updateLocker)) {

                    ps.setString(1, lockerId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Record collection
                try (PreparedStatement ps =
                        con.prepareStatement(insertCollection)) {

                    ps.setString(1, parcelId);
                    ps.setString(2, lockerId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Retrieve all parcels from database
    public List<Parcel> getAllParcels() throws SQLException {

        List<Parcel> parcelList = new ArrayList<>();

        String sql = "SELECT * FROM parcels";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp arrival =
                        rs.getTimestamp("arrival_time");

                Timestamp deadline =
                        rs.getTimestamp("collection_deadline");

                Parcel parcel = new Parcel(
                        rs.getString("parcel_id"),
                        rs.getString("recipient_name"),
                        rs.getString("recipient_phone"),
                        LockerSize.valueOf(rs.getString("parcel_size")),
                        arrival.toLocalDateTime(),
                        deadline.toLocalDateTime(),
                        ParcelStatus.valueOf(rs.getString("status")),
                        rs.getString("assigned_locker_id"),
                        rs.getString("pickup_code")
                );

                parcelList.add(parcel);
            }
        }

        return parcelList;
    }

}
