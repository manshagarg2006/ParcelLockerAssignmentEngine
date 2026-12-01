package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Locker;
import model.LockerSize;
import model.LockerStatus;

public class LockerDAO {


    // Add a new locker to database
    public boolean addLocker(Locker locker) throws SQLException {

        String sql = "INSERT INTO lockers "
                   + "(locker_id, locker_size, status) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, locker.getLockerId());
            ps.setString(2, locker.getSize().name());
            ps.setString(3, locker.getStatus().name());

            return ps.executeUpdate() > 0;
        }
    }

    // Get all lockers from database
    public List<Locker> getAllLockers() throws SQLException {

        List<Locker> lockerList = new ArrayList<>();

        String sql = "SELECT * FROM lockers";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String lockerId = rs.getString("locker_id");

                LockerSize size = LockerSize.valueOf(
                        rs.getString("locker_size"));

                LockerStatus status = LockerStatus.valueOf(
                        rs.getString("status"));

                Locker locker = new Locker(lockerId, size);

                if (status == LockerStatus.OCCUPIED) {
                    String parcelId = null;

                    // Find parcel assigned to this locker
                    String parcelSql =
                            "SELECT parcel_id FROM parcels "
                          + "WHERE assigned_locker_id = ?";

                    try (PreparedStatement parcelPs =
                            con.prepareStatement(parcelSql)) {

                        parcelPs.setString(1, lockerId);

                        try (ResultSet parcelRs =
                                parcelPs.executeQuery()) {

                            if (parcelRs.next()) {
                                parcelId = parcelRs.getString("parcel_id");
                            }
                        }
                    }

                    if (parcelId != null) {
                    	locker.restoreAssignment(parcelId);                    }
                }

                lockerList.add(locker);
            }
        }

        return lockerList;
    }

    // Find locker using locker ID
    public Locker getLockerById(String lockerId)
            throws SQLException {

        String sql = "SELECT * FROM lockers WHERE locker_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, lockerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Locker locker = new Locker(
                            rs.getString("locker_id"),
                            LockerSize.valueOf(
                                rs.getString("locker_size"))
                    );

                    if (LockerStatus.valueOf(
                            rs.getString("status"))
                            == LockerStatus.OCCUPIED) {

                        String parcelId = null;

                        String parcelSql =
                                "SELECT parcel_id FROM parcels "
                              + "WHERE assigned_locker_id = ?";

                        try (PreparedStatement parcelPs =
                                con.prepareStatement(parcelSql)) {

                            parcelPs.setString(1, lockerId);

                            try (ResultSet parcelRs =
                                    parcelPs.executeQuery()) {

                                if (parcelRs.next()) {
                                    parcelId =
                                        parcelRs.getString("parcel_id");
                                }
                            }
                        }

                        if (parcelId != null) {
                        	locker.restoreAssignment(parcelId);                        }
                    }

                    return locker;
                }
            }
        }

        return null;
    }

    // Update locker availability
    public boolean updateLockerStatus(
            String lockerId, LockerStatus status)
            throws SQLException {

        String sql = "UPDATE lockers SET status = ? "
                   + "WHERE locker_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, lockerId);

            return ps.executeUpdate() > 0;
        }
    }
}


