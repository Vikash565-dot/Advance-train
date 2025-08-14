package models;

/**
 * PNR class for managing PNR generation and validation
 */
public class PNR {
    private static final String PNR_PREFIX = "PNR";
    private static long pnrCounter = 1000000000L;

    /**
     * Generate a unique PNR number
     * @return Generated PNR string
     */
    public static String generatePNR() {
        return PNR_PREFIX + (++pnrCounter);
    }

    /**
     * Validate PNR format
     * @param pnr PNR to validate
     * @return true if valid format, false otherwise
     */
    public static boolean isValidPNR(String pnr) {
        if (pnr == null || pnr.trim().isEmpty()) {
            return false;
        }
        
        return pnr.startsWith(PNR_PREFIX) && 
               pnr.length() == (PNR_PREFIX.length() + 10) &&
               pnr.substring(PNR_PREFIX.length()).matches("\\d+");
    }

    /**
     * Extract numeric part from PNR
     * @param pnr PNR string
     * @return numeric part as long
     */
    public static long extractNumber(String pnr) {
        if (!isValidPNR(pnr)) {
            throw new IllegalArgumentException("Invalid PNR format");
        }
        return Long.parseLong(pnr.substring(PNR_PREFIX.length()));
    }
}
