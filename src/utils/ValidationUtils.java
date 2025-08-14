package utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Input validation utility class
 */
public class ValidationUtils {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9]{10}$");
    
    private static final Pattern TRAIN_NUMBER_PATTERN = 
        Pattern.compile("^[0-9]{5}$");
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /**
     * Validate and get string input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @param minLength Minimum length required
     * @return Valid string input
     */
    public static String getValidStringInput(Scanner scanner, String prompt, int minLength) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.length() < minLength) {
                System.out.println("❌ Input must be at least " + minLength + " characters long!");
            }
        } while (input.length() < minLength);
        return input;
    }

    /**
     * Validate and get email input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return Valid email input
     */
    public static String getValidEmailInput(Scanner scanner, String prompt) {
        String email;
        do {
            System.out.print(prompt);
            email = scanner.nextLine().trim();
            if (!isValidEmail(email)) {
                System.out.println("❌ Please enter a valid email address!");
            }
        } while (!isValidEmail(email));
        return email;
    }

    /**
     * Validate and get phone number input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return Valid phone number input
     */
    public static String getValidPhoneInput(Scanner scanner, String prompt) {
        String phone;
        do {
            System.out.print(prompt);
            phone = scanner.nextLine().trim();
            if (!isValidPhoneNumber(phone)) {
                System.out.println("❌ Please enter a valid 10-digit phone number!");
            }
        } while (!isValidPhoneNumber(phone));
        return phone;
    }

    /**
     * Validate and get integer input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @param min Minimum value
     * @param max Maximum value
     * @return Valid integer input
     */
    public static int getValidIntInput(Scanner scanner, String prompt, int min, int max) {
        int input;
        do {
            System.out.print(prompt);
            try {
                input = Integer.parseInt(scanner.nextLine().trim());
                if (input < min || input > max) {
                    System.out.println("❌ Please enter a number between " + min + " and " + max + "!");
                    input = min - 1; // Force retry
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number!");
                input = min - 1; // Force retry
            }
        } while (input < min || input > max);
        return input;
    }

    /**
     * Validate and get age input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return Valid age input
     */
    public static int getValidAgeInput(Scanner scanner, String prompt) {
        return getValidIntInput(scanner, prompt, 1, 120);
    }

    /**
     * Validate and get gender input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return Valid gender input
     */
    public static String getValidGenderInput(Scanner scanner, String prompt) {
        String gender;
        do {
            System.out.print(prompt + " [M/F/O]: ");
            gender = scanner.nextLine().trim().toUpperCase();
            if (!gender.matches("[MFO]")) {
                System.out.println("❌ Please enter M for Male, F for Female, or O for Other!");
            }
        } while (!gender.matches("[MFO]"));
        
        switch (gender) {
            case "M": return "Male";
            case "F": return "Female";
            case "O": return "Other";
            default: return "Other";
        }
    }

    /**
     * Validate and get train number input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return Valid train number input
     */
    public static String getValidTrainNumberInput(Scanner scanner, String prompt) {
        String trainNumber;
        do {
            System.out.print(prompt);
            trainNumber = scanner.nextLine().trim();
            if (!isValidTrainNumber(trainNumber)) {
                System.out.println("❌ Please enter a valid 5-digit train number!");
            }
        } while (!isValidTrainNumber(trainNumber));
        return trainNumber;
    }

    /**
     * Validate and get date input
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return Valid date input
     */
    public static LocalDate getValidDateInput(Scanner scanner, String prompt) {
        LocalDate date;
        do {
            System.out.print(prompt + " (DD-MM-YYYY): ");
            String dateStr = scanner.nextLine().trim();
            try {
                date = LocalDate.parse(dateStr, DATE_FORMATTER);
                if (date.isBefore(LocalDate.now())) {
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

    /**
     * Get yes/no confirmation
     * @param scanner Scanner object
     * @param prompt Input prompt
     * @return true for yes, false for no
     */
    public static boolean getConfirmation(Scanner scanner, String prompt) {
        String input;
        do {
            System.out.print(prompt + " [Y/N]: ");
            input = scanner.nextLine().trim().toUpperCase();
            if (!input.matches("[YN]")) {
                System.out.println("❌ Please enter Y for Yes or N for No!");
            }
        } while (!input.matches("[YN]"));
        return input.equals("Y");
    }

    /**
     * Validate email format
     * @param email Email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validate phone number format
     * @param phone Phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Validate train number format
     * @param trainNumber Train number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidTrainNumber(String trainNumber) {
        return trainNumber != null && TRAIN_NUMBER_PATTERN.matcher(trainNumber).matches();
    }

    /**
     * Validate string is not null or empty
     * @param str String to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidString(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Validate string has minimum length
     * @param str String to validate
     * @param minLength Minimum length required
     * @return true if valid, false otherwise
     */
    public static boolean isValidString(String str, int minLength) {
        return isValidString(str) && str.trim().length() >= minLength;
    }

    /**
     * Sanitize string input (remove extra spaces, capitalize first letters)
     * @param input Input string
     * @return Sanitized string
     */
    public static String sanitizeString(String input) {
        if (input == null) return "";
        
        String result = input.trim().replaceAll("\\s+", " ");
        
        // Capitalize first letter of each word (Java 8 compatible)
        String[] words = result.toLowerCase().split(" ");
        StringBuilder capitalizedResult = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                capitalizedResult.append(" ");
            }
            if (!words[i].isEmpty()) {
                capitalizedResult.append(Character.toUpperCase(words[i].charAt(0)))
                               .append(words[i].substring(1));
            }
        }
        
        return capitalizedResult.toString();
    }

    /**
     * Wait for user to press Enter
     * @param scanner Scanner object
     */
    public static void waitForEnter(Scanner scanner) {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Get menu choice with validation
     * @param scanner Scanner object
     * @param maxChoice Maximum valid choice
     * @return Valid menu choice
     */
    public static int getMenuChoice(Scanner scanner, int maxChoice) {
        return getValidIntInput(scanner, "Enter your choice: ", 1, maxChoice);
    }
}
