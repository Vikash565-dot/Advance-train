package services;

import models.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.function.Predicate;

/**
 * Booking system service for handling ticket bookings, cancellations, and PNR operations
 */
public class BookingSystem {
    private Map<String, Ticket> ticketDatabase;
    private TrainDatabase trainDatabase;
    private AuthenticationService authService;
    private Random random;

    // Functional interfaces for ticket operations
    @FunctionalInterface
    public interface TicketValidator {
        boolean validate(Ticket ticket);
    }

    @FunctionalInterface
    public interface RefundCalculator {
        double calculateRefund(Ticket ticket, long hoursBeforeJourney);
    }

    public BookingSystem(TrainDatabase trainDatabase, AuthenticationService authService) {
        this.ticketDatabase = new HashMap<>();
        this.trainDatabase = trainDatabase;
        this.authService = authService;
        this.random = new Random();
    }

    /**
     * Book a ticket
     * @param trainNumber Train number
     * @param journeyDate Date of journey
     * @param passengers List of passengers
     * @return Optional containing the booked ticket, or empty if booking failed
     */
    public Optional<Ticket> bookTicket(String trainNumber, LocalDate journeyDate, List<Passenger> passengers) {
        try {
            // Validate user is logged in
            Optional<User> currentUserOpt = authService.getCurrentUser();
            if (!currentUserOpt.isPresent()) {
                System.out.println("Please login to book tickets!");
                return Optional.empty();
            }

            User currentUser = currentUserOpt.get();

            // Validate journey date
            if (journeyDate.isBefore(LocalDate.now())) {
                System.out.println("Journey date cannot be in the past!");
                return Optional.empty();
            }

            // Find train
            Optional<Train> trainOpt = trainDatabase.findTrainByNumber(trainNumber);
            if (!trainOpt.isPresent()) {
                System.out.println("Train not found!");
                return Optional.empty();
            }

            Train train = trainOpt.get();

            // Validate passengers
            if (passengers == null || passengers.isEmpty()) {
                System.out.println("At least one passenger is required!");
                return Optional.empty();
            }

            if (passengers.size() > 6) {
                System.out.println("Maximum 6 passengers allowed per booking!");
                return Optional.empty();
            }

            // Check seat availability
            if (train.getAvailableSeats() < passengers.size()) {
                System.out.println("Insufficient seats available! Available: " + train.getAvailableSeats());
                return Optional.empty();
            }

            synchronized (this) {
                // Double-check availability in synchronized block
                if (train.getAvailableSeats() < passengers.size()) {
                    System.out.println("Seats no longer available!");
                    return Optional.empty();
                }

                // Book seats
                if (!train.bookSeats(passengers.size())) {
                    System.out.println("Failed to book seats!");
                    return Optional.empty();
                }

                // Generate PNR
                String pnr = PNR.generatePNR();

                // Assign seat numbers
                assignSeatNumbers(passengers);

                // Calculate total fare
                double totalFare = calculateTotalFare(train, passengers);

                // Create ticket
                Ticket ticket = new Ticket(pnr, currentUser.getUserId(), trainNumber, journeyDate,
                        new ArrayList<>(passengers), totalFare, train.getSource(), train.getDestination());

                // Store ticket
                ticketDatabase.put(pnr, ticket);

                // Add to user's booking history
                currentUser.addBookingToPNRHistory(pnr);

                System.out.println("Ticket booked successfully!");
                System.out.println("PNR: " + pnr);
                System.out.println("Total Fare: ₹" + String.format("%.2f", totalFare));

                return Optional.of(ticket);
            }

        } catch (Exception e) {
            System.out.println("Booking failed: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Cancel a ticket using PNR
     * @param pnr PNR number
     * @return Optional containing refund amount, or empty if cancellation failed
     */
    public Optional<Double> cancelTicket(String pnr) {
        try {
            // Validate user is logged in
            Optional<User> currentUserOpt = authService.getCurrentUser();
            if (!currentUserOpt.isPresent()) {
                System.out.println("Please login to cancel tickets!");
                return Optional.empty();
            }

            User currentUser = currentUserOpt.get();

            // Validate PNR format
            if (!PNR.isValidPNR(pnr)) {
                System.out.println("Invalid PNR format!");
                return Optional.empty();
            }

            // Find ticket
            Optional<Ticket> ticketOpt = findTicketByPNR(pnr);
            if (!ticketOpt.isPresent()) {
                System.out.println("Ticket not found!");
                return Optional.empty();
            }

            Ticket ticket = ticketOpt.get();

            // Check if ticket belongs to current user
            if (!ticket.getUserId().equals(currentUser.getUserId())) {
                System.out.println("You can only cancel your own tickets!");
                return Optional.empty();
            }

            // Check if ticket is already cancelled
            if (ticket.getStatus() == Ticket.TicketStatus.CANCELLED) {
                System.out.println("Ticket is already cancelled!");
                return Optional.empty();
            }

            // Check if journey date has passed
            if (ticket.getJourneyDate().isBefore(LocalDate.now())) {
                System.out.println("Cannot cancel ticket for past journey!");
                return Optional.empty();
            }

            synchronized (this) {
                // Find train and return seats
                Optional<Train> trainOpt = trainDatabase.findTrainByNumber(ticket.getTrainNumber());
                if (trainOpt.isPresent()) {
                    Train train = trainOpt.get();
                    train.cancelSeats(ticket.getNumberOfPassengers());
                }

                // Calculate refund using functional interface
                RefundCalculator refundCalculator = (t, hours) -> {
                    if (hours >= 24) {
                        return t.getTotalFare() * 0.9; // 10% cancellation fee
                    } else if (hours >= 12) {
                        return t.getTotalFare() * 0.75; // 25% cancellation fee
                    } else if (hours >= 2) {
                        return t.getTotalFare() * 0.5; // 50% cancellation fee
                    } else {
                        return 0.0; // No refund
                    }
                };

                long hoursBeforeJourney = ChronoUnit.HOURS.between(LocalDateTime.now(), 
                                        ticket.getJourneyDate().atStartOfDay());
                double refundAmount = refundCalculator.calculateRefund(ticket, hoursBeforeJourney);

                // Update ticket status
                ticket.setStatus(Ticket.TicketStatus.CANCELLED);

                System.out.println("Ticket cancelled successfully!");
                System.out.println("Refund Amount: ₹" + String.format("%.2f", refundAmount));

                return Optional.of(refundAmount);
            }

        } catch (Exception e) {
            System.out.println("Cancellation failed: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Get PNR status
     * @param pnr PNR number
     * @return Optional containing the ticket, or empty if not found
     */
    public Optional<Ticket> getPNRStatus(String pnr) {
        try {
            if (!PNR.isValidPNR(pnr)) {
                System.out.println("Invalid PNR format!");
                return Optional.empty();
            }

            return findTicketByPNR(pnr);

        } catch (Exception e) {
            System.out.println("Failed to retrieve PNR status: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Get booking history for current user
     * @return List of tickets for current user
     */
    public List<Ticket> getBookingHistory() {
        Optional<User> currentUserOpt = authService.getCurrentUser();
        if (!currentUserOpt.isPresent()) {
            System.out.println("Please login to view booking history!");
            return new ArrayList<>();
        }

        User currentUser = currentUserOpt.get();
        
        return ticketDatabase.values().stream()
                .filter(ticket -> ticket.getUserId().equals(currentUser.getUserId()))
                .sorted(Comparator.comparing(Ticket::getBookingDateTime).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get booking history with filter using functional interface
     * @param filter Predicate to filter tickets
     * @return Filtered list of tickets
     */
    public List<Ticket> getBookingHistory(Predicate<Ticket> filter) {
        Optional<User> currentUserOpt = authService.getCurrentUser();
        if (!currentUserOpt.isPresent()) {
            return new ArrayList<>();
        }

        User currentUser = currentUserOpt.get();
        
        return ticketDatabase.values().stream()
                .filter(ticket -> ticket.getUserId().equals(currentUser.getUserId()))
                .filter(filter)
                .sorted(Comparator.comparing(Ticket::getBookingDateTime).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get all confirmed tickets for a specific train and date
     * @param trainNumber Train number
     * @param journeyDate Journey date
     * @return List of confirmed tickets
     */
    public List<Ticket> getConfirmedTicketsForTrain(String trainNumber, LocalDate journeyDate) {
        return ticketDatabase.values().stream()
                .filter(ticket -> ticket.getTrainNumber().equals(trainNumber))
                .filter(ticket -> ticket.getJourneyDate().equals(journeyDate))
                .filter(ticket -> ticket.getStatus() == Ticket.TicketStatus.CONFIRMED)
                .collect(Collectors.toList());
    }

    /**
     * Find ticket by PNR
     * @param pnr PNR number
     * @return Optional containing the ticket
     */
    private Optional<Ticket> findTicketByPNR(String pnr) {
        return Optional.ofNullable(ticketDatabase.get(pnr));
    }

    /**
     * Assign seat numbers to passengers
     * @param passengers List of passengers
     */
    private void assignSeatNumbers(List<Passenger> passengers) {
        for (int i = 0; i < passengers.size(); i++) {
            String seatNumber = generateSeatNumber(i + 1);
            passengers.get(i).setSeatNumber(seatNumber);
        }
    }

    /**
     * Generate seat number
     * @param seatIndex Seat index
     * @return Generated seat number
     */
    private String generateSeatNumber(int seatIndex) {
        char coach = (char) ('A' + random.nextInt(10)); // A-J coaches
        int seatNum = random.nextInt(72) + 1; // 1-72 seats per coach
        return coach + "-" + seatNum;
    }

    /**
     * Calculate total fare for passengers
     * @param train Train object
     * @param passengers List of passengers
     * @return Total fare amount
     */
    private double calculateTotalFare(Train train, List<Passenger> passengers) {
        double baseFare = train.getFare();
        double totalFare = 0.0;

        for (Passenger passenger : passengers) {
            double passengerFare = baseFare;
            
            // Child discount (age < 12)
            if (passenger.getAge() < 12) {
                passengerFare *= 0.5; // 50% discount for children
            }
            // Senior citizen discount (age >= 60)
            else if (passenger.getAge() >= 60) {
                passengerFare *= 0.9; // 10% discount for senior citizens
            }
            
            totalFare += passengerFare;
        }

        return totalFare;
    }

    /**
     * Get total number of bookings
     * @return Total booking count
     */
    public int getTotalBookings() {
        return ticketDatabase.size();
    }

    /**
     * Get revenue statistics
     * @return Total revenue from all bookings
     */
    public double getTotalRevenue() {
        return ticketDatabase.values().stream()
                .filter(ticket -> ticket.getStatus() != Ticket.TicketStatus.CANCELLED)
                .mapToDouble(Ticket::getTotalFare)
                .sum();
    }
}
