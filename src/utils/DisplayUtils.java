package utils;

import models.*;
import java.util.List;
import java.util.Set;

/**
 * Display utility class for formatting output
 */
public class DisplayUtils {

    private static final String SEPARATOR = "================================================================================";
    private static final String LINE = "--------------------------------------------------------------------------------";

    /**
     * Display welcome message
     */
    public static void displayWelcomeMessage() {
        System.out.println(SEPARATOR);
        System.out.println("🚂 WELCOME TO ADVANCED RAIL TICKET BOOKING SYSTEM 🚂");
        System.out.println(SEPARATOR);
        System.out.println();
    }

    /**
     * Display main menu
     */
    public static void displayMainMenu() {
        System.out.println("\n" + LINE);
        System.out.println("📋 MAIN MENU");
        System.out.println(LINE);
        System.out.println("1. 👤 User Registration");
        System.out.println("2. 🔐 User Login");
        System.out.println("3. 🚪 Exit");
        System.out.println(LINE);
        System.out.print("Please select an option: ");
    }

    /**
     * Display user menu (after login)
     */
    public static void displayUserMenu() {
        System.out.println("\n" + LINE);
        System.out.println("🎫 USER DASHBOARD");
        System.out.println(LINE);
        System.out.println("1. 🔍 Search Trains");
        System.out.println("2. 📋 List All Trains");
        System.out.println("3. 🎫 Book Ticket");
        System.out.println("4. ❌ Cancel Ticket");
        System.out.println("5. 📊 Check PNR Status");
        System.out.println("6. 📚 View Booking History");
        System.out.println("7. 👤 View Profile");
        System.out.println("8. 🚪 Logout");
        System.out.println(LINE);
        System.out.print("Please select an option: ");
    }

    /**
     * Display train search menu
     */
    public static void displayTrainSearchMenu() {
        System.out.println("\n" + LINE);
        System.out.println("🔍 TRAIN SEARCH OPTIONS");
        System.out.println(LINE);
        System.out.println("1. 🛤️  Search by Route (Source → Destination)");
        System.out.println("2. 🔢 Search by Train Number");
        System.out.println("3. 🚉 Search by Source Station");
        System.out.println("4. 🏁 Search by Destination Station");
        System.out.println("5. 📝 Search by Train Name");
        System.out.println("6. ⏰ Sort by Departure Time");
        System.out.println("7. 💰 Sort by Fare");
        System.out.println("8. 🔙 Back to Main Menu");
        System.out.println(LINE);
        System.out.print("Please select an option: ");
    }

    /**
     * Display list of trains
     */
    public static void displayTrainList(List<Train> trains, String title) {
        if (trains.isEmpty()) {
            System.out.println("\n❌ No trains found!");
            return;
        }

        System.out.println("\n" + SEPARATOR);
        System.out.println("🚂 " + title.toUpperCase());
        System.out.println(SEPARATOR);
        
        System.out.println(String.format("%-8s %-20s %-15s %-15s %-8s %-8s %-10s %-12s",
                "TRAIN#", "TRAIN NAME", "SOURCE", "DESTINATION", "DEPT", "ARR", "FARE", "AVAILABLE"));
        System.out.println(SEPARATOR);

        trains.forEach(train -> {
            System.out.println(String.format("%-8s %-20s %-15s %-15s %-8s %-8s ₹%-9.2f %-12s",
                    train.getTrainNumber(),
                    truncate(train.getTrainName(), 19),
                    truncate(train.getSource(), 14),
                    truncate(train.getDestination(), 14),
                    train.getDepartureTime(),
                    train.getArrivalTime(),
                    train.getFare(),
                    train.getAvailableSeats() + "/" + train.getTotalSeats()));
        });
        System.out.println(SEPARATOR);
        System.out.println("Total trains found: " + trains.size());
    }

    /**
     * Display single train details
     */
    public static void displayTrainDetails(Train train) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("🚂 TRAIN DETAILS");
        System.out.println(SEPARATOR);
        System.out.println("Train Number    : " + train.getTrainNumber());
        System.out.println("Train Name      : " + train.getTrainName());
        System.out.println("Source          : " + train.getSource());
        System.out.println("Destination     : " + train.getDestination());
        System.out.println("Departure Time  : " + train.getDepartureTime());
        System.out.println("Arrival Time    : " + train.getArrivalTime());
        System.out.println("Fare            : ₹" + String.format("%.2f", train.getFare()));
        System.out.println("Available Seats : " + train.getAvailableSeats() + "/" + train.getTotalSeats());
        System.out.println("Train Type      : " + train.getTrainType());
        System.out.println(SEPARATOR);
    }

    /**
     * Display ticket details
     */
    public static void displayTicketDetails(Ticket ticket) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("🎫 TICKET DETAILS");
        System.out.println(SEPARATOR);
        System.out.println("PNR Number      : " + ticket.getPnr());
        System.out.println("Train Number    : " + ticket.getTrainNumber());
        System.out.println("Journey Date    : " + ticket.getJourneyDate());
        System.out.println("Source          : " + ticket.getSourceStation());
        System.out.println("Destination     : " + ticket.getDestinationStation());
        System.out.println("Booking Date    : " + ticket.getBookingDateTime().toLocalDate());
        System.out.println("Booking Time    : " + ticket.getBookingDateTime().toLocalTime());
        System.out.println("Total Fare      : ₹" + String.format("%.2f", ticket.getTotalFare()));
        System.out.println("Status          : " + ticket.getStatus());
        System.out.println("Passengers      : " + ticket.getNumberOfPassengers());
        System.out.println(LINE);
        System.out.println("PASSENGER DETAILS:");
        System.out.println(LINE);
        System.out.println(String.format("%-20s %-5s %-8s %-10s", "NAME", "AGE", "GENDER", "SEAT"));
        System.out.println(LINE);
        
        ticket.getPassengers().forEach(passenger -> {
            System.out.println(String.format("%-20s %-5d %-8s %-10s",
                    truncate(passenger.getName(), 19),
                    passenger.getAge(),
                    passenger.getGender(),
                    passenger.getSeatNumber()));
        });
        System.out.println(SEPARATOR);
    }

    /**
     * Display booking history
     */
    public static void displayBookingHistory(List<Ticket> tickets) {
        if (tickets.isEmpty()) {
            System.out.println("\n❌ No booking history found!");
            return;
        }

        System.out.println("\n" + SEPARATOR);
        System.out.println("📚 BOOKING HISTORY");
        System.out.println(SEPARATOR);
        
        System.out.println(String.format("%-15s %-8s %-12s %-15s %-15s %-10s %-12s",
                "PNR", "TRAIN#", "JOURNEY", "SOURCE", "DESTINATION", "FARE", "STATUS"));
        System.out.println(SEPARATOR);

        tickets.forEach(ticket -> {
            System.out.println(String.format("%-15s %-8s %-12s %-15s %-15s ₹%-9.2f %-12s",
                    ticket.getPnr(),
                    ticket.getTrainNumber(),
                    ticket.getJourneyDate(),
                    truncate(ticket.getSourceStation(), 14),
                    truncate(ticket.getDestinationStation(), 14),
                    ticket.getTotalFare(),
                    ticket.getStatus()));
        });
        System.out.println(SEPARATOR);
        System.out.println("Total bookings: " + tickets.size());
    }

    /**
     * Display user profile
     */
    public static void displayUserProfile(User user) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("👤 USER PROFILE");
        System.out.println(SEPARATOR);
        System.out.println("User ID         : " + user.getUserId());
        System.out.println("Username        : " + user.getUsername());
        System.out.println("Email           : " + user.getEmail());
        System.out.println("Phone Number    : " + user.getPhoneNumber());
        System.out.println("Total Bookings  : " + user.getBookingHistory().size());
        System.out.println(SEPARATOR);
    }

    /**
     * Display available stations
     */
    public static void displayStations(Set<String> stations, String title) {
        System.out.println("\n" + LINE);
        System.out.println("🚉 " + title.toUpperCase());
        System.out.println(LINE);
        
        stations.stream()
                .sorted()
                .forEach(station -> System.out.println("• " + station));
        
        System.out.println(LINE);
        System.out.println("Total stations: " + stations.size());
    }

    /**
     * Display success message
     */
    public static void displaySuccessMessage(String message) {
        System.out.println("\n✅ " + message);
    }

    /**
     * Display error message
     */
    public static void displayErrorMessage(String message) {
        System.out.println("\n❌ " + message);
    }

    /**
     * Display info message
     */
    public static void displayInfoMessage(String message) {
        System.out.println("\nℹ️  " + message);
    }

    /**
     * Display loading message
     */
    public static void displayLoadingMessage(String message) {
        System.out.println("\n⏳ " + message + "...");
    }

    /**
     * Display footer
     */
    public static void displayFooter() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("Thank you for using Advanced Rail Ticket Booking System!");
        System.out.println("Safe journey! 🚂");
        System.out.println(SEPARATOR);
    }

    /**
     * Truncate string to specified length
     */
    private static String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }

    /**
     * Clear console (platform independent)
     */
    public static void clearConsole() {
        try {
            // Windows
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            }
            // Unix/Linux/MacOS
            else {
                new ProcessBuilder("clear").inheritIO().start().waitFor();
            }
        } catch (Exception e) {
            // If clearing fails, just print some newlines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
}
