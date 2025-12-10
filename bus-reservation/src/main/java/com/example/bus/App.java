package com.example.bus;

import com.example.bus.dao.*;
import com.example.bus.model.*;
import com.example.bus.util.DatabaseUtil; // ✅ Add this import
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class App {

    private static final BusDAO busDAO = new BusDAO();
    private static final UserDAO userDAO = new UserDAO();
    private static final ReservationDAO reservationDAO = new ReservationDAO();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== BUS TICKET RESERVATION SYSTEM ===");

        while (true) {
            System.out.println("\n1. List Buses");
            System.out.println("2. Book Ticket");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine();

            try {
                switch (choice) {
                    case "1" -> listBuses();
                    case "2" -> bookTicket(sc);
                    case "3" -> {
                        System.out.println("Goodbye!");
                        // ✅ Properly shut down MySQL background threads
                        DatabaseUtil.shutdownCleanup();
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void listBuses() throws SQLException {
        List<Bus> buses = busDAO.listAllBuses();
        System.out.println("\nAvailable Buses:");
        System.out.println("--------------------------------------------------------------");
        for (Bus b : buses) {
            System.out.printf(
                "ID: %d | %s | %s ➜ %s | Departs: %s | Seats: %d | Fare: ₹%.2f%n",
                b.getId(), b.getBusNumber(), b.getFromCity(), b.getToCity(),
                b.getDeparture(), b.getAvailableSeats(), b.getFare()
            );
        }
    }

    private static void bookTicket(Scanner sc) throws SQLException {
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter your email: ");
        String email = sc.nextLine();
        System.out.print("Enter your phone: ");
        String phone = sc.nextLine();

        // Find or create user
        User user = userDAO.createIfNotExist(name, email, phone);

        System.out.print("Enter Bus ID: ");
        int busId = Integer.parseInt(sc.nextLine());
        System.out.print("Number of seats to book: ");
        int seats = Integer.parseInt(sc.nextLine());

        boolean booked = reservationDAO.bookSeats(user.getId(), busId, seats);

        if (booked)
            System.out.println("✅ Booking successful!");
        else
            System.out.println("❌ Booking failed — maybe not enough seats or invalid bus ID.");
    }
}
