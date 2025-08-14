package exceptions;

/**
 * Custom exception for train booking related errors
 */
public class BookingException extends Exception {
    
    public BookingException(String message) {
        super(message);
    }
    
    public BookingException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Exception thrown when train is not found
 */
class TrainNotFoundException extends BookingException {
    public TrainNotFoundException(String trainNumber) {
        super("Train not found: " + trainNumber);
    }
}

/**
 * Exception thrown when seats are not available
 */
class InsufficientSeatsException extends BookingException {
    public InsufficientSeatsException(int requested, int available) {
        super("Insufficient seats. Requested: " + requested + ", Available: " + available);
    }
}

/**
 * Exception thrown when PNR is invalid
 */
class InvalidPNRException extends BookingException {
    public InvalidPNRException(String pnr) {
        super("Invalid PNR: " + pnr);
    }
}

/**
 * Exception thrown for authentication related errors
 */
class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}

/**
 * Exception thrown when user is not authorized for an operation
 */
class UnauthorizedException extends AuthenticationException {
    public UnauthorizedException(String operation) {
        super("Unauthorized operation: " + operation);
    }
}

/**
 * Exception thrown for invalid user input
 */
class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
