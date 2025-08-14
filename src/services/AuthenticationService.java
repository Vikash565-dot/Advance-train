package services;

import models.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Authentication service for user registration and login
 */
public class AuthenticationService {
    private Map<String, User> userDatabase;
    private Map<String, User> usernameToUserMap;
    private User currentLoggedInUser;
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    // Phone number validation pattern (10 digits)
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9]{10}$");

    public AuthenticationService() {
        this.userDatabase = new HashMap<>();
        this.usernameToUserMap = new HashMap<>();
        this.currentLoggedInUser = null;
    }

    /**
     * Register a new user
     * @param username Username
     * @param password Password
     * @param email Email address
     * @param phoneNumber Phone number
     * @return Optional containing the registered user, or empty if registration failed
     */
    public Optional<User> registerUser(String username, String password, String email, String phoneNumber) {
        try {
            // Validate inputs
            if (!isValidInput(username, password, email, phoneNumber)) {
                return Optional.empty();
            }

            // Check if username already exists
            if (usernameToUserMap.containsKey(username.toLowerCase())) {
                System.out.println("Username already exists!");
                return Optional.empty();
            }

            // Check if email already exists
            boolean emailExists = userDatabase.values().stream()
                    .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
            
            if (emailExists) {
                System.out.println("Email already registered!");
                return Optional.empty();
            }

            // Generate unique user ID
            String userId = generateUserId();
            
            // Create new user
            User newUser = new User(userId, username, password, email, phoneNumber);
            
            // Store user
            userDatabase.put(userId, newUser);
            usernameToUserMap.put(username.toLowerCase(), newUser);
            
            System.out.println("User registered successfully!");
            return Optional.of(newUser);
            
        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Login user
     * @param username Username
     * @param password Password
     * @return Optional containing the logged-in user, or empty if login failed
     */
    public Optional<User> loginUser(String username, String password) {
        try {
            if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
                System.out.println("Username and password cannot be empty!");
                return Optional.empty();
            }

            Optional<User> userOpt = Optional.ofNullable(usernameToUserMap.get(username.toLowerCase()));
            
            if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
                currentLoggedInUser = userOpt.get();
                System.out.println("Login successful! Welcome, " + currentLoggedInUser.getUsername());
                return userOpt;
            } else {
                System.out.println("Invalid username or password!");
                return Optional.empty();
            }
            
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Logout current user
     */
    public void logoutUser() {
        if (currentLoggedInUser != null) {
            System.out.println("Goodbye, " + currentLoggedInUser.getUsername() + "!");
            currentLoggedInUser = null;
        }
    }

    /**
     * Get currently logged-in user
     * @return Optional containing current user, or empty if no user is logged in
     */
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentLoggedInUser);
    }

    /**
     * Check if user is logged in
     * @return true if user is logged in, false otherwise
     */
    public boolean isUserLoggedIn() {
        return currentLoggedInUser != null;
    }

    /**
     * Find user by user ID
     * @param userId User ID
     * @return Optional containing the user, or empty if not found
     */
    public Optional<User> findUserById(String userId) {
        return Optional.ofNullable(userDatabase.get(userId));
    }

    /**
     * Get total number of registered users
     * @return Total user count
     */
    public int getTotalUsers() {
        return userDatabase.size();
    }

    /**
     * Validate user input
     */
    private boolean isValidInput(String username, String password, String email, String phoneNumber) {
        // Username validation
        if (username == null || username.trim().length() < 3) {
            System.out.println("Username must be at least 3 characters long!");
            return false;
        }

        // Password validation
        if (password == null || password.length() < 6) {
            System.out.println("Password must be at least 6 characters long!");
            return false;
        }

        // Email validation
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            System.out.println("Please enter a valid email address!");
            return false;
        }

        // Phone number validation
        if (phoneNumber == null || !PHONE_PATTERN.matcher(phoneNumber).matches()) {
            System.out.println("Please enter a valid 10-digit phone number!");
            return false;
        }

        return true;
    }

    /**
     * Generate unique user ID
     */
    private String generateUserId() {
        return "USER_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
