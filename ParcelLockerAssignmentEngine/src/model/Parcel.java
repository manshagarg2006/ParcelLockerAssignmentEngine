package model;

import java.time.LocalDateTime;
public class Parcel {


    private String parcelId;
    private String recipientName;
    private String recipientPhone;
    private LockerSize size;

    private LocalDateTime arrivalTime;
    private LocalDateTime collectionDeadline;

    private ParcelStatus status;
    private String assignedLockerId;
    private String pickupCode;

    // Constructor
    public Parcel(String parcelId, String recipientName,
                  String recipientPhone, LockerSize size) {

        this.parcelId = parcelId;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.size = size;

        this.arrivalTime = LocalDateTime.now();
        this.collectionDeadline = arrivalTime.plusHours(48);

        this.status = ParcelStatus.WAITING;
        this.assignedLockerId = null;
        this.pickupCode = null;
    }

    // Constructor for restoring parcel details from database
    public Parcel(String parcelId, String recipientName,
                  String recipientPhone, LockerSize size,
                  LocalDateTime arrivalTime,
                  LocalDateTime collectionDeadline,
                  ParcelStatus status,
                  String assignedLockerId,
                  String pickupCode) {

        this.parcelId = parcelId;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.size = size;
        this.arrivalTime = arrivalTime;
        this.collectionDeadline = collectionDeadline;
        this.status = status;
        this.assignedLockerId = assignedLockerId;
        this.pickupCode = pickupCode;
    }

    // Getters
    public String getParcelId() {
        return parcelId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public LockerSize getSize() {
        return size;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalDateTime getCollectionDeadline() {
        return collectionDeadline;
    }

    public ParcelStatus getStatus() {
        return status;
    }

    public String getAssignedLockerId() {
        return assignedLockerId;
    }

    public String getPickupCode() {
        return pickupCode;
    }

    // Assign locker to parcel
    public void assignLocker(String lockerId, String pickupCode) {
        this.assignedLockerId = lockerId;
        this.pickupCode = pickupCode;
        this.status = ParcelStatus.ASSIGNED;
    }

    // Mark parcel as collected
    public void markCollected() {
        this.status = ParcelStatus.COLLECTED;
        this.pickupCode = null;
    }

    // Display parcel details
    @Override
    public String toString() {
        return "Parcel ID: " + parcelId +
               " | Recipient: " + recipientName +
               " | Phone: " + recipientPhone +
               " | Size: " + size +
               " | Status: " + status +
               " | Locker: " + assignedLockerId;
    }
}

