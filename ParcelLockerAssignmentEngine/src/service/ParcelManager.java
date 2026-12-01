
package service;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;

import model.Parcel;
import model.ParcelStatus;

public class ParcelManager {

    // Store all registered parcels
    private HashMap<String, Parcel> parcels;

    // Queue for parcels waiting for locker allocation
    private Queue<Parcel> waitingQueue;

    // Constructor
    public ParcelManager() {
        parcels = new HashMap<>();
        waitingQueue = new LinkedList<>();
    }

    // Register a new parcel
    public synchronized void registerParcel(Parcel parcel) {

        String parcelId = parcel.getParcelId();

        if (parcels.containsKey(parcelId)) {
            System.out.println("Parcel ID already exists!");
            return;
        }

        parcels.put(parcelId, parcel);

        if (parcel.getStatus() == ParcelStatus.WAITING) {
            waitingQueue.offer(parcel);
        }

        System.out.println("Parcel registered successfully!");
    }

    // Find parcel using ID
    public synchronized Parcel getParcel(String parcelId) {
        return parcels.get(parcelId);
    }

    // Get all parcels
    public synchronized List<Parcel> getAllParcels() {
        return new ArrayList<>(parcels.values());
    }

    // Get all waiting parcels
    public synchronized List<Parcel> getWaitingParcels() {
        return new ArrayList<>(waitingQueue);
    }

    // Get the next parcel waiting for allocation
    public synchronized Parcel getNextWaitingParcel() {
        return waitingQueue.peek();
    }

    // Remove parcel from waiting queue after allocation
    public synchronized void removeFromWaitingQueue(String parcelId) {

        waitingQueue.removeIf(
            parcel -> parcel.getParcelId().equals(parcelId)
        );
    }

    // Display all registered parcels
    public synchronized void displayAllParcels() {

        if (parcels.isEmpty()) {
            System.out.println("No parcels registered!");
            return;
        }

        System.out.println("\n===== ALL PARCELS =====");

        for (Parcel parcel : parcels.values()) {
            System.out.println(parcel);
        }
    }

    // Display waiting parcels
    public synchronized void displayWaitingParcels() {

        System.out.println("\n===== WAITING PARCELS =====");

        if (waitingQueue.isEmpty()) {
            System.out.println("No parcels waiting for allocation!");
            return;
        }

        for (Parcel parcel : waitingQueue) {
            System.out.println(parcel);
        }
    }

    // Get total parcel count
    public synchronized int getTotalParcelCount() {
        return parcels.size();
    }

    // Get waiting parcel count
    public synchronized int getWaitingParcelCount() {
        return waitingQueue.size();
    }
}
