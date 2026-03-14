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
            try (PreparedStatement check = conn.prepareStatement("SELECT id FROM users WHERE email = ?")) {
                check.setString(1, normalizedEmail);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return AuthResult.failure("An account with that email already exists.");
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

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT password_hash FROM users WHERE email = ?")) {
            ps.setString(1, normalizedEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return AuthResult.failure("Incorrect email or password.");
                }
                String storedHash = rs.getString("password_hash");
                if (!PasswordHasher.verify(password, storedHash)) {
                    return AuthResult.failure("Incorrect email or password.");
                }
                return AuthResult.success();
            }
        } catch (SQLException e) {
            return AuthResult.failure("Could not log in. Please try again.");
        }
    }
}
