package main;
import java.sql.SQLException;
import java.util.Scanner;

import model.LockerSize;
import model.Parcel;

import service.LockerManager;
import service.ParcelManager;
import service.AllocationService;
import service.PickupService;
import service.ReportService;

import database.AssignmentDAO;
import database.CollectionDAO;

public class Main {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {

            // Initialize managers and services
            LockerManager lockerManager = new LockerManager();
            ParcelManager parcelManager = new ParcelManager();

            AllocationService allocationService =
                    new AllocationService(lockerManager, parcelManager);

            PickupService pickupService =
                    new PickupService(lockerManager, parcelManager);

            ReportService reportService =
                    new ReportService(lockerManager, parcelManager);

            AssignmentDAO assignmentDAO = new AssignmentDAO();
            CollectionDAO collectionDAO = new CollectionDAO();

            System.out.println("\n==================================");
            System.out.println("   PARCEL LOCKER ASSIGNMENT ENGINE");
            System.out.println("==================================");

            boolean running = true;

            while (running) {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Add Locker");
                System.out.println("2. Register Parcel");
                System.out.println("3. Allocate Locker to Parcel");
                System.out.println("4. Allocate Next Waiting Parcel");
                System.out.println("5. Collect Parcel");
                System.out.println("6. Display All Lockers");
                System.out.println("7. Display Available Lockers");
                System.out.println("8. Display All Parcels");
                System.out.println("9. Display Waiting Parcels");
                System.out.println("10. Generate Reports");
                System.out.println("11. View Assignment History");
                System.out.println("12. View Collection History");
                System.out.println("0. Exit");

                System.out.print("\nEnter your choice: ");

                String choice = sc.nextLine().trim();

                try {

                    switch (choice) {

                        case "1":

                            System.out.print("Enter Locker ID: ");
                            String lockerId = sc.nextLine().trim();

                            System.out.println("Select Locker Size:");
                            System.out.println("1. SMALL");
                            System.out.println("2. MEDIUM");
                            System.out.println("3. LARGE");

                            System.out.print("Enter choice: ");
                            int lockerChoice =
                                    Integer.parseInt(sc.nextLine().trim());

                            LockerSize lockerSize = null;

                            switch (lockerChoice) {
                                case 1:
                                    lockerSize = LockerSize.SMALL;
                                    break;
                                case 2:
                                    lockerSize = LockerSize.MEDIUM;
                                    break;
                                case 3:
                                    lockerSize = LockerSize.LARGE;
                                    break;
                                default:
                                    System.out.println("Invalid locker size!");
                                    break;
                            }

                            if (lockerSize == null) {
                                System.out.println("Please select a valid size!");
                                break;
                            }

                            lockerManager.addLocker(lockerId, lockerSize);
                            break;

                        case "2":

                            System.out.print("Enter Parcel ID: ");
                            String parcelId = sc.nextLine().trim();

                            System.out.print("Enter Recipient Name: ");
                            String name = sc.nextLine().trim();

                            System.out.print("Enter Recipient Phone: ");
                            String phone = sc.nextLine().trim();

                            System.out.println("Select Parcel Size:");
                            System.out.println("1. SMALL");
                            System.out.println("2. MEDIUM");
                            System.out.println("3. LARGE");

                            System.out.print("Enter choice: ");
                            int parcelChoice =
                                    Integer.parseInt(sc.nextLine().trim());

                            LockerSize parcelSize = null;

                            switch (parcelChoice) {
                                case 1:
                                    parcelSize = LockerSize.SMALL;
                                    break;
                                case 2:
                                    parcelSize = LockerSize.MEDIUM;
                                    break;
                                case 3:
                                    parcelSize = LockerSize.LARGE;
                                    break;
                                default:
                                    System.out.println("Invalid parcel size!");
                                    break;
                            }

                            if (parcelSize == null) {
                                System.out.println("Please select a valid size!");
                                break;
                            }

                            Parcel parcel = new Parcel(
                                    parcelId,
                                    name,
                                    phone,
                                    parcelSize
                            );

                            parcelManager.registerParcel(parcel);

                            parcelManager.registerParcel(parcel);
                            break;

                        case "3":

                            System.out.print("Enter Parcel ID: ");
                            String allocateId = sc.nextLine().trim();

                            allocationService.allocateParcel(allocateId);
                            break;

                        case "4":

                            allocationService.allocateNextParcel();
                            break;

                        case "5":

                            System.out.print("Enter Pickup Code: ");
                            String pickupCode = sc.nextLine().trim();

                            pickupService.collectParcel(pickupCode);
                            break;

                        case "6":

                            lockerManager.displayAllLockers();
                            break;

                        case "7":

                            lockerManager.displayAvailableLockers();
                            break;

                        case "8":

                            parcelManager.displayAllParcels();
                            break;

                        case "9":

                            parcelManager.displayWaitingParcels();
                            break;

                        case "10":

                            reportService.generateAllReports();
                            break;

                        case "11":

                            assignmentDAO.displayAssignments();
                            break;

                        case "12":

                            collectionDAO.displayCollections();
                            break;

                        case "0":

                            running = false;
                            System.out.println("Thank you for using Parcel Locker Assignment Engine!");
                            break;

                        default:

                            System.out.println("Invalid choice! Try again.");
                    }

                } catch (NumberFormatException e) {

                    System.out.println("Please enter a valid number!");

                } catch (SQLException e) {

                    System.out.println("Database operation failed!");
                    e.printStackTrace();
                }
            }

            sc.close();

        } catch (SQLException e) {

            System.out.println("Could not connect to the database!");
            e.printStackTrace();
        }
    }
}
