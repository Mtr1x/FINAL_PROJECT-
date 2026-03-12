import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AuthService {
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

    public synchronized AuthResult register(String name, String email, String password) {
        if (initError != null) {
            return AuthResult.failure(initError);
        }
        if (name == null || name.trim().isEmpty()) {
            return AuthResult.failure("Name is required.");
        }
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }
        if (!PasswordValidator.isValid(password)) {
            return AuthResult.failure("Password must be at least 8 characters with one uppercase letter and one special character.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedName = name.trim();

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
                    "INSERT INTO users (full_name, email, password_hash) VALUES (?, ?, ?)")) {
                insert.setString(1, normalizedName);
                insert.setString(2, normalizedEmail);
                insert.setString(3, hash);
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
