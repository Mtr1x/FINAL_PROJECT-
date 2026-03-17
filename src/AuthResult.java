public final class AuthResult {
    private final boolean success;
    private final String message;
    private final String role;

    private AuthResult(boolean success, String message, String role) {
        this.success = success;
        this.message = message;
        this.role = role == null ? "" : role;
    }

    public static AuthResult success() {
        return new AuthResult(true, "", "");
    }

    public static AuthResult success(String message) {
        return new AuthResult(true, message == null ? "" : message, "");
    }

    public static AuthResult successWithRole(String role) {
        return new AuthResult(true, "", role);
    }

    public static AuthResult failure(String message) {
        return new AuthResult(false, message == null ? "" : message, "");
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    public boolean isStaff() {
        return "staff".equalsIgnoreCase(role);
    }
}
