import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * PasswordResetService - Handles secure password reset functionality
 * 
 * This service manages the password reset process including:
 * - Email verification
 * - Phone number confirmation  
 * - Temporary password generation
 * - Reset token management
 */
public class PasswordResetService {
    private final EmailService emailService;
    private final SMSService smsService;
    private static final int TEMP_PASSWORD_LENGTH = 12;
    private static final int TOKEN_LENGTH = 32;
    private static final int TOKEN_EXPIRY_HOURS = 1;

    public PasswordResetService(EmailService emailService, SMSService smsService) {
        this.emailService = emailService;
        this.smsService = smsService;
    }

    /**
     * Check if email exists in system
     */
    public ResetResult checkEmailExists(String email) {
        try {
            // Check if email exists in database
            String userInfo = getUserInfoByEmail(email);
            if (userInfo == null) {
                return ResetResult.failure("Email address not found in our system");
            }

            return ResetResult.success("Email found. Please confirm your phone number.");

        } catch (Exception e) {
            return ResetResult.failure("Error checking email: " + e.getMessage());
        }
    }

    /**
     * Confirm phone number and generate temporary password
     */
    public ResetResult confirmPhoneAndGenerateTempPassword(String email, String phone) {
        try {
            // Normalize email
            String normalizedEmail = email.toLowerCase().trim();
            
            // Check if email exists in database
            String userInfo = getUserInfoByEmail(email);
            if (userInfo == null) {
                return ResetResult.failure("Email address not found");
            }

            String[] parts = userInfo.split("\\|");
            String storedPhone = parts[0];
            String fullName = parts[1];

            // Log password reset request
            logActivity(normalizedEmail, "PASSWORD_RESET_REQUEST", "User requested password reset");

            // Normalize phone numbers for comparison
            String normalizedInputPhone = normalizePhoneNumber(phone);
            String normalizedStoredPhone = normalizePhoneNumber(storedPhone);

            if (!normalizedInputPhone.equals(normalizedStoredPhone)) {
                return ResetResult.failure("Phone number does not match our records. Please Contact Admin");
            }

            // Generate temporary password
            String tempPassword = generateTemporaryPassword();
            
            // Store temporary password in database
            storeTemporaryPasswordSimple(email, tempPassword);

            // Send temporary password via email
            boolean emailSent = emailService.sendTemporaryPassword(email, fullName, tempPassword);
            if (!emailSent) {
                return ResetResult.failure("Failed to send temporary password. Please try again.");
            }

            // Log successful password reset
            logActivity(normalizedEmail, "PASSWORD_RESET_SUCCESS", "Temporary password generated and sent");

            return ResetResult.success(tempPassword);

        } catch (Exception e) {
            System.err.println("DEBUG: Error in confirmPhoneAndGenerateTempPassword: " + e.getMessage());
            e.printStackTrace();
            return ResetResult.failure("Error generating temporary password: " + e.getMessage());
        }
    }

    /**
     * Step 2: Verify phone number with code
     * Confirms the verification code is correct
     */
    public ResetResult verifyPhoneNumber(String email, String verificationCode) {
        try {
            if (!isValidVerificationCode(email, verificationCode)) {
                return ResetResult.failure("Invalid or expired verification code");
            }

            // Generate temporary password
            String tempPassword = generateTemporaryPassword();
            
            // Store temporary password and mark as verified
            storeTemporaryPassword(email, tempPassword);

            // Send temporary password via email
            String userInfo = getUserInfoByEmail(email);
            String[] parts = userInfo.split("\\|");
            String fullName = parts[2];
            
            boolean emailSent = emailService.sendTemporaryPassword(email, fullName, tempPassword);
            if (!emailSent) {
                return ResetResult.failure("Failed to send temporary password. Please try again.");
            }

            return ResetResult.success("Temporary password sent to your email address");

        } catch (Exception e) {
            return ResetResult.failure("Error verifying phone number: " + e.getMessage());
        }
    }

    /**
     * Step 3: Change password using temporary password
     * Allows user to set new password after verifying temp password
     */
    public ResetResult changePasswordWithTemp(String email, String tempPassword, String newPassword) {
        try {
            if (!isValidTemporaryPassword(email, tempPassword)) {
                return ResetResult.failure("Invalid or expired temporary password");
            }

            // Validate new password meets requirements
            if (!isValidNewPassword(newPassword)) {
                return ResetResult.failure("New password must be at least 8 characters with 1 capital letter and 1 special character");
            }

            // Hash new password
            String hashedPassword = PasswordHasher.hash(newPassword);

            // Update password in database
            boolean updated = updateUserPassword(email, hashedPassword);
            if (!updated) {
                return ResetResult.failure("Failed to update password. Please try again.");
            }

            // Clear temporary password and verification codes
            clearResetTokens(email);

            return ResetResult.success("Password changed successfully");

        } catch (Exception e) {
            return ResetResult.failure("Error changing password: " + e.getMessage());
        }
    }

    /**
     * Get user information by email
     * Returns: phone|fullName
     */
    private String getUserInfoByEmail(String email) throws SQLException {
        String query = "SELECT contact_info, CONCAT(first_name, ' ', last_name) as full_name FROM users WHERE email = ?";
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String phone = rs.getString("contact_info");
                String fullName = rs.getString("full_name");
                return phone + "|" + fullName;
            }
            return null;
        }
    }

    /**
     * Get database connection
     */
    private Connection getDatabaseConnection() throws SQLException {
        return Database.getConnection();
    }

    /**
     * Store verification code in database
     */
    private void storeVerificationCode(String email, String code) throws SQLException {
        String query = "INSERT INTO password_reset_tokens (email, verification_code, created_at, expires_at) VALUES (?, ?, ?, ?) " +
                      "ON DUPLICATE KEY UPDATE verification_code = ?, created_at = ?, expires_at = ?";
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expires = now.plusHours(TOKEN_EXPIRY_HOURS);
        
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            stmt.setString(2, code);
            stmt.setTimestamp(3, Timestamp.valueOf(now));
            stmt.setTimestamp(4, Timestamp.valueOf(expires));
            stmt.setString(5, code);
            stmt.setTimestamp(6, Timestamp.valueOf(now));
            stmt.setTimestamp(7, Timestamp.valueOf(expires));
            
            stmt.executeUpdate();
        }
    }

    /**
     * Store temporary password in database
     */
    private void storeTemporaryPassword(String email, String tempPassword) throws SQLException {
        String hashedTempPassword = PasswordHasher.hash(tempPassword);
        String query = "UPDATE password_reset_tokens SET temp_password = ?, phone_verified = true WHERE email = ?";
        
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, hashedTempPassword);
            stmt.setString(2, email);
            stmt.executeUpdate();
        }
    }

    /**
     * Verify if verification code is valid
     */
    private boolean isValidVerificationCode(String email, String code) throws SQLException {
        String query = "SELECT verification_code, expires_at FROM password_reset_tokens WHERE email = ?";
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Timestamp expires = rs.getTimestamp("expires_at");
                if (expires.before(new Timestamp(System.currentTimeMillis()))) {
                    return false; // Expired
                }
                return code.equals(rs.getString("verification_code"));
            }
            return false;
        }
    }

    /**
     * Verify if temporary password is valid
     */
    private boolean isValidTemporaryPassword(String email, String tempPassword) throws SQLException {
        String query = "SELECT temp_password, phone_verified FROM password_reset_tokens WHERE email = ?";
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                boolean phoneVerified = rs.getBoolean("phone_verified");
                if (!phoneVerified) {
                    return false; // Phone not verified
                }
                String storedHash = rs.getString("temp_password");
                return storedHash != null && PasswordHasher.verify(tempPassword, storedHash);
            }
            return false;
        }
    }

    /**
     * Update user password in database
     */
    private boolean updateUserPassword(String email, String hashedPassword) throws SQLException {
        String query = "UPDATE users SET password = ?, updated_at = NOW() WHERE email = ?";
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, hashedPassword);
            stmt.setString(2, email);
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    /**
     * Clear all reset tokens for email
     */
    private void clearResetTokens(String email) throws SQLException {
        String query = "DELETE FROM password_reset_tokens WHERE email = ?";
        try (Connection conn = getDatabaseConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            stmt.executeUpdate();
        }
    }

    /**
     * Normalize phone number for comparison
     */
    private String normalizePhoneNumber(String phone) {
        // Remove all non-digit characters
        return phone.replaceAll("[^0-9]", "");
    }

    /**
     * Store temporary password (simplified version)
     */
    private void storeTemporaryPasswordSimple(String email, String tempPassword) throws SQLException {
        String hashedTempPassword = PasswordHasher.hash(tempPassword);
        
        // First, delete any existing token for this email
        String deleteQuery = "DELETE FROM password_reset_tokens WHERE email = ?";
        try (Connection conn = getDatabaseConnection();
             PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
            deleteStmt.setString(1, email);
            deleteStmt.executeUpdate();
        }
        
        // Then insert new token
        String insertQuery = "INSERT INTO password_reset_tokens (email, verification_code, temp_password, phone_verified, created_at, expires_at) " +
                           "VALUES (?, ?, ?, true, NOW(), NOW())";
        
        try (Connection conn = getDatabaseConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
            
            insertStmt.setString(1, email);
            insertStmt.setString(2, "000000"); // Dummy verification code
            insertStmt.setString(3, hashedTempPassword);
            insertStmt.executeUpdate();
        }
    }

    /**
     * Generate 6-digit verification code
     */
    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        return String.format("%06d", random.nextInt(1000000));
    }

    /**
     * Generate temporary password
     */
    private String generateTemporaryPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        
        // Character sets
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String numbers = "0123456789";
        String special = "!@#$%";
        
        // Generate 6 characters from lowercase and numbers
        String allChars = lowercase + numbers;
        for (int i = 0; i < 6; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }
        
        // Add 1 capital letter
        password.append(uppercase.charAt(random.nextInt(uppercase.length())));
        
        // Add 1 special character
        password.append(special.charAt(random.nextInt(special.length())));
        
        // Shuffle the password
        char[] chars = password.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        
        return new String(chars);
    }

    /**
     * Validate new password meets requirements
     */
    private boolean isValidNewPassword(String password) {
        if (password.length() < 8) return false;
        
        boolean hasCapital = false;
        boolean hasSpecial = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasCapital = true;
            if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }
        
        return hasCapital && hasSpecial;
    }

    /**
     * Result class for password reset operations
     */
    public static class ResetResult {
        private final boolean success;
        private final String message;

        private ResetResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static ResetResult success(String message) {
            return new ResetResult(true, message);
        }

        public static ResetResult failure(String message) {
            return new ResetResult(false, message);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }

    /**
     * Log activity to user_logs table
     */
    private void logActivity(String email, String action, String description) {
        try (Connection conn = getDatabaseConnection()) {
            // Get user ID from email
            int userId = -1;
            try (PreparedStatement userPs = conn.prepareStatement("SELECT id FROM users WHERE email = ?")) {
                userPs.setString(1, email);
                try (ResultSet userRs = userPs.executeQuery()) {
                    if (userRs.next()) {
                        userId = userRs.getInt("id");
                    }
                }
            }

            if (userId != -1) {
                // Insert activity log
                String logSql = "INSERT INTO user_logs (user_id, user_email, action, description, success) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement logPs = conn.prepareStatement(logSql)) {
                    logPs.setInt(1, userId);
                    logPs.setString(2, email);
                    logPs.setString(3, action);
                    logPs.setString(4, description);
                    logPs.setBoolean(5, true);
                    logPs.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error logging activity: " + e.getMessage());
        }
    }
}
