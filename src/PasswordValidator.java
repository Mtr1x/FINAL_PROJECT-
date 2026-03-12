public final class PasswordValidator {
    private PasswordValidator() {
    }

    public static boolean hasMinLength(String password) {
        return password != null && password.length() >= 8;
    }

    public static boolean hasUpperCase(String password) {
        if (password == null) return false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) return true;
        }
        return false;
    }

    public static boolean hasSpecialChar(String password) {
        if (password == null) return false;
        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        for (char c : password.toCharArray()) {
            if (specialChars.indexOf(c) >= 0) return true;
        }
        return false;
    }

    public static int calculateStrength(String password) {
        if (password == null || password.isEmpty()) return 0;
        
        int strength = 0;
        if (password.length() >= 8) strength++;
        if (password.length() >= 12) strength++;
        if (hasUpperCase(password)) strength++;
        if (hasSpecialChar(password)) strength++;
        
        return strength;
    }

    public static boolean isValid(String password) {
        return hasMinLength(password) && hasUpperCase(password) && hasSpecialChar(password);
    }
}
