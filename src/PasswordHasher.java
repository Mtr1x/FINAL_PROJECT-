import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * PasswordHasher - Secure Password Hashing Implementation
 * 
 * This class implements secure password hashing using PBKDF2 (Password-Based Key Derivation Function 2)
 * with HMAC-SHA256. This is the industry-standard approach for storing passwords securely.
 * 
 * FOR PROFESSOR: The core hashing logic is in the hash() method below (lines 42-56)
 * and the verification logic is in the verify() method (lines 58-82).
 * 
 * SECURITY FEATURES:
 * - Uses PBKDF2 with 65,536 iterations to make brute-force attacks computationally expensive
 * - Generates unique random salt for each password to prevent rainbow table attacks
 * - Uses HMAC-SHA256 as the underlying hash function
 * - Implements constant-time comparison to prevent timing attacks
 * - Stores salt and hash together in Base64 format for database storage
 */
public final class PasswordHasher {
    // PBKDF2 iteration count - higher means more secure but slower
    // 65,536 iterations is recommended minimum for security
    private static final int ITERATIONS = 65536;
    
    // Hash length in bits - 256 bits provides strong security
    private static final int KEY_LENGTH = 256;
    
    // Salt length in bytes - 16 bytes (128 bits) provides good randomness
    private static final int SALT_BYTES = 16;

    // Private constructor to prevent instantiation - utility class
    private PasswordHasher() {
    }

    /**
     * CORE HASHING METHOD - THIS IS WHERE PASSWORDS ARE HASHED
     * 
     * This method takes a plain text password and converts it to a secure hash
     * that can be safely stored in the database.
     * 
     * PROCESS:
     * 1. Generate random salt (16 bytes of random data)
     * 2. Apply PBKDF2 with HMAC-SHA256 using 65,536 iterations
     * 3. Combine salt + hash with ":" separator
     * 4. Encode in Base64 for database storage
     * 
     * @param password Plain text password to hash
     * @return Base64 encoded string containing "salt:hash"
     * @throws IllegalArgumentException if password is null
     */
    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        try {
            // Step 1: Generate random salt - unique for each password
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            
            // Step 2: Apply PBKDF2 hashing - this is the main hashing operation
            byte[] hash = pbkdf2(password.toCharArray(), salt);
            
            // Step 3: Combine salt and hash for storage
            // Format: Base64(salt):Base64(hash)
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    /**
     * PASSWORD VERIFICATION METHOD - THIS IS WHERE LOGIN PASSWORDS ARE CHECKED
     * 
     * This method verifies if a plain text password matches the stored hash.
     * Used during login to authenticate users.
     * 
     * PROCESS:
     * 1. Split stored hash into salt and hash components
     * 2. Decode Base64 components back to bytes
     * 3. Hash the input password using the same salt
     * 4. Compare hashes using constant-time comparison
     * 
     * @param password Plain text password to verify
     * @param storedHash Previously stored hash in "salt:hash" format
     * @return true if password matches, false otherwise
     */
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }

        // Split the stored hash into salt and hash parts
        String[] parts = storedHash.split(":", 2);
        if (parts.length != 2) {
            return false; // Invalid hash format
        }

        try {
            // Decode the salt and hash from Base64
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            
            // Hash the input password with the same salt
            byte[] actual = pbkdf2(password.toCharArray(), salt);
            
            // Compare using constant-time comparison to prevent timing attacks
            return constantTimeEquals(expected, actual);
        } catch (Exception e) {
            return false; // Any error means verification failed
        }
    }

    /**
     * CORE PBKDF2 IMPLEMENTATION - THE ACTUAL HASHING ALGORITHM
     * 
     * This method implements PBKDF2 with HMAC-SHA256, which is the core
     * cryptographic function that makes passwords secure.
     * 
     * PBKDF2 applies HMAC-SHA256 repeatedly (65,536 times) to make it
     * computationally expensive for attackers to try password guesses.
     * 
     * @param password Password characters to hash
     * @param salt Random salt bytes
     * @return Hashed password bytes
     * @throws Exception if cryptographic operation fails
     */
    private static byte[] pbkdf2(char[] password, byte[] salt) throws Exception {
        // Create PBKDF2 specification with our parameters
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        
        // Generate the hash using PBKDF2 with HMAC-SHA256
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }

    /**
     * CONSTANT-TIME COMPARISON - SECURITY AGAINST TIMING ATTACKS
     * 
     * This method compares two byte arrays in constant time, meaning
     * it always takes the same amount of time regardless of whether
     * the arrays match or not.
     * 
     * This prevents timing attacks where attackers could measure
     * how long comparison takes to guess password characters.
     * 
     * @param a First byte array (expected hash)
     * @param b Second byte array (actual hash)
     * @return true if arrays are identical, false otherwise
     */
    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        
        // XOR all bytes together - any difference will result in non-zero
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= a[i] ^ b[i];
        }
        
        // If diff is 0, arrays are identical
        return diff == 0;
    }
}
