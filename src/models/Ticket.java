package models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Ticket class representing a booked ticket
 */
public class Ticket {
    private String pnr;
    private String userId;
    private String trainNumber;
    private LocalDate journeyDate;
    private List<Passenger> passengers;
    private double totalFare;
    private LocalDateTime bookingDateTime;
    private TicketStatus status;
    private String sourceStation;
    private String destinationStation;

    public enum TicketStatus {
        CONFIRMED, CANCELLED, WAITLISTED, RAC
    }

    public Ticket(String pnr, String userId, String trainNumber, LocalDate journeyDate,
                  List<Passenger> passengers, double totalFare, String sourceStation, String destinationStation) {
        this.pnr = pnr;
        this.userId = userId;
        this.trainNumber = trainNumber;
        this.journeyDate = journeyDate;
        this.passengers = passengers;
        this.totalFare = totalFare;
        this.bookingDateTime = LocalDateTime.now();
        this.status = TicketStatus.CONFIRMED;
        this.sourceStation = sourceStation;
        this.destinationStation = destinationStation;
    }

    // Getters and Setters
    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public List<Passenger> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<Passenger> passengers) {
        this.passengers = passengers;
    }

    public double getTotalFare() {
        return totalFare;
    }

    public void setTotalFare(double totalFare) {
        this.totalFare = totalFare;
    }

    public LocalDateTime getBookingDateTime() {
        return bookingDateTime;
    }

    public void setBookingDateTime(LocalDateTime bookingDateTime) {
        this.bookingDateTime = bookingDateTime;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getSourceStation() {
        return sourceStation;
    }

    public void setSourceStation(String sourceStation) {
        this.sourceStation = sourceStation;
    }

    public String getDestinationStation() {
        return destinationStation;
    }

    public void setDestinationStation(String destinationStation) {
        this.destinationStation = destinationStation;
    }

    public int getNumberOfPassengers() {
        return passengers.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(pnr, ticket.pnr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pnr);
    }

    @Override
    public String toString() {
        return String.format("Ticket{PNR: %s, Train: %s, Journey: %s, Passengers: %d, Fare: ₹%.2f, Status: %s}",
                pnr, trainNumber, journeyDate, passengers.size(), totalFare, status);
    }
}
