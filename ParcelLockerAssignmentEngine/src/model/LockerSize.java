package model;

public enum LockerSize {

    SMALL(1),
    MEDIUM(2),
    LARGE(3);

    private final int capacity;

    LockerSize(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean canFit(LockerSize parcelSize) {
        return this.capacity >= parcelSize.capacity;
    }
}

