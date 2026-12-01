
package service;

import java.util.List;

import model.Locker;
import model.Parcel;
import model.ParcelStatus;

public class PickupService {

    private LockerManager lockerManager;
    private ParcelManager parcelManager;

    // Constructor
    public PickupService(LockerManager lockerManager,
                         ParcelManager parcelManager) {

        this.lockerManager = lockerManager;
        this.parcelManager = parcelManager;
    }

    // Collect parcel using pickup code
    public synchronized boolean collectParcel(String pickupCode) {

        if (pickupCode == null || pickupCode.trim().isEmpty()) {
            System.out.println("Invalid pickup code!");
            return false;
        }

        synchronized (lockerManager) {

            // Find parcel using pickup code
            List<Parcel> allParcels =
                    parcelManager.getAllParcels();

            Parcel selectedParcel = null;

            for (Parcel parcel : allParcels) {

                if (pickupCode.equals(parcel.getPickupCode())) {
                    selectedParcel = parcel;
                    break;
                }
            }

            // Check whether code is valid
            if (selectedParcel == null) {
                System.out.println("Invalid or expired pickup code!");
                return false;
            }

            // Check parcel status
            if (selectedParcel.getStatus() != ParcelStatus.ASSIGNED) {
                System.out.println("Parcel is already collected!");
                return false;
            }

            // Find assigned locker
            Locker locker = lockerManager.getLocker(
                    selectedParcel.getAssignedLockerId());

            if (locker == null ||
                !selectedParcel.getParcelId().equals(
                    locker.getAssignedParcelId())) {

                System.out.println("Locker assignment mismatch!");
                return false;
            }

            // Mark parcel as collected
            selectedParcel.markCollected();

            // Release locker
            locker.releaseLocker();

            System.out.println("\n===== PARCEL COLLECTED =====");
            System.out.println("Parcel ID: "
                    + selectedParcel.getParcelId());
            System.out.println("Recipient: "
                    + selectedParcel.getRecipientName());
            System.out.println("Locker Released: "
                    + locker.getLockerId());

            return true;
        }
    }
}
