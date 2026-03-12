import java.util.HashMap;
import java.util.Map;

public final class AuthService {
    private final Map<String, User> usersByEmail = new HashMap<>();

    public AuthService() {
    }

    public synchronized AuthResult register(String name, String email, String password) {
        if (name == null || name.trim().isEmpty()) {
            return AuthResult.failure("Name is required.");
        }
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }
        if (!PasswordValidator.isValid(password)) {
            return AuthResult.failure("Password must be at least 8 characters with one uppercase letter and one special character.");
        }
        String key = email.trim().toLowerCase();
        if (usersByEmail.containsKey(key)) {
            return AuthResult.failure("An account with that email already exists.");
        }

        usersByEmail.put(key, new User(name.trim(), key, password));
        return AuthResult.success();
    }

    public synchronized AuthResult login(String email, String password) {
        if (!Validators.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email.");
        }
        if (password == null || password.isEmpty()) {
            return AuthResult.failure("Password is required.");
        }

        String key = email.trim().toLowerCase();
        User user = usersByEmail.get(key);
        if (user == null || !user.passwordEquals(password)) {
            return AuthResult.failure("Incorrect email or password.");
        }
        return AuthResult.success();
    }

    static final class User {
        private final String name;
        private final String email;
        private final String password;

        private User(String name, String email, String password) {
            this.name = name;
            this.email = email;
            this.password = password;
        }

        boolean passwordEquals(String raw) {
            return password.equals(raw);
        }

        String getName() {
            return name;
        }

        String getEmail() {
            return email;
        }
    }
}
