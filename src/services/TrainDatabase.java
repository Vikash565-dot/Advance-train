package services;

import models.Train;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Train database service for managing train data
 */
public class TrainDatabase {
    private Map<String, Train> trainMap;

    public TrainDatabase() {
        this.trainMap = new HashMap<>();
        initializeTrainData();
    }

    /**
     * Initialize with sample train data
     */
    private void initializeTrainData() {
        // Sample trains data
        List<Train> sampleTrains = Arrays.asList(
            new Train("12345", "Rajdhani Express", "New Delhi", "Mumbai Central", 
                     LocalTime.of(16, 55), LocalTime.of(8, 35), 2500.0, 300),
            new Train("12301", "Howrah Rajdhani", "New Delhi", "Howrah", 
                     LocalTime.of(17, 0), LocalTime.of(9, 55), 2800.0, 250),
            new Train("12951", "Mumbai Rajdhani", "New Delhi", "Mumbai Central", 
                     LocalTime.of(16, 55), LocalTime.of(8, 35), 2600.0, 280),
            new Train("12423", "Dibrugarh Rajdhani", "New Delhi", "Dibrugarh", 
                     LocalTime.of(21, 30), LocalTime.of(18, 30), 3200.0, 200),
            new Train("12002", "Bhopal Shatabdi", "New Delhi", "Bhopal", 
                     LocalTime.of(6, 15), LocalTime.of(14, 25), 1500.0, 150),
            new Train("12012", "Kalka Shatabdi", "New Delhi", "Kalka", 
                     LocalTime.of(7, 40), LocalTime.of(12, 20), 800.0, 120),
            new Train("22691", "Rajdhani Express", "New Delhi", "Bangalore", 
                     LocalTime.of(20, 0), LocalTime.of(4, 50), 3500.0, 350),
            new Train("12626", "Kerala Express", "New Delhi", "Thiruvananthapuram", 
                     LocalTime.of(11, 45), LocalTime.of(21, 15), 2200.0, 400),
            new Train("12564", "Bihar Sampark Kranti", "New Delhi", "Darbhanga", 
                     LocalTime.of(22, 25), LocalTime.of(22, 30), 1800.0, 320),
            new Train("22406", "Bhagat Ki Kothi SF", "New Delhi", "Bhagat Ki Kothi", 
                     LocalTime.of(17, 30), LocalTime.of(8, 15), 1900.0, 180),
            new Train("12009", "Shatabdi Express", "Mumbai Central", "Ahmedabad", 
                     LocalTime.of(6, 30), LocalTime.of(13, 15), 1200.0, 200),
            new Train("12261", "Duronto Express", "Mumbai Central", "Howrah", 
                     LocalTime.of(14, 0), LocalTime.of(11, 50), 2400.0, 350),
            new Train("19023", "Firozpur Janata", "Mumbai Central", "Firozpur", 
                     LocalTime.of(11, 40), LocalTime.of(22, 15), 1600.0, 250),
            new Train("22925", "Paschim Express", "Mumbai Central", "Amritsar", 
                     LocalTime.of(22, 25), LocalTime.of(6, 40), 1800.0, 300),
            new Train("12809", "Howrah Mail", "Mumbai Central", "Howrah", 
                     LocalTime.of(20, 5), LocalTime.of(6, 15), 1400.0, 380)
        );

        sampleTrains.forEach(train -> trainMap.put(train.getTrainNumber(), train));
    }

    /**
     * Get all trains
     * @return List of all trains
     */
    public List<Train> getAllTrains() {
        return new ArrayList<>(trainMap.values());
    }

    /**
     * Find train by train number
     * @param trainNumber Train number
     * @return Optional containing the train, or empty if not found
     */
    public Optional<Train> findTrainByNumber(String trainNumber) {
        return Optional.ofNullable(trainMap.get(trainNumber));
    }

    /**
     * Search trains by route (source to destination)
     * @param source Source station
     * @param destination Destination station
     * @return List of trains matching the route
     */
    public List<Train> searchTrainsByRoute(String source, String destination) {
        return trainMap.values().stream()
                .filter(train -> train.getSource().equalsIgnoreCase(source.trim()) && 
                               train.getDestination().equalsIgnoreCase(destination.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Search trains by source station
     * @param source Source station
     * @return List of trains from the source station
     */
    public List<Train> searchTrainsBySource(String source) {
        return trainMap.values().stream()
                .filter(train -> train.getSource().equalsIgnoreCase(source.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Search trains by destination station
     * @param destination Destination station
     * @return List of trains to the destination station
     */
    public List<Train> searchTrainsByDestination(String destination) {
        return trainMap.values().stream()
                .filter(train -> train.getDestination().equalsIgnoreCase(destination.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Search trains by name (partial match)
     * @param trainName Train name or partial name
     * @return List of trains matching the name
     */
    public List<Train> searchTrainsByName(String trainName) {
        return trainMap.values().stream()
                .filter(train -> train.getTrainName().toLowerCase()
                               .contains(trainName.toLowerCase().trim()))
                .collect(Collectors.toList());
    }

    /**
     * Get trains sorted by departure time
     * @return List of trains sorted by departure time
     */
    public List<Train> getTrainsSortedByDepartureTime() {
        return trainMap.values().stream()
                .sorted(Comparator.comparing(Train::getDepartureTime))
                .collect(Collectors.toList());
    }

    /**
     * Get trains sorted by fare
     * @return List of trains sorted by fare (ascending)
     */
    public List<Train> getTrainsSortedByFare() {
        return trainMap.values().stream()
                .sorted(Comparator.comparing(Train::getFare))
                .collect(Collectors.toList());
    }

    /**
     * Get trains with available seats
     * @param minimumSeats Minimum number of seats required
     * @return List of trains with at least the specified number of available seats
     */
    public List<Train> getTrainsWithAvailableSeats(int minimumSeats) {
        return trainMap.values().stream()
                .filter(train -> train.getAvailableSeats() >= minimumSeats)
                .collect(Collectors.toList());
    }

    /**
     * Add a new train
     * @param train Train to add
     * @return true if added successfully, false if train number already exists
     */
    public boolean addTrain(Train train) {
        if (trainMap.containsKey(train.getTrainNumber())) {
            return false;
        }
        trainMap.put(train.getTrainNumber(), train);
        return true;
    }

    /**
     * Update train details
     * @param train Updated train object
     * @return true if updated successfully, false if train not found
     */
    public boolean updateTrain(Train train) {
        if (!trainMap.containsKey(train.getTrainNumber())) {
            return false;
        }
        trainMap.put(train.getTrainNumber(), train);
        return true;
    }

    /**
     * Remove a train
     * @param trainNumber Train number to remove
     * @return true if removed successfully, false if train not found
     */
    public boolean removeTrain(String trainNumber) {
        return trainMap.remove(trainNumber) != null;
    }

    /**
     * Get total number of trains
     * @return Total train count
     */
    public int getTotalTrains() {
        return trainMap.size();
    }

    /**
     * Get unique source stations
     * @return Set of unique source stations
     */
    public Set<String> getUniqueSourceStations() {
        return trainMap.values().stream()
                .map(Train::getSource)
                .collect(Collectors.toSet());
    }

    /**
     * Get unique destination stations
     * @return Set of unique destination stations
     */
    public Set<String> getUniqueDestinationStations() {
        return trainMap.values().stream()
                .map(Train::getDestination)
                .collect(Collectors.toSet());
    }
}
