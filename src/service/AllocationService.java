
package service;

import java.security.SecureRandom;
import java.util.Comparator;
import java.util.List;
import java.sql.SQLException;

import model.Locker;
import model.Parcel;
import model.ParcelStatus;

import database.ParcelDAO;

public class AllocationService {

    private LockerManager lockerManager;
    private ParcelManager parcelManager;

    private SecureRandom random;
    private ParcelDAO parcelDAO;

    // Constructor
    public AllocationService(LockerManager lockerManager,
                             ParcelManager parcelManager) {

        this.lockerManager = lockerManager;
        this.parcelManager = parcelManager;

        this.random = new SecureRandom();
        this.parcelDAO = new ParcelDAO();
    }

    // Allocate locker to a parcel
    public synchronized boolean allocateParcel(String parcelId) {

        synchronized (lockerManager) {

            Parcel parcel = parcelManager.getParcel(parcelId);

            if (parcel == null) {
                System.out.println("Parcel not found!");
                return false;
            }

            if (parcel.getStatus() != ParcelStatus.WAITING) {
                System.out.println("Parcel is not waiting for allocation!");
                return false;
            }

            // Get available lockers
            List<Locker> availableLockers =
                    lockerManager.getAvailableLockers();

            // Find suitable lockers and select best fit
            Locker selectedLocker = availableLockers.stream()
                    .filter(locker ->
                        locker.getSize().canFit(parcel.getSize()))
                    .min(Comparator
                        .comparingInt((Locker locker) ->
                            locker.getSize().getCapacity())
                        .thenComparing(Locker::getLockerId))
                    .orElse(null);

            // Check if suitable locker exists
            if (selectedLocker == null) {
                System.out.println(
                    "No suitable locker available for parcel: "
                    + parcelId);
                return false;
            }

            // Generate unique pickup code
            String pickupCode = generatePickupCode();

            // Save allocation in MySQL first
            boolean saved = false;

            try {
                saved = parcelDAO.assignParcel(
                    parcelId,
                    selectedLocker.getLockerId(),
                    pickupCode
                );

            } catch (SQLException e) {
                System.out.println("Database error during allocation!");
                e.printStackTrace();
                return false;
            }

            if (!saved) {
                System.out.println(
                    "Database allocation failed! Please try again."
                );
                return false;
            }

            // Update Java objects only after database success
            selectedLocker.assignParcel(parcelId);

            parcel.assignLocker(
                selectedLocker.getLockerId(),
                pickupCode
            );

            // Remove parcel from waiting queue
            parcelManager.removeFromWaitingQueue(parcelId);

            System.out.println("\n===== ALLOCATION SUCCESSFUL =====");
            System.out.println("Parcel ID: " + parcelId);
            System.out.println("Locker ID: "
                    + selectedLocker.getLockerId());
            System.out.println("Pickup Code: " + pickupCode);

            return true;
        }
    }

    // Allocate the next parcel in waiting queue
    public synchronized boolean allocateNextParcel() {

        Parcel parcel = parcelManager.getNextWaitingParcel();

        if (parcel == null) {
            System.out.println("No parcels waiting for allocation!");
            return false;
        }

        return allocateParcel(parcel.getParcelId());
    }

    // Generate a unique 6-digit pickup code
    private String generatePickupCode() {

        String code;

        do {
            int number = 100000 + random.nextInt(900000);
            code = String.valueOf(number);

        } while (isCodeAlreadyUsed(code));

        return code;
    }

    // Check whether pickup code is already assigned
    private boolean isCodeAlreadyUsed(String code) {

        for (Parcel parcel : parcelManager.getAllParcels()) {

            if (parcel.getPickupCode() != null &&
                parcel.getPickupCode().equals(code)) {

                return true;
            }
        }

        return false;
    }
}
