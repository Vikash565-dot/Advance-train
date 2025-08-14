import models.*;
import services.*;
import utils.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main application class for Advanced Rail Ticket Booking System
 */
public class MainApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static AuthenticationService authService;
    private static TrainDatabase trainDatabase;
    private static BookingSystem bookingSystem;
    
    public static void main(String[] args) {
        try {
            initializeServices();
            DisplayUtils.displayWelcomeMessage();
            runApplication();
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Application error: " + e.getMessage());
        } finally {
            scanner.close();
            DisplayUtils.displayFooter();
        }
    }
    
    /**
     * Initialize all services
     */
    private static void initializeServices() {
        authService = new AuthenticationService();
        trainDatabase = new TrainDatabase();
        bookingSystem = new BookingSystem(trainDatabase, authService);
        DisplayUtils.displayLoadingMessage("Initializing system");
    }
    
    /**
     * Main application loop
     */
    private static void runApplication() {
        boolean running = true;
        
        while (running) {
            try {
                if (authService.isUserLoggedIn()) {
                    running = handleUserMenu();
                } else {
                    running = handleMainMenu();
                }
            } catch (Exception e) {
                DisplayUtils.displayErrorMessage("An error occurred: " + e.getMessage());
                ValidationUtils.waitForEnter(scanner);
            }
        }
    }
    
    /**
     * Handle main menu (before login)
     */
    private static boolean handleMainMenu() {
        DisplayUtils.displayMainMenu();
        int choice = ValidationUtils.getMenuChoice(scanner, 3);
        
        switch (choice) {
            case 1:
                handleUserRegistration();
                break;
            case 2:
                handleUserLogin();
                break;
            case 3:
                DisplayUtils.displayInfoMessage("Thank you for using our service!");
                return false;
            default:
                DisplayUtils.displayErrorMessage("Invalid choice!");
        }
        return true;
    }
    
    /**
     * Handle user menu (after login)
     */
    private static boolean handleUserMenu() {
        DisplayUtils.displayUserMenu();
        int choice = ValidationUtils.getMenuChoice(scanner, 8);
        
        switch (choice) {
            case 1:
                handleTrainSearch();
                break;
            case 2:
                handleListAllTrains();
                break;
            case 3:
                handleTicketBooking();
                break;
            case 4:
                handleTicketCancellation();
                break;
            case 5:
                handlePNRStatus();
                break;
            case 6:
                handleBookingHistory();
                break;
            case 7:
                handleViewProfile();
                break;
            case 8:
                handleLogout();
                break;
            default:
                DisplayUtils.displayErrorMessage("Invalid choice!");
        }
        return true;
    }
    
    /**
     * Handle user registration
     */
    private static void handleUserRegistration() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("👤 USER REGISTRATION");
        System.out.println("=".repeat(50));
        
        try {
            String username = ValidationUtils.getValidStringInput(scanner, "Enter username: ", 3);
            String password = ValidationUtils.getValidStringInput(scanner, "Enter password: ", 6);
            String email = ValidationUtils.getValidEmailInput(scanner, "Enter email: ");
            String phone = ValidationUtils.getValidPhoneInput(scanner, "Enter phone number: ");
            
            Optional<User> userOpt = authService.registerUser(username, password, email, phone);
            
            if (userOpt.isPresent()) {
                DisplayUtils.displaySuccessMessage("Registration successful!");
                DisplayUtils.displayInfoMessage("You can now login with your credentials.");
            } else {
                DisplayUtils.displayErrorMessage("Registration failed!");
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Registration error: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Handle user login
     */
    private static void handleUserLogin() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🔐 USER LOGIN");
        System.out.println("=".repeat(50));
        
        try {
            String username = ValidationUtils.getValidStringInput(scanner, "Enter username: ", 1);
            String password = ValidationUtils.getValidStringInput(scanner, "Enter password: ", 1);
            
            Optional<User> userOpt = authService.loginUser(username, password);
            
            if (!userOpt.isPresent()) {
                DisplayUtils.displayErrorMessage("Login failed!");
                ValidationUtils.waitForEnter(scanner);
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Login error: " + e.getMessage());
            ValidationUtils.waitForEnter(scanner);
        }
    }
    
    /**
     * Handle train search
     */
    private static void handleTrainSearch() {
        boolean searching = true;
        
        while (searching) {
            DisplayUtils.displayTrainSearchMenu();
            int choice = ValidationUtils.getMenuChoice(scanner, 8);
            
            switch (choice) {
                case 1:
                    searchTrainsByRoute();
                    break;
                case 2:
                    searchTrainByNumber();
                    break;
                case 3:
                    searchTrainsBySource();
                    break;
                case 4:
                    searchTrainsByDestination();
                    break;
                case 5:
                    searchTrainsByName();
                    break;
                case 6:
                    sortTrainsByDepartureTime();
                    break;
                case 7:
                    sortTrainsByFare();
                    break;
                case 8:
                    searching = false;
                    break;
                default:
                    DisplayUtils.displayErrorMessage("Invalid choice!");
            }
            
            if (searching) {
                ValidationUtils.waitForEnter(scanner);
            }
        }
    }
    
    /**
     * Search trains by route
     */
    private static void searchTrainsByRoute() {
        try {
            // Display available stations
            Set<String> sources = trainDatabase.getUniqueSourceStations();
            Set<String> destinations = trainDatabase.getUniqueDestinationStations();
            
            DisplayUtils.displayStations(sources, "Available Source Stations");
            String source = ValidationUtils.getValidStringInput(scanner, "Enter source station: ", 2);
            
            DisplayUtils.displayStations(destinations, "Available Destination Stations");
            String destination = ValidationUtils.getValidStringInput(scanner, "Enter destination station: ", 2);
            
            List<Train> trains = trainDatabase.searchTrainsByRoute(source, destination);
            DisplayUtils.displayTrainList(trains, "Trains from " + source + " to " + destination);
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Search error: " + e.getMessage());
        }
    }
    
    /**
     * Search train by number
     */
    private static void searchTrainByNumber() {
        try {
            String trainNumber = ValidationUtils.getValidTrainNumberInput(scanner, "Enter train number: ");
            
            Optional<Train> trainOpt = trainDatabase.findTrainByNumber(trainNumber);
            
            if (trainOpt.isPresent()) {
                DisplayUtils.displayTrainDetails(trainOpt.get());
            } else {
                DisplayUtils.displayErrorMessage("Train not found!");
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Search error: " + e.getMessage());
        }
    }
    
    /**
     * Search trains by source
     */
    private static void searchTrainsBySource() {
        try {
            Set<String> sources = trainDatabase.getUniqueSourceStations();
            DisplayUtils.displayStations(sources, "Available Source Stations");
            
            String source = ValidationUtils.getValidStringInput(scanner, "Enter source station: ", 2);
            
            List<Train> trains = trainDatabase.searchTrainsBySource(source);
            DisplayUtils.displayTrainList(trains, "Trains from " + source);
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Search error: " + e.getMessage());
        }
    }
    
    /**
     * Search trains by destination
     */
    private static void searchTrainsByDestination() {
        try {
            Set<String> destinations = trainDatabase.getUniqueDestinationStations();
            DisplayUtils.displayStations(destinations, "Available Destination Stations");
            
            String destination = ValidationUtils.getValidStringInput(scanner, "Enter destination station: ", 2);
            
            List<Train> trains = trainDatabase.searchTrainsByDestination(destination);
            DisplayUtils.displayTrainList(trains, "Trains to " + destination);
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Search error: " + e.getMessage());
        }
    }
    
    /**
     * Search trains by name
     */
    private static void searchTrainsByName() {
        try {
            String trainName = ValidationUtils.getValidStringInput(scanner, "Enter train name (or partial name): ", 2);
            
            List<Train> trains = trainDatabase.searchTrainsByName(trainName);
            DisplayUtils.displayTrainList(trains, "Trains matching '" + trainName + "'");
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Search error: " + e.getMessage());
        }
    }
    
    /**
     * Sort trains by departure time
     */
    private static void sortTrainsByDepartureTime() {
        try {
            List<Train> trains = trainDatabase.getTrainsSortedByDepartureTime();
            DisplayUtils.displayTrainList(trains, "Trains sorted by departure time");
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Sort error: " + e.getMessage());
        }
    }
    
    /**
     * Sort trains by fare
     */
    private static void sortTrainsByFare() {
        try {
            List<Train> trains = trainDatabase.getTrainsSortedByFare();
            DisplayUtils.displayTrainList(trains, "Trains sorted by fare");
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Sort error: " + e.getMessage());
        }
    }
    
    /**
     * Handle list all trains
     */
    private static void handleListAllTrains() {
        try {
            List<Train> trains = trainDatabase.getAllTrains();
            DisplayUtils.displayTrainList(trains, "All Available Trains");
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Error loading trains: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Handle ticket booking
     */
    private static void handleTicketBooking() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🎫 TICKET BOOKING");
        System.out.println("=".repeat(50));
        
        try {
            // Get train number
            String trainNumber = ValidationUtils.getValidTrainNumberInput(scanner, "Enter train number: ");
            
            // Verify train exists and show details
            Optional<Train> trainOpt = trainDatabase.findTrainByNumber(trainNumber);
            if (!trainOpt.isPresent()) {
                DisplayUtils.displayErrorMessage("Train not found!");
                ValidationUtils.waitForEnter(scanner);
                return;
            }
            
            Train train = trainOpt.get();
            DisplayUtils.displayTrainDetails(train);
            
            if (train.getAvailableSeats() == 0) {
                DisplayUtils.displayErrorMessage("No seats available!");
                ValidationUtils.waitForEnter(scanner);
                return;
            }
            
            // Get journey date
            LocalDate journeyDate = ValidationUtils.getValidDateInput(scanner, "Enter journey date");
            
            // Get number of passengers
            int numPassengers = ValidationUtils.getValidIntInput(scanner, 
                    "Enter number of passengers (1-6): ", 1, 
                    Math.min(6, train.getAvailableSeats()));
            
            // Get passenger details
            List<Passenger> passengers = new ArrayList<>();
            for (int i = 1; i <= numPassengers; i++) {
                System.out.println("\n--- Passenger " + i + " Details ---");
                String name = ValidationUtils.getValidStringInput(scanner, "Enter name: ", 2);
                int age = ValidationUtils.getValidAgeInput(scanner, "Enter age: ");
                String gender = ValidationUtils.getValidGenderInput(scanner, "Enter gender");
                
                passengers.add(new Passenger(ValidationUtils.sanitizeString(name), age, gender));
            }
            
            // Show booking summary
            double totalFare = calculateEstimatedFare(train, passengers);
            System.out.println("\n" + "=".repeat(50));
            System.out.println("📋 BOOKING SUMMARY");
            System.out.println("=".repeat(50));
            System.out.println("Train: " + train.getTrainNumber() + " - " + train.getTrainName());
            System.out.println("Route: " + train.getSource() + " → " + train.getDestination());
            System.out.println("Journey Date: " + journeyDate);
            System.out.println("Passengers: " + numPassengers);
            System.out.println("Estimated Fare: ₹" + String.format("%.2f", totalFare));
            System.out.println("=".repeat(50));
            
            boolean confirm = ValidationUtils.getConfirmation(scanner, "Confirm booking?");
            
            if (confirm) {
                Optional<Ticket> ticketOpt = bookingSystem.bookTicket(trainNumber, journeyDate, passengers);
                
                if (ticketOpt.isPresent()) {
                    DisplayUtils.displaySuccessMessage("Ticket booked successfully!");
                    DisplayUtils.displayTicketDetails(ticketOpt.get());
                }
            } else {
                DisplayUtils.displayInfoMessage("Booking cancelled.");
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Booking error: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Calculate estimated fare for display purposes
     */
    private static double calculateEstimatedFare(Train train, List<Passenger> passengers) {
        double totalFare = 0.0;
        double baseFare = train.getFare();
        
        for (Passenger passenger : passengers) {
            double passengerFare = baseFare;
            
            if (passenger.getAge() < 12) {
                passengerFare *= 0.5; // Child discount
            } else if (passenger.getAge() >= 60) {
                passengerFare *= 0.9; // Senior citizen discount
            }
            
            totalFare += passengerFare;
        }
        
        return totalFare;
    }
    
    /**
     * Handle ticket cancellation
     */
    private static void handleTicketCancellation() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("❌ TICKET CANCELLATION");
        System.out.println("=".repeat(50));
        
        try {
            String pnr = ValidationUtils.getValidStringInput(scanner, "Enter PNR number: ", 10);
            
            // Show ticket details first
            Optional<Ticket> ticketOpt = bookingSystem.getPNRStatus(pnr);
            
            if (!ticketOpt.isPresent()) {
                DisplayUtils.displayErrorMessage("Ticket not found!");
                ValidationUtils.waitForEnter(scanner);
                return;
            }
            
            Ticket ticket = ticketOpt.get();
            DisplayUtils.displayTicketDetails(ticket);
            
            if (ticket.getStatus() == Ticket.TicketStatus.CANCELLED) {
                DisplayUtils.displayErrorMessage("Ticket is already cancelled!");
                ValidationUtils.waitForEnter(scanner);
                return;
            }
            
            boolean confirm = ValidationUtils.getConfirmation(scanner, "Confirm cancellation?");
            
            if (confirm) {
                Optional<Double> refundOpt = bookingSystem.cancelTicket(pnr);
                
                if (refundOpt.isPresent()) {
                    DisplayUtils.displaySuccessMessage("Ticket cancelled successfully!");
                    System.out.println("Refund amount: ₹" + String.format("%.2f", refundOpt.get()));
                }
            } else {
                DisplayUtils.displayInfoMessage("Cancellation aborted.");
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Cancellation error: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Handle PNR status check
     */
    private static void handlePNRStatus() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📊 PNR STATUS CHECK");
        System.out.println("=".repeat(50));
        
        try {
            String pnr = ValidationUtils.getValidStringInput(scanner, "Enter PNR number: ", 10);
            
            Optional<Ticket> ticketOpt = bookingSystem.getPNRStatus(pnr);
            
            if (ticketOpt.isPresent()) {
                DisplayUtils.displayTicketDetails(ticketOpt.get());
            } else {
                DisplayUtils.displayErrorMessage("Ticket not found!");
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("PNR check error: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Handle booking history
     */
    private static void handleBookingHistory() {
        try {
            List<Ticket> tickets = bookingSystem.getBookingHistory();
            
            if (tickets.isEmpty()) {
                DisplayUtils.displayInfoMessage("No booking history found!");
            } else {
                DisplayUtils.displayBookingHistory(tickets);
                
                // Option to view detailed ticket
                boolean viewDetails = ValidationUtils.getConfirmation(scanner, 
                        "Would you like to view details of any ticket?");
                
                if (viewDetails) {
                    String pnr = ValidationUtils.getValidStringInput(scanner, "Enter PNR: ", 10);
                    
                    tickets.stream()
                           .filter(ticket -> ticket.getPnr().equals(pnr))
                           .findFirst()
                           .ifPresentOrElse(
                               DisplayUtils::displayTicketDetails,
                               () -> DisplayUtils.displayErrorMessage("PNR not found in your booking history!")
                           );
                }
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("History error: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Handle view profile
     */
    private static void handleViewProfile() {
        try {
            Optional<User> userOpt = authService.getCurrentUser();
            
            if (userOpt.isPresent()) {
                DisplayUtils.displayUserProfile(userOpt.get());
            } else {
                DisplayUtils.displayErrorMessage("User not found!");
            }
            
        } catch (Exception e) {
            DisplayUtils.displayErrorMessage("Profile error: " + e.getMessage());
        }
        
        ValidationUtils.waitForEnter(scanner);
    }
    
    /**
     * Handle logout
     */
    private static void handleLogout() {
        boolean confirm = ValidationUtils.getConfirmation(scanner, "Are you sure you want to logout?");
        
        if (confirm) {
            authService.logoutUser();
            DisplayUtils.displaySuccessMessage("Logged out successfully!");
        }
    }
}
