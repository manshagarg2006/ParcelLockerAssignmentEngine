package model;

public class Locker {

    private String lockerId;
    private LockerSize size;
    private LockerStatus status;
    private String assignedParcelId;

    public Locker(String lockerId, LockerSize size) {
        this.lockerId = lockerId;
        this.size = size;
        this.status = LockerStatus.AVAILABLE;
        this.assignedParcelId = null;
    }

    public String getLockerId() {
        return lockerId;
    }

    public LockerSize getSize() {
        return size;
    }

    public LockerStatus getStatus() {
        return status;
    }

    public String getAssignedParcelId() {
        return assignedParcelId;
    }

    public void assignParcel(String parcelId) {
        if (status == LockerStatus.AVAILABLE) {
            this.assignedParcelId = parcelId;
            this.status = LockerStatus.OCCUPIED;
        }
    }

public void restoreAssignment(String parcelId) {
    this.assignedParcelId = parcelId;
    this.status = LockerStatus.OCCUPIED;
}


    public void releaseLocker() {
        this.assignedParcelId = null;
        this.status = LockerStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return "Locker ID: " + lockerId +
               " | Size: " + size +
               " | Status: " + status +
               " | Parcel: " + assignedParcelId;
    }
}

