# 📚 Advanced Rail Ticket Booking System - Study Guide

## 🎯 Project Overview

This is a comprehensive study guide to understand the Advanced Rail Ticket Booking System built with Core Java 8. We'll explore each file, understand the features, and analyze the code line by line.

---

## 📁 Project Architecture

The project follows a **layered architecture**:

```
src/
├── models/          # Data entities (User, Train, Ticket, etc.)
├── services/        # Business logic (Authentication, Booking, Database)
├── utils/           # Utility classes (Display, Validation)
├── exceptions/      # Custom exception handling
└── MainApp.java     # Application entry point
```

---

## 🔍 File-by-File Analysis

### 1. 📋 **models/User.java** - User Entity

**Purpose**: Represents a registered user in the system

#### Key Features:
- User data storage and management
- Booking history tracking
- Secure password handling

#### Code Analysis:

```java
public class User {
    private String userId;        // Unique identifier
    private String username;      // Login username
    private String password;      // User password (plain text for demo)
    private String email;         // Email address
    private String phoneNumber;   // Contact number
    private List<String> bookingHistory;  // List of PNR numbers
```

**🔍 Important Lines Explained:**

**Line 17-23: Constructor**
```java
public User(String userId, String username, String password, String email, String phoneNumber) {
    this.userId = userId;
    this.username = username;
    this.password = password;
    this.email = email;
    this.phoneNumber = phoneNumber;
    this.bookingHistory = new ArrayList<>();  // Initialize empty booking history
}
```
- Creates a new user with all required fields
- Initializes empty booking history list

**Line 69-71: Defensive Copy**
```java
public List<String> getBookingHistory() {
    return new ArrayList<>(bookingHistory);  // Returns copy, not original list
}
```
- **Why?** Prevents external modification of internal data
- **Encapsulation principle** - protects internal state

**Line 73-75: Add Booking**
```java
public void addBookingToPNRHistory(String pnr) {
    this.bookingHistory.add(pnr);
}
```
- Adds PNR to user's booking history when ticket is booked

**Line 77-83: equals() Method**
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;  // Same object reference
    if (o == null || getClass() != o.getClass()) return false;  // Null or different class
    User user = (User) o;
    return Objects.equals(userId, user.userId);  // Compare by userId only
}
```
- **Why userId only?** Users are uniquely identified by userId
- Used in HashMaps and Sets for proper comparison

---

### 2. 🚂 **models/Train.java** - Train Entity

**Purpose**: Represents a train with all its details and operations

#### Key Features:
- Train information storage
- Seat availability management
- Booking and cancellation operations

#### Code Analysis:

```java
public class Train {
    private String trainNumber;    // 5-digit train number
    private String trainName;      // Train name (e.g., "Rajdhani Express")
    private String source;         // Source station
    private String destination;    // Destination station
    private LocalTime departureTime;  // Java 8 LocalTime for departure
    private LocalTime arrivalTime;    // Java 8 LocalTime for arrival
    private double fare;           // Base fare per passenger
    private int totalSeats;        // Total seats in train
    private int availableSeats;    // Currently available seats
    private String trainType;      // Train type (Express, Superfast, etc.)
```

**🔍 Important Lines Explained:**

**Line 105-110: Thread-Safe Seat Booking**
```java
public boolean bookSeats(int numberOfSeats) {
    if (availableSeats >= numberOfSeats) {
        availableSeats -= numberOfSeats;  // Reduce available seats
        return true;  // Booking successful
    }
    return false;  // Not enough seats
}
```
- **Atomic operation** for seat booking
- Returns boolean to indicate success/failure

**Line 112-114: Seat Cancellation**
```java
public void cancelSeats(int numberOfSeats) {
    availableSeats = Math.min(availableSeats + numberOfSeats, totalSeats);
}
```
- **Math.min()** ensures we don't exceed total seats
- Handles edge cases gracefully

**Line 131-136: toString() Override**
```java
@Override
public String toString() {
    return String.format("Train{%s - %s | %s -> %s | Dep: %s, Arr: %s | Fare: ₹%.2f | Available: %d/%d}",
            trainNumber, trainName, source, destination, 
            departureTime, arrivalTime, fare, availableSeats, totalSeats);
}
```
- **String.format()** for clean, readable output
- Shows key information in a single line

---

### 3. 👥 **models/Passenger.java** - Passenger Entity

**Purpose**: Represents individual passenger details

#### Key Features:
- Passenger information storage
- Seat assignment tracking
- Age-based fare calculation support

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 13-18: Basic Constructor**
```java
public Passenger(String name, int age, String gender) {
    this.name = name;
    this.age = age;
    this.gender = gender;
}
```
- Basic passenger info without seat assignment

**Line 20-26: Extended Constructor**
```java
public Passenger(String name, int age, String gender, String seatNumber) {
    this.name = name;
    this.age = age;
    this.gender = gender;
    this.seatNumber = seatNumber;  // Seat assigned during booking
}
```
- **Constructor overloading** - different ways to create passenger objects

**Line 84-87: Smart toString()**
```java
@Override
public String toString() {
    return String.format("Passenger{Name: %s, Age: %d, Gender: %s, Seat: %s}", 
            name, age, gender, seatNumber != null ? seatNumber : "Not Assigned");
}
```
- **Null safety** - handles unassigned seats gracefully

---

### 4. 🎫 **models/Ticket.java** - Ticket Entity

**Purpose**: Represents a booked ticket with all details

#### Key Features:
- Complete booking information
- Ticket status management
- Passenger list management

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 16-20: Ticket Status Enum**
```java
public enum TicketStatus {
    CONFIRMED, CANCELLED, WAITLISTED, RAC
}
```
- **Enum** provides type safety and predefined values
- Prevents invalid status assignments

**Line 22-35: Comprehensive Constructor**
```java
public Ticket(String pnr, String userId, String trainNumber, LocalDate journeyDate,
              List<Passenger> passengers, double totalFare, String sourceStation, String destinationStation) {
    this.pnr = pnr;
    this.userId = userId;
    this.trainNumber = trainNumber;
    this.journeyDate = journeyDate;
    this.passengers = passengers;
    this.totalFare = totalFare;
    this.bookingDateTime = LocalDateTime.now();  // Auto-set booking time
    this.status = TicketStatus.CONFIRMED;        // Default status
    this.sourceStation = sourceStation;
    this.destinationStation = destinationStation;
}
```
- **LocalDateTime.now()** - Java 8 feature for current timestamp
- **Default values** - status starts as CONFIRMED

**Line 121-123: Passenger Count**
```java
public int getNumberOfPassengers() {
    return passengers.size();
}
```
- **Helper method** for quick passenger count
- Used in fare calculations and seat management

---

### 5. 🆔 **models/PNR.java** - PNR Management

**Purpose**: PNR generation and validation utility

#### Key Features:
- Unique PNR generation
- PNR format validation
- PNR parsing utilities

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 9-10: Static Variables**
```java
private static final String PNR_PREFIX = "PNR";
private static long pnrCounter = 1000000000L;  // Starting counter
```
- **static final** - constant prefix for all PNRs
- **static counter** - ensures unique PNR generation

**Line 15-18: PNR Generation**
```java
public static String generatePNR() {
    return PNR_PREFIX + (++pnrCounter);  // Increment then use
}
```
- **Pre-increment (++)** ensures each PNR is unique
- **Thread-safe** in single-threaded context (could use AtomicLong for multi-threading)

**Line 25-32: PNR Validation**
```java
public static boolean isValidPNR(String pnr) {
    if (pnr == null || pnr.trim().isEmpty()) {
        return false;
    }
    
    return pnr.startsWith(PNR_PREFIX) && 
           pnr.length() == (PNR_PREFIX.length() + 10) &&
           pnr.substring(PNR_PREFIX.length()).matches("\\d+");
}
```
- **Multi-condition validation**: prefix, length, numeric part
- **Regex \\d+** ensures numeric digits only

---

### 6. 🔐 **services/AuthenticationService.java** - User Authentication

**Purpose**: Handle user registration, login, and session management

#### Key Features:
- User registration with validation
- Secure login/logout
- Session management
- Input validation

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 17-23: Data Storage**
```java
private Map<String, User> userDatabase;        // userId -> User mapping
private Map<String, User> usernameToUserMap;   // username -> User mapping
private User currentLoggedInUser;              // Currently logged in user

// Validation patterns
private static final Pattern EMAIL_PATTERN = 
    Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
```
- **Two Maps** for efficient lookup by userId and username
- **Regex patterns** for email and phone validation

**Line 44-70: User Registration**
```java
public Optional<User> registerUser(String username, String password, String email, String phoneNumber) {
    try {
        // Validate inputs
        if (!isValidInput(username, password, email, phoneNumber)) {
            return Optional.empty();  // Return empty Optional on validation failure
        }

        // Check if username already exists
        if (usernameToUserMap.containsKey(username.toLowerCase())) {
            System.out.println("Username already exists!");
            return Optional.empty();
        }

        // Check if email already exists using Stream
        boolean emailExists = userDatabase.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
        
        if (emailExists) {
            System.out.println("Email already registered!");
            return Optional.empty();
        }
```
- **Optional<User>** - Java 8 feature for null-safe returns
- **Stream API** - used to check existing emails
- **Case-insensitive** username and email checking

**Line 85-105: User Login**
```java
public Optional<User> loginUser(String username, String password) {
    try {
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            System.out.println("Username and password cannot be empty!");
            return Optional.empty();
        }

        Optional<User> userOpt = Optional.ofNullable(usernameToUserMap.get(username.toLowerCase()));
        
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            currentLoggedInUser = userOpt.get();  // Set current user
            System.out.println("Login successful! Welcome, " + currentLoggedInUser.getUsername());
            return userOpt;
        } else {
            System.out.println("Invalid username or password!");
            return Optional.empty();
        }
```
- **Optional.ofNullable()** - converts potentially null value to Optional
- **Session management** - stores current logged-in user

---

### 7. 🗄️ **services/TrainDatabase.java** - Train Data Management

**Purpose**: Manage train data and provide search functionality

#### Key Features:
- Train data storage and retrieval
- Advanced search capabilities using Streams
- Sorting and filtering operations

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 19-47: Sample Data Initialization**
```java
private void initializeTrainData() {
    // Sample trains data
    List<Train> sampleTrains = Arrays.asList(
        new Train("12345", "Rajdhani Express", "New Delhi", "Mumbai Central", 
                 LocalTime.of(16, 55), LocalTime.of(8, 35), 2500.0, 300),
        new Train("12301", "Howrah Rajdhani", "New Delhi", "Howrah", 
                 LocalTime.of(17, 0), LocalTime.of(9, 55), 2800.0, 250),
        // ... more trains
    );

    sampleTrains.forEach(train -> trainMap.put(train.getTrainNumber(), train));
}
```
- **Arrays.asList()** - convenient way to create sample data
- **LocalTime.of()** - Java 8 time API for precise time representation
- **forEach()** - Java 8 Stream operation to populate map

**Line 65-70: Route Search with Streams**
```java
public List<Train> searchTrainsByRoute(String source, String destination) {
    return trainMap.values().stream()
            .filter(train -> train.getSource().equalsIgnoreCase(source.trim()) && 
                           train.getDestination().equalsIgnoreCase(destination.trim()))
            .collect(Collectors.toList());
}
```
- **Stream API** - modern Java 8 approach to data processing
- **filter()** - filters trains matching source and destination
- **equalsIgnoreCase()** - case-insensitive comparison
- **collect()** - converts stream back to List

**Line 105-109: Sorting by Departure Time**
```java
public List<Train> getTrainsSortedByDepartureTime() {
    return trainMap.values().stream()
            .sorted(Comparator.comparing(Train::getDepartureTime))
            .collect(Collectors.toList());
}
```
- **Comparator.comparing()** - Java 8 method reference for sorting
- **Method reference (::)** - shorthand for lambda expressions

---

### 8. 🎫 **services/BookingSystem.java** - Core Booking Logic

**Purpose**: Handle ticket booking, cancellation, and PNR operations

#### Key Features:
- Thread-safe booking operations
- Dynamic fare calculation
- Refund calculation using functional interfaces
- PNR management

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 20-27: Functional Interfaces**
```java
// Functional interfaces for ticket operations
@FunctionalInterface
public interface TicketValidator {
    boolean validate(Ticket ticket);
}

@FunctionalInterface
public interface RefundCalculator {
    double calculateRefund(Ticket ticket, long hoursBeforeJourney);
}
```
- **@FunctionalInterface** - Java 8 annotation for single-method interfaces
- **Custom functional interfaces** for specific business logic

**Line 85-95: Thread-Safe Booking**
```java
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
```
- **synchronized block** - ensures thread safety for booking operations
- **Double-checking** - prevents race conditions in multi-threaded environment

**Line 170-180: Functional Interface Usage**
```java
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
```
- **Lambda expression** - implementing RefundCalculator interface
- **Business logic** - different refund rates based on cancellation time

**Line 233-242: Booking History with Filters**
```java
public List<Ticket> getBookingHistory(Predicate<Ticket> filter) {
    Optional<User> currentUserOpt = authService.getCurrentUser();
    if (!currentUserOpt.isPresent()) {
        return new ArrayList<>();
    }

    User currentUser = currentUserOpt.get();
    
    return ticketDatabase.values().stream()
            .filter(ticket -> ticket.getUserId().equals(currentUser.getUserId()))
            .filter(filter)  // Apply custom filter
            .sorted(Comparator.comparing(Ticket::getBookingDateTime).reversed())
            .collect(Collectors.toList());
}
```
- **Predicate<Ticket>** - Java 8 functional interface for filtering
- **Method chaining** - multiple stream operations chained together
- **reversed()** - shows latest bookings first

---

### 9. 🎨 **utils/DisplayUtils.java** - UI Formatting

**Purpose**: Format and display output in a user-friendly manner

#### Key Features:
- Consistent UI formatting
- Table-like data display
- User-friendly messages

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 68-88: Train List Display**
```java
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
```
- **String.format()** with width specifiers (%-8s) for aligned columns
- **forEach()** - processes each train for display
- **truncate()** - prevents text overflow in columns

---

### 10. ✅ **utils/ValidationUtils.java** - Input Validation

**Purpose**: Validate user inputs and provide helper methods

#### Key Features:
- Comprehensive input validation
- Regex pattern matching
- User-friendly error messages

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 15-20: Validation Patterns**
```java
private static final Pattern EMAIL_PATTERN = 
    Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");

private static final Pattern PHONE_PATTERN = 
    Pattern.compile("^[0-9]{10}$");
```
- **Regex patterns** for email and phone validation
- **static final** - compiled once, used multiple times for efficiency

**Line 136-148: Date Input Validation**
```java
public static LocalDate getValidDateInput(Scanner scanner, String prompt) {
    LocalDate date;
    do {
        System.out.print(prompt + " (DD-MM-YYYY): ");
        String dateStr = scanner.nextLine().trim();
        try {
            date = LocalDate.parse(dateStr, DATE_FORMATTER);
            if (date.isBefore(LocalDate.now())) {  // Check if date is in past
                System.out.println("❌ Journey date cannot be in the past!");
                date = null;
            }
        } catch (DateTimeParseException e) {
            System.out.println("❌ Please enter date in DD-MM-YYYY format!");
            date = null;
        }
    } while (date == null);
    return date;
}
```
- **LocalDate.parse()** - Java 8 date parsing
- **DateTimeFormatter** - custom date format
- **Exception handling** - catches parsing errors gracefully

---

### 11. 🚀 **MainApp.java** - Application Entry Point

**Purpose**: Main application controller and menu system

#### Key Features:
- Menu-driven interface
- Service coordination
- Error handling and user interaction

#### Code Analysis:

**🔍 Important Lines Explained:**

**Line 18-25: Service Initialization**
```java
private static void initializeServices() {
    authService = new AuthenticationService();
    trainDatabase = new TrainDatabase();
    bookingSystem = new BookingSystem(trainDatabase, authService);
    DisplayUtils.displayLoadingMessage("Initializing system");
}
```
- **Dependency injection** - BookingSystem depends on other services
- **Service layer pattern** - separates business logic from presentation

**Line 37-47: Main Application Loop**
```java
while (running) {
    try {
        if (authService.isUserLoggedIn()) {
            running = handleUserMenu();  // Show user dashboard
        } else {
            running = handleMainMenu();   // Show login/register menu
        }
    } catch (Exception e) {
        DisplayUtils.displayErrorMessage("An error occurred: " + e.getMessage());
        ValidationUtils.waitForEnter(scanner);
    }
}
```
- **State-based menu** - different menus based on login status
- **Exception handling** - catches and displays errors gracefully

**Line 298-318: Stream Usage in Booking History**
```java
tickets.stream()
       .filter(ticket -> ticket.getPnr().equals(pnr))
       .findFirst()
       .ifPresentOrElse(
           DisplayUtils::displayTicketDetails,
           () -> DisplayUtils.displayErrorMessage("PNR not found in your booking history!")
       );
```
- **Stream filtering** - finds ticket by PNR
- **findFirst()** - gets first matching ticket
- **ifPresentOrElse()** - Java 8 method for conditional execution
- **Method references** - DisplayUtils::displayTicketDetails

---

## 🧠 Key Java 8 Features Used

### 1. **Stream API**
```java
// Filter and collect
List<Train> trains = trainMap.values().stream()
    .filter(train -> train.getSource().equalsIgnoreCase(source))
    .collect(Collectors.toList());

// Sort with method reference
.sorted(Comparator.comparing(Train::getDepartureTime))

// Check existence
boolean exists = users.stream()
    .anyMatch(user -> user.getEmail().equals(email));
```

### 2. **Optional Class**
```java
// Safe null handling
Optional<User> userOpt = findUser(username);
userOpt.ifPresentOrElse(
    user -> processUser(user),
    () -> handleUserNotFound()
);
```

### 3. **Lambda Expressions**
```java
// Functional interface implementation
RefundCalculator calculator = (ticket, hours) -> {
    return hours >= 24 ? ticket.getFare() * 0.9 : 0;
};

// forEach with lambda
trains.forEach(train -> System.out.println(train));
```

### 4. **Method References**
```java
// Static method reference
.map(String::toUpperCase)

// Instance method reference
.sorted(Comparator.comparing(Train::getDepartureTime))
```

### 5. **LocalDate/LocalTime API**
```java
// Date creation and comparison
LocalDate journeyDate = LocalDate.parse("20-08-2025", formatter);
if (journeyDate.isBefore(LocalDate.now())) {
    // Handle past date
}
```

---

## 🔄 Application Flow

### 1. **User Registration Flow**
```
MainApp → AuthenticationService → User Creation → Validation → Storage
```

### 2. **Booking Flow**
```
MainApp → BookingSystem → Train Validation → Passenger Input → 
Fare Calculation → PNR Generation → Ticket Creation → Storage
```

### 3. **Search Flow**
```
MainApp → TrainDatabase → Stream Filtering → Results Display
```

---

## 🎯 Study Tips

1. **Start with models** - understand data structures first
2. **Follow the flow** - trace how data moves between classes
3. **Focus on Java 8 features** - see how Streams, Optional, etc. are used
4. **Understand patterns** - notice Service layer, validation patterns
5. **Run and debug** - modify code to see how it behaves

---

## 📝 Practice Exercises

1. **Add new train type** - modify Train class to support AC/Non-AC
2. **Implement waiting list** - extend booking system
3. **Add admin features** - create admin user type
4. **Database integration** - replace HashMap with actual database
5. **Web interface** - convert to Spring Boot application

---

This study guide covers all major aspects of the project. Each section builds upon the previous one, helping you understand not just what the code does, but why it's written that way and how it demonstrates advanced Java concepts.
