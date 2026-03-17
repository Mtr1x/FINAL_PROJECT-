import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AuthService {
    private static final int MIN_SIGNUP_AGE = 18;
    private final String initError;

    public AuthService() {
        String error = null;
        try {
            Database.initialize();
        } catch (SQLException e) {
            error = "Database connection failed. Please start XAMPP MySQL and check DB settings.";
        }
        this.initError = error;
    }

    
    public synchronized AuthResult register(String firstName, String lastName, String middleName, String email, String password, int age, String address, String contactInfo) {
        if (initError != null) {
            return AuthResult.failure(initError);
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            return AuthResult.failure("First name is required.");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            return AuthResult.failure("Last name is required.");
        }
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }
        if (!PasswordValidator.isValid(password)) {
            return AuthResult.failure("Password must be at least 8 characters with one uppercase letter and one special character.");
        }
        if (age < MIN_SIGNUP_AGE) {
            return AuthResult.failure("You must be at least " + MIN_SIGNUP_AGE + " years old to sign up.");
        }
        if (address == null || address.trim().isEmpty()) {
            return AuthResult.failure("Address is required.");
        }
        if (contactInfo == null || contactInfo.trim().isEmpty()) {
            return AuthResult.failure("Contact information is required.");
        }
        if (!contactInfo.trim().matches("0\\d{10}")) {
            return AuthResult.failure("Contact number must start with 0 and be exactly 11 digits.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedFirstName = firstName.trim();
        String normalizedLastName = lastName.trim();
        String normalizedMiddleName = (middleName == null) ? "" : middleName.trim();
        String normalizedAddress = address.trim();
        String normalizedContact = contactInfo.trim();

        try (Connection conn = Database.getConnection()) {
            // Check for existing email
            try (PreparedStatement checkEmail = conn.prepareStatement("SELECT id FROM users WHERE email = ?")) {
                checkEmail.setString(1, normalizedEmail);
                try (ResultSet rs = checkEmail.executeQuery()) {
                    if (rs.next()) {
                        return AuthResult.failure("An account with that email already exists.");
                    }
                }
            }

            // Check for existing phone number
            try (PreparedStatement checkPhone = conn.prepareStatement("SELECT id FROM users WHERE contact_info = ?")) {
                checkPhone.setString(1, normalizedContact);
                try (ResultSet rs = checkPhone.executeQuery()) {
                    if (rs.next()) {
                        return AuthResult.failure("An account with that phone number already exists.");
                    }
                }
            }

            String hash = PasswordHasher.hash(password);
            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO users (first_name, last_name, middle_name, email, password_hash, age, address, contact_info) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                insert.setString(1, normalizedFirstName);
                insert.setString(2, normalizedLastName);
                insert.setString(3, normalizedMiddleName.isEmpty() ? null : normalizedMiddleName);
                insert.setString(4, normalizedEmail);
                insert.setString(5, hash);
                insert.setInt(6, age);
                insert.setString(7, normalizedAddress);
                insert.setString(8, normalizedContact);
                insert.executeUpdate();
            }
            return AuthResult.success();
        } catch (SQLException e) {
            return AuthResult.failure("Could not create account. Please try again.");
        }
    }

    // Check if email already exists
    public synchronized AuthResult checkEmailExists(String email) {
        if (initError != null) {
            return AuthResult.failure(initError);
        }
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }

        String normalizedEmail = email.trim().toLowerCase();

        try (Connection conn = Database.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement("SELECT id FROM users WHERE email = ?")) {
                check.setString(1, normalizedEmail);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return AuthResult.failure("An account with that email already exists.");
                    }
                }
            }
            return AuthResult.success(); // Email is available
        } catch (SQLException e) {
            return AuthResult.failure("Error checking email availability. Please try again.");
        }
    }

    // Check if phone number already exists
    public synchronized AuthResult checkPhoneExists(String phone) {
        if (initError != null) {
            return AuthResult.failure(initError);
        }
        if (phone == null || phone.trim().isEmpty()) {
            return AuthResult.failure("Phone number is required.");
        }
        if (!phone.trim().matches("0\\d{10}")) {
            return AuthResult.failure("Phone number must start with 0 and be exactly 11 digits.");
        }

        String normalizedPhone = phone.trim();

        try (Connection conn = Database.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement("SELECT id FROM users WHERE contact_info = ?")) {
                check.setString(1, normalizedPhone);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return AuthResult.failure("An account with that phone number already exists.");
                    }
                }
            }
            return AuthResult.success(); // Phone is available
        } catch (SQLException e) {
            return AuthResult.failure("Error checking phone availability. Please try again.");
        }
    }

    public synchronized AuthResult login(String email, String password) {
        if (initError != null) {
            return AuthResult.failure(initError);
        }
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }
        if (password == null || password.isEmpty()) {
            return AuthResult.failure("Password is required.");
        }

        String normalizedEmail = email.trim().toLowerCase();

        try (Connection conn = Database.getConnection()) {
            // First check for temporary password
            PreparedStatement tempPs = conn.prepareStatement(
                "SELECT temp_password FROM password_reset_tokens WHERE email = ? AND phone_verified = true");
            tempPs.setString(1, normalizedEmail);
            try (ResultSet tempRs = tempPs.executeQuery()) {
                if (tempRs.next()) {
                    String tempPasswordHash = tempRs.getString("temp_password");
                    if (PasswordHasher.verify(password, tempPasswordHash)) {
                        // Temporary password is valid, get user role
                        PreparedStatement userPs = conn.prepareStatement(
                            "SELECT role FROM users WHERE email = ?");
                        userPs.setString(1, normalizedEmail);
                        try (ResultSet userRs = userPs.executeQuery()) {
                            if (userRs.next()) {
                                String role = userRs.getString("role");
                                logActivity(normalizedEmail, "LOGIN", "Logged in with temporary password");
                                return AuthResult.successWithRole(role == null ? "staff" : role);
                            }
                        }
                    }
                }
            }
            
            // If no temporary password or invalid, check regular password
            PreparedStatement ps = conn.prepareStatement(
                "SELECT password_hash, role FROM users WHERE email = ?");
            ps.setString(1, normalizedEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return AuthResult.failure("Incorrect email or password.");
                }
                String storedHash = rs.getString("password_hash");
                if (!PasswordHasher.verify(password, storedHash)) {
                    return AuthResult.failure("Incorrect email or password.");
                }
                String role = rs.getString("role");
                logActivity(normalizedEmail, "LOGIN", "Logged in successfully");
                return AuthResult.successWithRole(role == null ? "staff" : role);
            }
        } catch (SQLException e) {
            return AuthResult.failure("Could not log in. Please try again.");
        }
    }

    public synchronized AuthResult requestPasswordReset(String email) {
        if (initError != null) {
            return AuthResult.failure(initError);
        }
        if (email == null || email.trim().isEmpty()) {
            return AuthResult.failure("Email is required.");
        }
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }

        String normalizedEmail = email.trim().toLowerCase();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id FROM users WHERE email = ?")) {
            ps.setString(1, normalizedEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return AuthResult.failure("No account found with this email address.");
                }
                
                // Generate a temporary password
                String tempPassword = generateTempPassword();
                String tempPasswordHash = PasswordHasher.hash(tempPassword);
                
                // Update user's password with temporary password
                try (PreparedStatement updatePs = conn.prepareStatement(
                     "UPDATE users SET password_hash = ? WHERE email = ?")) {
                    updatePs.setString(1, tempPasswordHash);
                    updatePs.setString(2, normalizedEmail);
                    updatePs.executeUpdate();
                }
                
                return AuthResult.success("Temporary password: " + tempPassword);
            }
        } catch (SQLException e) {
            return AuthResult.failure("Could not process password reset. Please try again.");
        }
    }
    
    public synchronized AuthResult changePassword(String email, String currentPassword, String newPassword) {
        if (initError != null) return AuthResult.failure(initError);
        if (email == null || email.trim().isEmpty()) return AuthResult.failure("Email is required.");
        if (currentPassword == null || currentPassword.isEmpty()) return AuthResult.failure("Current password is required.");
        if (newPassword == null || newPassword.length() < 8) return AuthResult.failure("New password must be at least 8 characters.");
        if (currentPassword.equals(newPassword)) return AuthResult.failure("New password must be different from current password.");

        String normalizedEmail = email.trim().toLowerCase();
        try (Connection conn = Database.getConnection()) {
            // First check if user has a temporary password
            PreparedStatement tempPs = conn.prepareStatement(
                "SELECT temp_password FROM password_reset_tokens WHERE email = ? AND phone_verified = true");
            tempPs.setString(1, normalizedEmail);
            try (ResultSet tempRs = tempPs.executeQuery()) {
                boolean hasTempPassword = false;
                boolean tempPasswordValid = false;
                
                if (tempRs.next()) {
                    hasTempPassword = true;
                    String tempPasswordHash = tempRs.getString("temp_password");
                    tempPasswordValid = PasswordHasher.verify(currentPassword, tempPasswordHash);
                }
                
                // Check regular password
                PreparedStatement ps = conn.prepareStatement("SELECT password_hash FROM users WHERE email = ?");
                ps.setString(1, normalizedEmail);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return AuthResult.failure("Account not found.");
                    String storedHash = rs.getString("password_hash");
                    boolean regularPasswordValid = PasswordHasher.verify(currentPassword, storedHash);
                    
                    // Accept either regular password OR temporary password
                    if (!regularPasswordValid && (!hasTempPassword || !tempPasswordValid)) {
                        return AuthResult.failure("Current password is incorrect.");
                    }
                    
                    // Update password
                    String newHash = PasswordHasher.hash(newPassword);
                    try (PreparedStatement upd = conn.prepareStatement(
                            "UPDATE users SET password_hash = ? WHERE email = ?")) {
                        upd.setString(1, newHash);
                        upd.setString(2, normalizedEmail);
                        upd.executeUpdate();
                    }
                    logActivity(normalizedEmail, "CHANGE_PASSWORD", "Password changed successfully");
                    return AuthResult.success("Password changed successfully.");
                }
            }
        } catch (SQLException e) {
            return AuthResult.failure("Could not change password. Please try again.");
        }
    }

    public void logActivity(String email, String action, String details) {
        if (email == null || email.isEmpty()) return;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO user_logs (user_id, user_email, action, description, success) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, 0);  // Default user_id since we don't have it here
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, action);
            ps.setString(4, details);
            ps.setBoolean(5, true);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    private String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return password.toString();
    }
}
