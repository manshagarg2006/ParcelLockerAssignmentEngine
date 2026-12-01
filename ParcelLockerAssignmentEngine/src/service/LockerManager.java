
package service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

import database.LockerDAO;
import model.Locker;
import model.LockerSize;
import model.LockerStatus;

public class LockerManager {

    private HashMap<String, Locker> lockers;
    private LockerDAO lockerDAO;

    // Constructor
    public LockerManager() throws SQLException {

        lockers = new HashMap<>();
        lockerDAO = new LockerDAO();

        // Load existing lockers from MySQL
        List<Locker> savedLockers = lockerDAO.getAllLockers();

        for (Locker locker : savedLockers) {
            lockers.put(locker.getLockerId(), locker);
        }
    }

    // Add a new locker
    public synchronized void addLocker(
            String lockerId, LockerSize size) throws SQLException {

        if (lockers.containsKey(lockerId)) {
            System.out.println("Locker ID already exists!");
            return;
        }

        Locker locker = new Locker(lockerId, size);

        boolean added = lockerDAO.addLocker(locker);

        if (added) {
            lockers.put(lockerId, locker);
            System.out.println("Locker added successfully!");
        }
    }

    // Find locker using ID
    public synchronized Locker getLocker(String lockerId) {
        return lockers.get(lockerId);
    }

    // Get all lockers
    public synchronized List<Locker> getAllLockers() {
        return new ArrayList<>(lockers.values());
    }

    // Get available lockers
    public synchronized List<Locker> getAvailableLockers() {

        List<Locker> available = new ArrayList<>();

        for (Locker locker : lockers.values()) {
            if (locker.getStatus() == LockerStatus.AVAILABLE) {
                available.add(locker);
            }
        }

        return available;
    }

    // Display all lockers
    public synchronized void displayAllLockers() {

        if (lockers.isEmpty()) {
            System.out.println("No lockers registered!");
            return;
        }

        System.out.println("\n===== ALL LOCKERS =====");

        for (Locker locker : lockers.values()) {
            System.out.println(locker);
        }
    }

    // Display available lockers
    public synchronized void displayAvailableLockers() {

        System.out.println("\n===== AVAILABLE LOCKERS =====");

        List<Locker> available = getAvailableLockers();

        if (available.isEmpty()) {
            System.out.println("No available lockers!");
            return;
        }

        for (Locker locker : available) {
            System.out.println(locker);
        }
    }

    // Count available lockers
    public synchronized int getAvailableCount() {

        int count = 0;

        for (Locker locker : lockers.values()) {
            if (locker.getStatus() == LockerStatus.AVAILABLE) {
                count++;
            }
        }

        return count;
    }

    // Count occupied lockers
    public synchronized int getOccupiedCount() {

        int count = 0;

        for (Locker locker : lockers.values()) {
            if (locker.getStatus() == LockerStatus.OCCUPIED) {
                count++;
            }
        }

        return count;
    }
}
