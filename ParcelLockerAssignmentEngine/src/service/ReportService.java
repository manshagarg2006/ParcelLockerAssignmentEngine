
package service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import model.Locker;
import model.LockerStatus;
import model.Parcel;
import model.ParcelStatus;

public class ReportService {

    private LockerManager lockerManager;
    private ParcelManager parcelManager;

    // Constructor
    public ReportService(LockerManager lockerManager,
                         ParcelManager parcelManager) {

        this.lockerManager = lockerManager;
        this.parcelManager = parcelManager;
    }

    // 1. Occupied Locker Report
    public void generateOccupiedLockerReport() {

        System.out.println("\n===== OCCUPIED LOCKER REPORT =====");

        List<Locker> occupiedLockers =
                lockerManager.getAllLockers()
                .stream()
                .filter(locker ->
                    locker.getStatus() == LockerStatus.OCCUPIED)
                .collect(Collectors.toList());

        if (occupiedLockers.isEmpty()) {
            System.out.println("No occupied lockers!");
            return;
        }

        occupiedLockers.forEach(System.out::println);
    }

    // 2. Pending Collection Report
    public void generatePendingCollectionReport() {

        System.out.println("\n===== PENDING COLLECTION REPORT =====");

        List<Parcel> pendingParcels =
                parcelManager.getAllParcels()
                .stream()
                .filter(parcel ->
                    parcel.getStatus() == ParcelStatus.ASSIGNED)
                .collect(Collectors.toList());

        if (pendingParcels.isEmpty()) {
            System.out.println("No pending collections!");
            return;
        }

        pendingParcels.forEach(System.out::println);
    }

    // 3. Overdue Parcel Report
    public void generateOverdueParcelReport() {

        System.out.println("\n===== OVERDUE PARCEL REPORT =====");

        LocalDateTime currentTime = LocalDateTime.now();

        List<Parcel> overdueParcels =
                parcelManager.getAllParcels()
                .stream()
                .filter(parcel ->
                    parcel.getStatus() == ParcelStatus.ASSIGNED)
                .filter(parcel ->
                    parcel.getCollectionDeadline().isBefore(currentTime))
                .collect(Collectors.toList());

        if (overdueParcels.isEmpty()) {
            System.out.println("No overdue parcels!");
            return;
        }

        overdueParcels.forEach(System.out::println);
    }

    // 4. Compartment Utilization Report
    public void generateUtilizationReport() {

        System.out.println("\n===== COMPARTMENT UTILIZATION REPORT =====");

        int totalLockers = lockerManager.getAllLockers().size();

        int occupiedLockers = lockerManager.getOccupiedCount();

        int availableLockers = lockerManager.getAvailableCount();

        double utilization = 0;

        if (totalLockers > 0) {
            utilization = (occupiedLockers * 100.0) / totalLockers;
        }

        System.out.println("Total Lockers: " + totalLockers);

        System.out.println("Occupied Lockers: " + occupiedLockers);

        System.out.println("Available Lockers: " + availableLockers);

        System.out.printf("Utilization: %.2f%%\n", utilization);
    }

    // Generate all reports
    public void generateAllReports() {

        generateOccupiedLockerReport();

        generatePendingCollectionReport();

        generateOverdueParcelReport();

        generateUtilizationReport();
    }
}
